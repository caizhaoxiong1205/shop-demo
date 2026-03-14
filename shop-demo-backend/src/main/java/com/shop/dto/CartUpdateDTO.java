package com.shop.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 购物车更新DTO
 *
 * @author claude
 * @since 2026-03-13
 */
@Data
@Schema(description = "购物车更新DTO")
public class CartUpdateDTO {

    /**
     * 数量
     */
    @NotNull(message = "数量不能为空")
    @Min(value = 1, message = "数量必须大于0")
    @Schema(description = "数量")
    private Integer quantity;
}
