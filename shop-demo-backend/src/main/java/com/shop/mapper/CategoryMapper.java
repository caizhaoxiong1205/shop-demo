package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品分类Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

}
