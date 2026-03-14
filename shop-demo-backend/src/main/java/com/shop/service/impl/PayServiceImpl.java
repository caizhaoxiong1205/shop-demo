package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.enums.ErrorCode;
import com.shop.common.enums.OrderStatusEnum;
import com.shop.common.enums.PayTypeEnum;
import com.shop.common.exception.BusinessException;
import com.shop.dto.PayDTO;
import com.shop.entity.Order;
import com.shop.mapper.OrderMapper;
import com.shop.service.PayService;
import com.shop.service.ProductService;
import com.shop.vo.PayVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 支付服务实现类（模拟支付）
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PayServiceImpl implements PayService {

    private final OrderMapper orderMapper;
    private final ProductService productService;

    @Override
    public PayVO createPay(Long userId, PayDTO payDTO) {
        log.info("创建支付订单, 用户ID: {}, 订单ID: {}", userId, payDTO.getOrderId());

        // 查询订单
        Order order = orderMapper.selectById(payDTO.getOrderId());
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 校验订单状态
        if (!order.getStatus().equals(OrderStatusEnum.PENDING_PAYMENT.getCode())) {
            throw new BusinessException(ErrorCode.ORDER_CANNOT_PAY);
        }

        // 更新订单支付方式
        order.setPayType(payDTO.getPayType());
        orderMapper.updateById(order);

        // 模拟生成支付二维码
        String qrCodeUrl = generateQrCodeUrl(order);

        PayVO payVO = PayVO.builder()
                .orderId(order.getId())
                .orderNo(order.getOrderNo())
                .payAmount(order.getPayAmount().toString())
                .payType(order.getPayType())
                .qrCodeUrl(qrCodeUrl)
                .build();

        log.info("支付订单创建成功, 订单ID: {}", order.getId());
        return payVO;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean payCallback(Long orderId) {
        log.info("支付回调, 订单ID: {}", orderId);

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单状态
        if (!order.getStatus().equals(OrderStatusEnum.PENDING_PAYMENT.getCode())) {
            throw new BusinessException(ErrorCode.PAY_STATUS_ERROR);
        }

        // 更新订单状态为待发货
        order.setStatus(OrderStatusEnum.PENDING_SHIPMENT.getCode());
        order.setPayTime(java.time.LocalDateTime.now());
        orderMapper.updateById(order);

        // TODO: 这里应该扣除库存，增加销量
        // 调用商品服务扣除库存、增加销量

        log.info("支付成功, 订单ID: {}", orderId);
        return true;
    }

    @Override
    public Order getPayStatus(Long userId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return order;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void refund(Long userId, Long orderId) {
        log.info("申请退款, 用户ID: {}, 订单ID: {}", userId, orderId);

        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new BusinessException(ErrorCode.ORDER_NOT_FOUND);
        }

        // 校验订单归属
        if (!order.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 校验订单状态（只有已完成的订单才能退款）
        if (!order.getStatus().equals(OrderStatusEnum.COMPLETED.getCode())) {
            throw new BusinessException(ErrorCode.PAY_STATUS_ERROR);
        }

        // 模拟退款成功
        // TODO: 实际应该调用第三方支付平台的退款接口

        // 更新订单状态为已取消
        order.setStatus(OrderStatusEnum.CANCELLED.getCode());
        orderMapper.updateById(order);

        log.info("退款成功, 订单ID: {}", orderId);
    }

    /**
     * 生成支付二维码URL（模拟）
     *
     * @param order 订单
     * @return 二维码URL
     */
    private String generateQrCodeUrl(Order order) {
        // 模拟生成支付二维码URL
        // 实际应该调用支付宝/微信支付的API
        PayTypeEnum payTypeEnum = PayTypeEnum.getByCode(order.getPayType());
        String payType = payTypeEnum != null ? payTypeEnum.getMessage() : "支付宝";
        return String.format("https://pay.example.com/qrcode?orderNo=%s&amount=%s&type=%s",
                order.getOrderNo(), order.getPayAmount(), payType);
    }
}
