package com.shop.controller;

import com.shop.common.model.Result;
import com.shop.service.CategoryService;
import com.shop.vo.CategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/categories")
@RequiredArgsConstructor
@Tag(name = "商品分类管理", description = "商品分类相关接口")
public class CategoryController {

    private final CategoryService categoryService;

    /**
     * 获取分类树
     */
    @GetMapping("/tree")
    @Operation(summary = "获取分类树")
    public Result<List<CategoryVO>> getCategoryTree() {
        List<CategoryVO> categoryTree = categoryService.getCategoryTree();
        return Result.success(categoryTree);
    }

    /**
     * 获取所有分类
     */
    @GetMapping
    @Operation(summary = "获取所有分类")
    public Result<List<CategoryVO>> listCategories() {
        List<CategoryVO> categories = categoryService.listCategories();
        return Result.success(categories);
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{categoryId}")
    @Operation(summary = "根据ID查询分类")
    public Result<CategoryVO> getCategoryById(@PathVariable Long categoryId) {
        CategoryVO category = categoryService.getCategoryById(categoryId);
        return Result.success(category);
    }

    /**
     * 根据父ID查询子分类
     */
    @GetMapping("/children/{parentId}")
    @Operation(summary = "根据父ID查询子分类")
    public Result<List<CategoryVO>> getChildrenByParentId(@PathVariable Long parentId) {
        List<CategoryVO> children = categoryService.getChildrenByParentId(parentId);
        return Result.success(children);
    }
}
