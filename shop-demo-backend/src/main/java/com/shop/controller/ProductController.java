package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.common.model.Result;
import com.shop.service.ProductService;
import com.shop.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
@Tag(name = "商品管理", description = "商品相关接口")
public class ProductController {

    private final ProductService productService;

    /**
     * 根据ID查询商品详情
     */
    @GetMapping("/{productId}")
    @Operation(summary = "根据ID查询商品详情")
    public Result<ProductVO> getProductById(
            @PathVariable Long productId,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        ProductVO productVO = productService.getProductById(productId, userId);
        return Result.success(productVO);
    }

    /**
     * 分页查询商品列表
     */
    @GetMapping
    @Operation(summary = "分页查询商品列表")
    public Result<IPage<ProductVO>> listProducts(
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "分类ID") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "状态") @RequestParam(required = false) Integer status,
            @Parameter(description = "排序字段") @RequestParam(required = false) String orderBy,
            @Parameter(description = "排序方向") @RequestParam(required = false) String orderDirection,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        IPage<ProductVO> page = productService.listProducts(
                current, size, categoryId, keyword, status, orderBy, orderDirection, userId);
        return Result.success(page);
    }

    /**
     * 搜索商品
     */
    @GetMapping("/search")
    @Operation(summary = "搜索商品")
    public Result<List<ProductVO>> searchProducts(
            @Parameter(description = "关键词") @RequestParam String keyword,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {
        List<ProductVO> products = productService.searchProducts(keyword, userId);
        return Result.success(products);
    }
}
