package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.vo.ProductVO;

/**
 * 商品收藏服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface FavoriteService {

    /**
     * 添加收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    void addFavorite(Long userId, Long productId);

    /**
     * 取消收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     */
    void removeFavorite(Long userId, Long productId);

    /**
     * 检查是否已收藏
     *
     * @param userId    用户ID
     * @param productId 商品ID
     * @return true-已收藏，false-未收藏
     */
    boolean isFavorite(Long userId, Long productId);

    /**
     * 分页查询用户收藏的商品
     *
     * @param current 当前页
     * @param size    每页大小
     * @param userId  用户ID
     * @return 商品分页结果
     */
    IPage<ProductVO> listFavorites(Integer current, Integer size, Long userId);

    /**
     * 获取用户收藏数量
     *
     * @param userId 用户ID
     * @return 收藏数量
     */
    Long getFavoriteCount(Long userId);
}
