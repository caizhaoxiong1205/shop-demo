package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.shop.common.model.Result;
import com.shop.dto.OrderCreateDTO;
import com.shop.service.OrderService;
import com.shop.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 订单控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
@Tag(name = "订单管理", description = "订单相关接口")
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     */
    @PostMapping
    @Operation(summary = "创建订单")
    public Result<Long> createOrder(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody OrderCreateDTO orderCreateDTO) {
        Long orderId = orderService.createOrder(userId, orderCreateDTO);
        return Result.success(orderId);
    }

    /**
     * 根据ID查询订单详情
     */
    @GetMapping("/{orderId}")
    @Operation(summary = "根据ID查询订单详情")
    public Result<OrderVO> getOrderById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        OrderVO orderVO = orderService.getOrderById(userId, orderId);
        return Result.success(orderVO);
    }

    /**
     * 分页查询用户订单
     */
    @GetMapping
    @Operation(summary = "分页查询用户订单")
    public Result<IPage<OrderVO>> listOrders(
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "当前页") @RequestParam(defaultValue = "1") Integer current,
            @Parameter(description = "每页大小") @RequestParam(defaultValue = "10") Integer size,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status) {
        IPage<OrderVO> page = orderService.listOrders(current, size, userId, status);
        return Result.success(page);
    }

    /**
     * 取消订单
     */
    @PutMapping("/{orderId}/cancel")
    @Operation(summary = "取消订单")
    public Result<Void> cancelOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        orderService.cancelOrder(userId, orderId);
        return Result.success();
    }

    /**
     * 确认收货
     */
    @PutMapping("/{orderId}/confirm")
    @Operation(summary = "确认收货")
    public Result<Void> confirmOrder(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        orderService.confirmOrder(userId, orderId);
        return Result.success();
    }

    /**
     * 获取订单数量
     */
    @GetMapping("/count")
    @Operation(summary = "获取订单数量")
    public Result<Long> getOrderCount(
            @RequestHeader("X-User-Id") Long userId,
            @Parameter(description = "订单状态") @RequestParam(required = false) Integer status) {
        Long count = orderService.getOrderCount(userId, status);
        return Result.success(count);
    }
}
