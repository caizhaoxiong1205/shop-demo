package com.shop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 收货地址DTO
 *
 * @author claude
 * @since 2026-03-13
 */
@Data
@Schema(description = "收货地址DTO")
public class AddressDTO {

    /**
     * 收货人姓名
     */
    @NotBlank(message = "收货人姓名不能为空")
    @Schema(description = "收货人姓名", example = "张三")
    private String receiverName;

    /**
     * 收货人电话
     */
    @NotBlank(message = "收货人电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    @Schema(description = "收货人电话", example = "13800138000")
    private String receiverPhone;

    /**
     * 省份
     */
    @NotBlank(message = "省份不能为空")
    @Schema(description = "省份", example = "广东省")
    private String province;

    /**
     * 城市
     */
    @NotBlank(message = "城市不能为空")
    @Schema(description = "城市", example = "深圳市")
    private String city;

    /**
     * 区县
     */
    @NotBlank(message = "区县不能为空")
    @Schema(description = "区县", example = "南山区")
    private String district;

    /**
     * 详细地址
     */
    @NotBlank(message = "详细地址不能为空")
    @Schema(description = "详细地址", example = "科技园南区某某路123号")
    private String detailAddress;

    /**
     * 是否默认(1:是,0:否)
     */
    @Schema(description = "是否默认", example = "0")
    private Integer isDefault;
}
