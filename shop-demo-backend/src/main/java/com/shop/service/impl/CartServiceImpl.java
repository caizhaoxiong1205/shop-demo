package com.shop.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.dto.CartAddDTO;
import com.shop.dto.CartUpdateDTO;
import com.shop.entity.Cart;
import com.shop.entity.Product;
import com.shop.mapper.CartMapper;
import com.shop.mapper.ProductMapper;
import com.shop.service.CartService;
import com.shop.vo.CartVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 购物车服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartMapper cartMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addToCart(Long userId, CartAddDTO cartAddDTO) {
        log.info("添加商品到购物车, 用户ID: {}, 商品ID: {}, 数量: {}", userId, cartAddDTO.getProductId(), cartAddDTO.getQuantity());

        // 检查商品是否存在
        Product product = productMapper.selectById(cartAddDTO.getProductId());
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 检查商品是否上架
        if (product.getStatus() == 0) {
            throw new BusinessException(ErrorCode.PRODUCT_OFF_SHELF);
        }

        // 检查库存是否充足
        if (product.getStock() < cartAddDTO.getQuantity()) {
            throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK);
        }

        // 检查购物车是否已存在该商品
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        queryWrapper.eq(Cart::getProductId, cartAddDTO.getProductId());
        Cart existCart = cartMapper.selectOne(queryWrapper);

        if (existCart != null) {
            // 已存在，更新数量
            int newQuantity = existCart.getQuantity() + cartAddDTO.getQuantity();
            if (newQuantity > product.getStock()) {
                throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK);
            }
            existCart.setQuantity(newQuantity);
            cartMapper.updateById(existCart);
        } else {
            // 不存在，新增
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(cartAddDTO.getProductId());
            cart.setQuantity(cartAddDTO.getQuantity());
            cartMapper.insert(cart);
        }

        log.info("购物车添加成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCartItem(Long userId, Long cartId, CartUpdateDTO cartUpdateDTO) {
        log.info("更新购物车商品, 用户ID: {}, 购物车ID: {}, 数量: {}", userId, cartId, cartUpdateDTO.getQuantity());

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }

        // 校验购物车归属
        if (!cart.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 检查商品库存
        Product product = productMapper.selectById(cart.getProductId());
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        if (cartUpdateDTO.getQuantity() > product.getStock()) {
            throw new BusinessException(ErrorCode.PRODUCT_OUT_OF_STOCK);
        }

        cart.setQuantity(cartUpdateDTO.getQuantity());
        cartMapper.updateById(cart);

        log.info("购物车更新成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFromCart(Long userId, Long cartId) {
        log.info("删除购物车商品, 用户ID: {}, 购物车ID: {}", userId, cartId);

        Cart cart = cartMapper.selectById(cartId);
        if (cart == null) {
            throw new BusinessException(ErrorCode.CART_ITEM_NOT_FOUND);
        }

        // 校验购物车归属
        if (!cart.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        cartMapper.deleteById(cartId);

        log.info("购物车删除成功");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void clearCart(Long userId) {
        log.info("清空购物车, 用户ID: {}", userId);

        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        cartMapper.delete(queryWrapper);

        log.info("购物车清空成功");
    }

    @Override
    public List<CartVO> listCartItems(Long userId) {
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        queryWrapper.orderByDesc(Cart::getUpdateTime);

        List<Cart> cartList = cartMapper.selectList(queryWrapper);

        if (CollUtil.isEmpty(cartList)) {
            return CollUtil.newArrayList();
        }

        // 批量查询商品
        List<Long> productIds = cartList.stream()
                .map(Cart::getProductId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Product> productQuery = new LambdaQueryWrapper<>();
        productQuery.in(Product::getId, productIds);
        List<Product> products = productMapper.selectList(productQuery);

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // 转换为VO
        return cartList.stream()
                .map(cart -> {
                    Product product = productMap.get(cart.getProductId());
                    CartVO vo = convertToVO(cart, product);
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public BigDecimal calculateCartTotal(Long userId) {
        List<CartVO> cartItems = listCartItems(userId);
        return cartItems.stream()
                .map(CartVO::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Override
    public List<CartVO> getCartItemsByIds(Long userId, List<Long> cartIds) {
        LambdaQueryWrapper<Cart> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Cart::getUserId, userId);
        queryWrapper.in(Cart::getId, cartIds);

        List<Cart> cartList = cartMapper.selectList(queryWrapper);

        if (CollUtil.isEmpty(cartList)) {
            return CollUtil.newArrayList();
        }

        // 批量查询商品
        List<Long> productIds = cartList.stream()
                .map(Cart::getProductId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Product> productQuery = new LambdaQueryWrapper<>();
        productQuery.in(Product::getId, productIds);
        List<Product> products = productMapper.selectList(productQuery);

        Map<Long, Product> productMap = products.stream()
                .collect(Collectors.toMap(Product::getId, p -> p));

        // 转换为VO
        return cartList.stream()
                .map(cart -> {
                    Product product = productMap.get(cart.getProductId());
                    return convertToVO(cart, product);
                })
                .collect(Collectors.toList());
    }

    /**
     * 转换为VO
     *
     * @param cart    购物车实体
     * @param product 商品实体
     * @return 购物车VO
     */
    private CartVO convertToVO(Cart cart, Product product) {
        CartVO vo = new CartVO();
        vo.setId(cart.getId());
        vo.setProductId(cart.getProductId());
        vo.setQuantity(cart.getQuantity());
        vo.setUpdateTime(cart.getUpdateTime());

        if (product != null) {
            vo.setProductName(product.getName());
            vo.setProductPrice(product.getPrice());
            vo.setStock(product.getStock());
            vo.setStatus(product.getStatus());
            // 解析商品图片
            if (product.getImages() != null && !product.getImages().isEmpty()) {
                // 简单取第一张图片
                vo.setProductImage(product.getImages().replace("[", "").replace("]", "").replace("\"", "").split(",")[0]);
            }
            // 计算小计
            vo.setSubtotal(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        }

        return vo;
    }
}
