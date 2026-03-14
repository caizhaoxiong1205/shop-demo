package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.Order;
import org.apache.ibatis.annotations.Mapper;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {

    /**
     * 分页查询用户订单
     *
     * @param page        分页对象
     * @param userId      用户ID
     * @param status      订单状态
     * @param startTime   开始时间
     * @param endTime     结束时间
     * @return 订单分页结果
     */
    IPage<Order> selectOrderPage(
            Page<Order> page,
            Long userId,
            Integer status,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
}
