package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.entity.Category;
import com.shop.mapper.CategoryMapper;
import com.shop.service.CategoryService;
import com.shop.vo.CategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<CategoryVO> getCategoryTree() {
        // 查询所有分类
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getSort);
        List<Category> categories = categoryMapper.selectList(queryWrapper);

        if (CollUtil.isEmpty(categories)) {
            return new ArrayList<>();
        }

        // 转换为VO
        List<CategoryVO> categoryVOList = categories.stream()
                .map(category -> BeanUtil.copyProperties(category, CategoryVO.class))
                .collect(Collectors.toList());

        // 构建树形结构
        return buildTree(categoryVOList, 0L);
    }

    @Override
    public List<CategoryVO> listCategories() {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByAsc(Category::getSort);
        List<Category> categories = categoryMapper.selectList(queryWrapper);

        return categories.stream()
                .map(category -> BeanUtil.copyProperties(category, CategoryVO.class))
                .collect(Collectors.toList());
    }

    @Override
    public CategoryVO getCategoryById(Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BusinessException(ErrorCode.CATEGORY_NOT_FOUND);
        }
        return BeanUtil.copyProperties(category, CategoryVO.class);
    }

    @Override
    public List<CategoryVO> getChildrenByParentId(Long parentId) {
        LambdaQueryWrapper<Category> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Category::getParentId, parentId);
        queryWrapper.orderByAsc(Category::getSort);
        List<Category> categories = categoryMapper.selectList(queryWrapper);

        return categories.stream()
                .map(category -> BeanUtil.copyProperties(category, CategoryVO.class))
                .collect(Collectors.toList());
    }

    /**
     * 构建树形结构
     *
     * @param categoryVOList 分类VO列表
     * @param parentId      父分类ID
     * @return 树形分类列表
     */
    private List<CategoryVO> buildTree(List<CategoryVO> categoryVOList, Long parentId) {
        List<CategoryVO> tree = new ArrayList<>();

        for (CategoryVO categoryVO : categoryVOList) {
            if (categoryVO.getParentId().equals(parentId)) {
                // 递归查找子节点
                List<CategoryVO> children = buildTree(categoryVOList, categoryVO.getId());
                if (CollUtil.isNotEmpty(children)) {
                    categoryVO.setChildren(children);
                }
                tree.add(categoryVO);
            }
        }

        return tree;
    }
}
