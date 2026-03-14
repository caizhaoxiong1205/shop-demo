package com.shop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 支付DTO
 *
 * @author claude
 * @since 2026-03-13
 */
@Data
@Schema(description = "支付DTO")
public class PayDTO {

    /**
     * 订单ID
     */
    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID")
    private Long orderId;

    /**
     * 支付方式(1:支付宝,2:微信,3:银行卡)
     */
    @NotNull(message = "支付方式不能为空")
    @Schema(description = "支付方式")
    private Integer payType;
}
