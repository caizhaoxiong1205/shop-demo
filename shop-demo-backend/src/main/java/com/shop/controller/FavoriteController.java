package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.common.model.Result;
import com.shop.service.FavoriteService;
import com.shop.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品收藏控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/favorites")
@RequiredArgsConstructor
@Tag(name = "商品收藏管理", description = "商品收藏相关接口")
public class FavoriteController {

    private final FavoriteService favoriteService;

    /**
     * 添加收藏
     */
    @PostMapping("/{productId}")
    @Operation(summary = "添加收藏")
    public Result<Void> addFavorite(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId) {
        favoriteService.addFavorite(userId, productId);
        return Result.success();
    }

    /**
     * 取消收藏
     */
    @DeleteMapping("/{productId}")
    @Operation(summary = "取消收藏")
    public Result<Void> removeFavorite(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId) {
        favoriteService.removeFavorite(userId, productId);
        return Result.success();
    }

    /**
     * 检查是否已收藏
     */
    @GetMapping("/{productId}/check")
    @Operation(summary = "检查是否已收藏")
    public Result<Boolean> isFavorite(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long productId) {
        boolean isFavorite = favoriteService.isFavorite(userId, productId);
        return Result.success(isFavorite);
    }

    /**
     * 分页查询用户收藏的商品
     */
    @GetMapping
    @Operation(summary = "分页查询用户收藏的商品")
    public Result<IPage<ProductVO>> listFavorites(
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size) {
        IPage<ProductVO> page = favoriteService.listFavorites(current, size, userId);
        return Result.success(page);
    }

    /**
     * 获取用户收藏数量
     */
    @GetMapping("/count")
    @Operation(summary = "获取用户收藏数量")
    public Result<Long> getFavoriteCount(@RequestHeader("X-User-Id") Long userId) {
        Long count = favoriteService.getFavoriteCount(userId);
        return Result.success(count);
    }
}
