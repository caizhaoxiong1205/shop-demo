package com.shop.controller;

import com.shop.common.model.Result;
import com.shop.dto.CartAddDTO;
import com.shop.dto.CartUpdateDTO;
import com.shop.service.CartService;
import com.shop.vo.CartVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

/**
 * 购物车控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/cart")
@RequiredArgsConstructor
@Tag(name = "购物车管理", description = "购物车相关接口")
public class CartController {

    private final CartService cartService;

    /**
     * 添加商品到购物车
     */
    @PostMapping
    @Operation(summary = "添加商品到购物车")
    public Result<Void> addToCart(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody CartAddDTO cartAddDTO) {
        cartService.addToCart(userId, cartAddDTO);
        return Result.success();
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/{cartId}")
    @Operation(summary = "更新购物车商品数量")
    public Result<Void> updateCartItem(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long cartId,
            @Valid @RequestBody CartUpdateDTO cartUpdateDTO) {
        cartService.updateCartItem(userId, cartId, cartUpdateDTO);
        return Result.success();
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/{cartId}")
    @Operation(summary = "删除购物车商品")
    public Result<Void> removeFromCart(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long cartId) {
        cartService.removeFromCart(userId, cartId);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @DeleteMapping("/clear")
    @Operation(summary = "清空购物车")
    public Result<Void> clearCart(@RequestHeader("X-User-Id") Long userId) {
        cartService.clearCart(userId);
        return Result.success();
    }

    /**
     * 获取用户购物车列表
     */
    @GetMapping
    @Operation(summary = "获取用户购物车列表")
    public Result<List<CartVO>> listCartItems(@RequestHeader("X-User-Id") Long userId) {
        List<CartVO> cartItems = cartService.listCartItems(userId);
        return Result.success(cartItems);
    }

    /**
     * 计算购物车总金额
     */
    @GetMapping("/total")
    @Operation(summary = "计算购物车总金额")
    public Result<BigDecimal> calculateCartTotal(@RequestHeader("X-User-Id") Long userId) {
        BigDecimal total = cartService.calculateCartTotal(userId);
        return Result.success(total);
    }
}
