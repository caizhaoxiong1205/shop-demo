package com.shop.service;

import com.shop.dto.CartAddDTO;
import com.shop.dto.CartUpdateDTO;
import com.shop.vo.CartVO;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface CartService {

    /**
     * 添加商品到购物车
     *
     * @param userId     用户ID
     * @param cartAddDTO 购物车添加DTO
     */
    void addToCart(Long userId, CartAddDTO cartAddDTO);

    /**
     * 更新购物车商品数量
     *
     * @param userId        用户ID
     * @param cartId        购物车ID
     * @param cartUpdateDTO 购物车更新DTO
     */
    void updateCartItem(Long userId, Long cartId, CartUpdateDTO cartUpdateDTO);

    /**
     * 删除购物车商品
     *
     * @param userId 用户ID
     * @param cartId 购物车ID
     */
    void removeFromCart(Long userId, Long cartId);

    /**
     * 清空购物车
     *
     * @param userId 用户ID
     */
    void clearCart(Long userId);

    /**
     * 获取用户购物车列表
     *
     * @param userId 用户ID
     * @return 购物车列表
     */
    List<CartVO> listCartItems(Long userId);

    /**
     * 计算购物车总金额
     *
     * @param userId 用户ID
     * @return 总金额
     */
    BigDecimal calculateCartTotal(Long userId);

    /**
     * 根据购物车ID获取商品ID和数量
     *
     * @param userId 用户ID
     * @param cartIds 购物车ID列表
     * @return 购物车VO列表
     */
    List<CartVO> getCartItemsByIds(Long userId, List<Long> cartIds);
}
