package com.shop.service;

import com.shop.vo.CategoryVO;

import java.util.List;

/**
 * 商品分类服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface CategoryService {

    /**
     * 获取分类树
     *
     * @return 分类树列表
     */
    List<CategoryVO> getCategoryTree();

    /**
     * 获取所有分类（平铺）
     *
     * @return 分类列表
     */
    List<CategoryVO> listCategories();

    /**
     * 根据ID查询分类
     *
     * @param categoryId 分类ID
     * @return 分类VO
     */
    CategoryVO getCategoryById(Long categoryId);

    /**
     * 根据父ID查询子分类
     *
     * @param parentId 父分类ID
     * @return 子分类列表
     */
    List<CategoryVO> getChildrenByParentId(Long parentId);
}
