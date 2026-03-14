package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.dto.OrderCreateDTO;
import com.shop.entity.Order;
import com.shop.entity.OrderItem;
import com.shop.vo.OrderVO;

import java.util.List;

/**
 * 订单服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface OrderService {

    /**
     * 创建订单
     *
     * @param userId        用户ID
     * @param orderCreateDTO 订单创建DTO
     * @return 订单ID
     */
    Long createOrder(Long userId, OrderCreateDTO orderCreateDTO);

    /**
     * 根据ID查询订单详情
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单VO
     */
    OrderVO getOrderById(Long userId, Long orderId);

    /**
     * 分页查询用户订单
     *
     * @param current    当前页
     * @param size       每页大小
     * @param userId     用户ID
     * @param status     订单状态（可选）
     * @return 订单分页结果
     */
    IPage<OrderVO> listOrders(Integer current, Integer size, Long userId, Integer status);

    /**
     * 取消订单
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     */
    void cancelOrder(Long userId, Long orderId);

    /**
     * 确认收货
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     */
    void confirmOrder(Long userId, Long orderId);

    /**
     * 获取订单数量
     *
     * @param userId 用户ID
     * @param status 订单状态（可选）
     * @return 订单数量
     */
    Long getOrderCount(Long userId, Integer status);
}
