package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.OrderItem;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单详情Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface OrderItemMapper extends BaseMapper<OrderItem> {

}
