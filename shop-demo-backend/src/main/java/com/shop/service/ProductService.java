package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.entity.Product;
import com.shop.vo.ProductVO;

import java.util.List;

/**
 * 商品服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface ProductService {

    /**
     * 根据ID查询商品详情
     *
     * @param productId 商品ID
     * @param userId    用户ID（可选）
     * @return 商品详情VO
     */
    ProductVO getProductById(Long productId, Long userId);

    /**
     * 分页查询商品列表
     *
     * @param current       当前页
     * @param size          每页大小
     * @param categoryId    分类ID（可选）
     * @param keyword       关键词（可选）
     * @param status        状态（可选）
     * @param orderBy       排序字段（可选）
     * @param orderDirection 排序方向（可选）
     * @param userId        用户ID（可选）
     * @return 商品分页结果
     */
    IPage<ProductVO> listProducts(
            Integer current,
            Integer size,
            Long categoryId,
            String keyword,
            Integer status,
            String orderBy,
            String orderDirection,
            Long userId
    );

    /**
     * 搜索商品
     *
     * @param keyword 关键词
     * @param userId  用户ID（可选）
     * @return 商品列表
     */
    List<ProductVO> searchProducts(String keyword, Long userId);

    /**
     * 增加商品销量
     *
     * @param productId 商品ID
     * @param quantity  数量
     */
    void increaseSales(Long productId, Integer quantity);
}
