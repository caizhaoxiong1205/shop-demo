package com.shop.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 支付类型枚举
 *
 * @author claude
 * @since 2026-03-13
 */
@Getter
@AllArgsConstructor
public enum PayTypeEnum {

    /**
     * 支付宝
     */
    ALIPAY(1, "支付宝"),

    /**
     * 微信支付
     */
    WECHAT_PAY(2, "微信支付"),

    /**
     * 银行卡
     */
    BANK_CARD(3, "银行卡");

    /**
     * 支付类型码
     */
    private final Integer code;

    /**
     * 支付类型描述
     */
    private final String message;

    /**
     * 根据支付类型码获取枚举
     *
     * @param code 支付类型码
     * @return 枚举
     */
    public static PayTypeEnum getByCode(Integer code) {
        for (PayTypeEnum payTypeEnum : values()) {
            if (payTypeEnum.getCode().equals(code)) {
                return payTypeEnum;
            }
        }
        return null;
    }
}
