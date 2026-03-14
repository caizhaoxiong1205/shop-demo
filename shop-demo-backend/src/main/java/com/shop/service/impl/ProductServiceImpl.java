package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.entity.Category;
import com.shop.entity.Favorite;
import com.shop.entity.Product;
import com.shop.mapper.CategoryMapper;
import com.shop.mapper.FavoriteMapper;
import com.shop.mapper.ProductMapper;
import com.shop.service.ProductService;
import com.shop.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;

    @Override
    public ProductVO getProductById(Long productId, Long userId) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        ProductVO vo = convertToVO(product, userId);

        // 获取分类信息
        if (product.getCategoryId() != null) {
            Category category = categoryMapper.selectById(product.getCategoryId());
            if (category != null) {
                vo.setCategoryName(category.getName());
            }
        }

        return vo;
    }

    @Override
    public IPage<ProductVO> listProducts(
            Integer current,
            Integer size,
            Long categoryId,
            String keyword,
            Integer status,
            String orderBy,
            String orderDirection,
            Long userId) {

        Page<Product> page = new Page<>(current, size);

        // 默认只查询上架商品
        if (status == null) {
            status = 1;
        }

        // 默认按创建时间倒序
        if (StrUtil.isBlank(orderBy)) {
            orderBy = "create_time";
        }
        if (StrUtil.isBlank(orderDirection)) {
            orderDirection = "DESC";
        }

        IPage<Product> productPage = productMapper.selectProductPage(
                page, categoryId, keyword, status, orderBy, orderDirection
        );

        // 转换为VO
        Page<ProductVO> voPage = new Page<>(productPage.getCurrent(), productPage.getSize(), productPage.getTotal());
        List<ProductVO> voList = productPage.getRecords().stream()
                .map(product -> {
                    ProductVO vo = convertToVO(product, userId);
                    // 获取分类信息
                    if (product.getCategoryId() != null) {
                        Category category = categoryMapper.selectById(product.getCategoryId());
                        if (category != null) {
                            vo.setCategoryName(category.getName());
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return voPage;
    }

    @Override
    public List<ProductVO> searchProducts(String keyword, Long userId) {
        if (StrUtil.isBlank(keyword)) {
            return CollUtil.newArrayList();
        }

        LambdaQueryWrapper<Product> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(Product::getName, keyword);
        queryWrapper.eq(Product::getStatus, 1);

        List<Product> products = productMapper.selectList(queryWrapper);

        // 转换为VO
        return products.stream()
                .map(product -> {
                    ProductVO vo = convertToVO(product, userId);
                    // 获取分类信息
                    if (product.getCategoryId() != null) {
                        Category category = categoryMapper.selectById(product.getCategoryId());
                        if (category != null) {
                            vo.setCategoryName(category.getName());
                        }
                    }
                    return vo;
                })
                .collect(Collectors.toList());
    }

    @Override
    public void increaseSales(Long productId, Integer quantity) {
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 增加销量
        product.setSales(product.getSales() + quantity);
        productMapper.updateById(product);
    }

    /**
     * 转换为VO
     *
     * @param product 商品实体
     * @param userId  用户ID（可选）
     * @return 商品VO
     */
    private ProductVO convertToVO(Product product, Long userId) {
        ProductVO vo = BeanUtil.copyProperties(product, ProductVO.class);

        // 解析图片JSON
        if (StrUtil.isNotBlank(product.getImages())) {
            vo.setImages(JSONUtil.toList(product.getImages(), String.class));
        }

        // 检查是否收藏
        if (userId != null) {
            LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Favorite::getUserId, userId);
            queryWrapper.eq(Favorite::getProductId, product.getId());
            Favorite favorite = favoriteMapper.selectOne(queryWrapper);
            vo.setIsFavorite(favorite != null);
        } else {
            vo.setIsFavorite(false);
        }

        return vo;
    }
}
