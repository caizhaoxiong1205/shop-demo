package com.shop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

/**
 * 订单创建DTO
 *
 * @author claude
 * @since 2026-03-13
 */
@Data
@Schema(description = "订单创建DTO")
public class OrderCreateDTO {

    /**
     * 购物车ID列表
     */
    @NotEmpty(message = "请选择商品")
    @Schema(description = "购物车ID列表")
    private List<Long> cartIds;

    /**
     * 收货地址ID
     */
    @NotNull(message = "请选择收货地址")
    @Schema(description = "收货地址ID")
    private Long addressId;

    /**
     * 支付方式(1:支付宝,2:微信,3:银行卡)
     */
    @NotNull(message = "请选择支付方式")
    @Schema(description = "支付方式")
    private Integer payType;
}
