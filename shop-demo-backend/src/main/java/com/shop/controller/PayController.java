package com.shop.controller;

import com.shop.common.model.Result;
import com.shop.dto.PayDTO;
import com.shop.entity.Order;
import com.shop.service.PayService;
import com.shop.vo.PayVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 支付控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/pay")
@RequiredArgsConstructor
@Tag(name = "支付管理", description = "支付相关接口")
public class PayController {

    private final PayService payService;

    /**
     * 创建支付订单
     */
    @PostMapping
    @Operation(summary = "创建支付订单")
    public Result<PayVO> createPay(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody PayDTO payDTO) {
        PayVO payVO = payService.createPay(userId, payDTO);
        return Result.success(payVO);
    }

    /**
     * 支付回调（模拟）
     */
    @PostMapping("/callback/{orderId}")
    @Operation(summary = "支付回调（模拟）")
    public Result<Void> payCallback(@PathVariable Long orderId) {
        payService.payCallback(orderId);
        return Result.success();
    }

    /**
     * 查询支付状态
     */
    @GetMapping("/status/{orderId}")
    @Operation(summary = "查询支付状态")
    public Result<Order> getPayStatus(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        Order order = payService.getPayStatus(userId, orderId);
        return Result.success(order);
    }

    /**
     * 申请退款
     */
    @PostMapping("/refund/{orderId}")
    @Operation(summary = "申请退款")
    public Result<Void> refund(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long orderId) {
        payService.refund(userId, orderId);
        return Result.success();
    }
}
