package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 商品Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 分页查询商品列表
     *
     * @param page         分页对象
     * @param categoryId  分类ID
     * @param keyword     关键词
     * @param status      状态
     * @param orderBy     排序字段
     * @param orderDirection 排序方向
     * @return 商品分页结果
     */
    IPage<Product> selectProductPage(
            Page<Product> page,
            @Param("categoryId") Long categoryId,
            @Param("keyword") String keyword,
            @Param("status") Integer status,
            @Param("orderBy") String orderBy,
            @Param("orderDirection") String orderDirection
    );
}
