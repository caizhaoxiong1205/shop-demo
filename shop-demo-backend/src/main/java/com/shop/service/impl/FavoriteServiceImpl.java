package com.shop.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.entity.Favorite;
import com.shop.entity.Product;
import com.shop.mapper.FavoriteMapper;
import com.shop.mapper.ProductMapper;
import com.shop.service.FavoriteService;
import com.shop.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品收藏服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final ProductMapper productMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addFavorite(Long userId, Long productId) {
        log.info("添加收藏, 用户ID: {}, 商品ID: {}", userId, productId);

        // 检查商品是否存在
        Product product = productMapper.selectById(productId);
        if (product == null) {
            throw new BusinessException(ErrorCode.PRODUCT_NOT_FOUND);
        }

        // 检查是否已收藏
        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorite::getUserId, userId);
        queryWrapper.eq(Favorite::getProductId, productId);
        Favorite existFavorite = favoriteMapper.selectOne(queryWrapper);
        if (existFavorite != null) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "已收藏该商品");
        }

        // 添加收藏
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setProductId(productId);
        favoriteMapper.insert(favorite);

        log.info("收藏添加成功, 收藏ID: {}", favorite.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFavorite(Long userId, Long productId) {
        log.info("取消收藏, 用户ID: {}, 商品ID: {}", userId, productId);

        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorite::getUserId, userId);
        queryWrapper.eq(Favorite::getProductId, productId);
        favoriteMapper.delete(queryWrapper);

        log.info("收藏取消成功");
    }

    @Override
    public boolean isFavorite(Long userId, Long productId) {
        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorite::getUserId, userId);
        queryWrapper.eq(Favorite::getProductId, productId);
        return favoriteMapper.selectCount(queryWrapper) > 0;
    }

    @Override
    public IPage<ProductVO> listFavorites(Integer current, Integer size, Long userId) {
        // 查询用户收藏的商品ID
        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorite::getUserId, userId);
        queryWrapper.orderByDesc(Favorite::getCreateTime);

        Page<Favorite> page = new Page<>(current, size);
        IPage<Favorite> favoritePage = favoriteMapper.selectPage(page, queryWrapper);

        if (CollUtil.isEmpty(favoritePage.getRecords())) {
            Page<ProductVO> voPage = new Page<>(current, size, 0);
            voPage.setRecords(CollUtil.newArrayList());
            return voPage;
        }

        // 查询商品详情
        List<Long> productIds = favoritePage.getRecords().stream()
                .map(Favorite::getProductId)
                .collect(Collectors.toList());

        LambdaQueryWrapper<Product> productQuery = new LambdaQueryWrapper<>();
        productQuery.in(Product::getId, productIds);
        productQuery.eq(Product::getStatus, 1);

        List<Product> products = productMapper.selectList(productQuery);

        // 转换为VO
        List<ProductVO> productVOList = products.stream()
                .map(product -> {
                    ProductVO vo = convertToVO(product, userId);
                    vo.setIsFavorite(true);
                    return vo;
                })
                .collect(Collectors.toList());

        Page<ProductVO> voPage = new Page<>(current, size, favoritePage.getTotal());
        voPage.setRecords(productVOList);

        return voPage;
    }

    @Override
    public Long getFavoriteCount(Long userId) {
        LambdaQueryWrapper<Favorite> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Favorite::getUserId, userId);
        return favoriteMapper.selectCount(queryWrapper);
    }

    /**
     * 转换为VO
     *
     * @param product 商品实体
     * @param userId  用户ID
     * @return 商品VO
     */
    private ProductVO convertToVO(Product product, Long userId) {
        // 简单转换，实际可以调用ProductService中的方法
        ProductVO vo = new ProductVO();
        vo.setId(product.getId());
        vo.setName(product.getName());
        vo.setCategoryId(product.getCategoryId());
        vo.setPrice(product.getPrice());
        vo.setOriginalPrice(product.getOriginalPrice());
        vo.setStock(product.getStock());
        vo.setSales(product.getSales());
        vo.setStatus(product.getStatus());
        vo.setIsFavorite(true);
        return vo;
    }
}
