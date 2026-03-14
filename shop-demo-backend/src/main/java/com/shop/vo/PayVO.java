package com.shop.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 支付VO
 *
 * @author claude
 * @since 2026-03-13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "支付VO")
public class PayVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     */
    @Schema(description = "订单ID")
    private Long orderId;

    /**
     * 订单号
     */
    @Schema(description = "订单号")
    private String orderNo;

    /**
     * 支付金额
     */
    @Schema(description = "支付金额")
    private String payAmount;

    /**
     * 支付方式
     */
    @Schema(description = "支付方式")
    private Integer payType;

    /**
     * 支付二维码URL（模拟）
     */
    @Schema(description = "支付二维码URL")
    private String qrCodeUrl;
}
