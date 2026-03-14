package com.shop.common.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 错误码枚举
 *
 * @author claude
 * @since 2026-03-13
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {

    // 通用错误码 (1000-1999)
    SUCCESS(200, "操作成功"),
    PARAM_ERROR(400, "请求参数错误"),
    UNAUTHORIZED(401, "未授权，请先登录"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源不存在"),
    SYSTEM_ERROR(500, "系统内部错误"),

    // 用户模块错误码 (2000-2999)
    USER_NOT_FOUND(2001, "用户不存在"),
    USER_ALREADY_EXISTS(2002, "用户已存在"),
    USER_PASSWORD_ERROR(2003, "用户名或密码错误"),
    USER_DISABLED(2004, "用户已被禁用"),
    USER_EMAIL_EXISTS(2005, "邮箱已被注册"),
    USER_PHONE_EXISTS(2006, "手机号已被注册"),

    // 商品模块错误码 (3000-3999)
    PRODUCT_NOT_FOUND(3001, "商品不存在"),
    PRODUCT_OUT_OF_STOCK(3002, "商品库存不足"),
    PRODUCT_OFF_SHELF(3003, "商品已下架"),
    CATEGORY_NOT_FOUND(3004, "分类不存在"),

    // 购物车模块错误码 (4000-4999)
    CART_ITEM_NOT_FOUND(4001, "购物车商品不存在"),
    CART_ITEM_COUNT_INVALID(4002, "购物车商品数量无效"),

    // 订单模块错误码 (5000-5999)
    ORDER_NOT_FOUND(5001, "订单不存在"),
    ORDER_STATUS_ERROR(5002, "订单状态错误"),
    ORDER_CANNOT_CANCEL(5003, "订单不能取消"),
    ORDER_CANNOT_PAY(5004, "订单不能支付"),
    ADDRESS_NOT_FOUND(5005, "收货地址不存在"),
    ADDRESS_DEFAULT_EXISTS(5006, "已存在默认地址"),

    // 支付模块错误码 (6000-6999)
    PAY_FAILED(6001, "支付失败"),
    PAY_CALLBACK_ERROR(6002, "支付回调处理失败"),
    PAY_STATUS_ERROR(6003, "支付状态错误"),
    REFUND_FAILED(6004, "退款失败"),

    // 后台管理模块错误码 (7000-7999)
    ADMIN_NOT_FOUND(7001, "管理员不存在"),
    ADMIN_PASSWORD_ERROR(7002, "管理员密码错误"),
    ADMIN_DISABLED(7003, "管理员已被禁用");

    /**
     * 错误码
     */
    private final Integer code;

    /**
     * 错误信息
     */
    private final String message;
}
