package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Cart;
import org.apache.ibatis.annotations.Mapper;

/**
 * 购物车Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface CartMapper extends BaseMapper<Cart> {

}
