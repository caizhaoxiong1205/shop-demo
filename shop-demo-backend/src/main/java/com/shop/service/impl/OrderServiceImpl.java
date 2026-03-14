package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.enums.OrderStatusEnum;
import com.shop.common.enums.PayTypeEnum;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.dto.OrderCreateDTO;
import com.shop.entity.*;
import com.shop.mapper.*;
import com.shop.service.CartService;
import com.shop.service.OrderService;
import com.shop.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 订单服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;
    private final CartMapper cartMapper;
    private final ProductMapper productMapper;
    private final AddressMapper addressMapper;
    private final CartService cartService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(Long userId, OrderCreateDTO orderCreateDTO) {
        log.info("创建订单, 用户ID: {}", userId);

        // 1. 获取购物车商品
        List<CartVO> cartItems = cartService.getCartItemsByIds(userId, orderCreateDTO.getCartIds());
        if (CollUtil.isEmpty(cartItems)) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }

        // 2. 检查商品状态和库存
        List<Long> productIds = cartItems.stream()
                .map(CartVO::getProductId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Product> productQuery = new LambdaQueryWrapper<>();
        productQuery.in(Product::getId, productIds);
        List<Product> products = productMapper.selectList(productQuery);

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        for (CartVO cartItem : cartItems) {
            Product product = productMap.get(cartItem.getProductId());
            if (product == null) {
                throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
            }
            if (product.getStatus() == 0) {
                throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
            }
            if (product.getStock() < cartItem.getQuantity()) {
                throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK);
            }
        }

        // 3. 获取收货地址
        Address address = addressMapper.selectById(orderCreateDTO.getAddressId());
        if (address == null) {
            throw new BusinessException(ErrorCode.ADDRESS_NOT_FOUND);
        }

        // 4. 创建订单
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setPayAmount(BigDecimal.ZERO);
        order.setStatus(OrderStatusEnum.PENDING_PAYMENT.getCode());
        order.setPayType(orderCreateDTO.getPayType());
        order.setAddressId(orderCreateDTO.getAddressId());
        orderMapper.insert(order);

        // 5. 创建订单详情并计算金额
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartVO cartItem : cartItems) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(order.getId());
            orderItem.setProductId(cartItem.getProductId());
            orderItem.setProductName(cartItem.getProductName());
            orderItem.setProductImage(cartItem.getProductImage());
            orderItem.setPrice(cartItem.getProductPrice());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItemMapper.insert(orderItem);

            totalAmount = totalAmount.add(cartItem.getSubtotal());
        }

        // 6. 更新订单金额
        order.setTotalAmount(totalAmount);
        order.setPayAmount(totalAmount);
        orderMapper.updateById(order);

        // 7. 删除购物车商品
        for (Long cartId : orderCreateDTO.getCartIds()) {
            cartMapper.deleteById(cartId);
        }

        log.info("订单创建成功, 订单ID: {}, 订单号: {}", order.getId(), order.getOrderNo());
        return order.getId();
    }

    @Override
    public OrderVO getOrderById(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return convertToVO(order);
    }

    @Override
    public IPage<OrderVO> listOrders(Integer current, Integer size, Long userId, Integer status) {
        Page<Order> page = new Page<>(current, size);

        IPage<Order> orderPage = orderMapper.selectOrderPage(page, userId, status, null, null);

        // 转换为VO
        Page<OrderVO> voPage = new Page<>(orderPage.getCurrent(), orderPage.getSize(), orderPage.getTotal());
        List<OrderVO> voList = orderPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelOrder(Long userId, Long orderId) {
        log.info("取消订单, 用户ID: {}, 订单ID: {}", userId, orderId);

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 校验订单状态
        if (!order.getStatus().equals(OrderStatusEnum.PENDING_PAYMENT.getCode())) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_CANCEL);
        }

        // 更新订单状态
        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        orderMapper.updateById(order);

        log.info("订单取消成功, 订单ID: {}", orderId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void confirmOrder(Long userId, Long orderId) {
        log.info("确认收货, 用户ID: {}, 订单ID: {}", userId, orderId);

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 校验订单状态
        if (!order.getStatus().equals(OrderStatusEnum.PENDING_RECEIPT.getCode())) {
            throw new BusinessException(ErrorCode.ORDER_STATUS_ERROR);
        }

        // 更新订单状态
        order.setStatus(OrderStatusEnum.COMPLETED.getCode());
        order.setReceiveTime(LocalDateTime.now());
        orderMapper.updateById(order);

        log.info("订单确认收货成功, 订单ID: {}", orderId);
    }

    @Override
    public Long getOrderCount(Long userId, Integer status) {
        LambdaQueryWrapper<Order> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Order::getUserId, userId);
        if (status != null) {
            queryWrapper.eq(Order::getStatus, status);
        }
        return orderMapper.selectCount(queryWrapper);
    }

    /**
     * 生成订单号
     *
     * @return 订单号
     */
    private String generateOrderNo() {
        return IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 转换为VO
     *
     * @param order 订单实体
     * @return 订单VO
     */
    private OrderVO convertToVO(Order order) {
        OrderVO vo = BeanUtil.copyProperties(order, OrderVO.class);

        // 设置状态描述
        OrderStatusEnum statusEnum = OrderStatusEnum.getByCode(order.getStatus());
        vo.setStatusText(statusEnum != null ? statusEnum.getMessage() : "");

        // 设置支付方式描述
        PayTypeEnum payTypeEnum = PayTypeEnum.getByCode(order.getPayType());
        vo.setPayTypeText(payTypeEnum != null ? payTypeEnum.getMessage() : "");

        // 获取收货地址
        if (order.getAddressId() != null) {
            Address address = addressMapper.selectById(order.getAddressId());
            if (address != null) {
                AddressVO addressVO = BeanUtil.copyProperties(address, AddressVO.class);
                addressVO.setFullAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
                vo.setAddress(addressVO);
            }
        }

        // 获取订单详情
        LambdaQueryWrapper<OrderItem> itemQuery = new LambdaQueryWrapper<>();
        itemQuery.eq(OrderItem::getOrderId, order.getId());
        List<OrderItem> orderItems = orderItemMapper.selectList(itemQuery);

        List<OrderItemVO> itemVOList = orderItems.stream()
                .map(item -> {
                    OrderItemVO itemVO = BeanUtil.copyProperties(item, OrderItemVO.class);
                    itemVO.setSubtotal(item.getPrice().multiply(new BigDecimal(item.getQuantity())));
                    return itemVO;
                })
                .collect(Collectors.toList());

        vo.setItems(itemVOList);

        return vo;
    }
}
