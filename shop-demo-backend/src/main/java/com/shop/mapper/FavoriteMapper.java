package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品收藏Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {

}
