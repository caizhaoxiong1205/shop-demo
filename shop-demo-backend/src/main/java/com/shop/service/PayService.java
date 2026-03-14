package com.shop.service;

import com.shop.dto.PayDTO;
import com.shop.entity.Order;
import com.shop.vo.PayVO;

/**
 * 支付服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface PayService {

    /**
     * 创建支付订单
     *
     * @param userId 用户ID
     * @param payDTO 支付DTO
     * @return 支付VO
     */
    PayVO createPay(Long userId, PayDTO payDTO);

    /**
     * 支付回调（模拟）
     *
     * @param orderId 订单ID
     * @return 是否成功
     */
    boolean payCallback(Long orderId);

    /**
     * 查询支付状态
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     * @return 订单
     */
    Order getPayStatus(Long userId, Long orderId);

    /**
     * 申请退款（模拟）
     *
     * @param userId  用户ID
     * @param orderId 订单ID
     */
    void refund(Long userId, Long orderId);
}
