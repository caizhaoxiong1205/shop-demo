package com.shop.common.constant;

/**
 * Redis常量类
 *
 * @author claude
 * @since 2026-03-13
 */
public class RedisConstant {

    private RedisConstant() {}

    /** Token前缀 */
    public static final String TOKEN_PREFIX = "token:";

    /** Token过期时间（秒） - 7天 */
    public static final long TOKEN_EXPIRE_TIME = 7 * 24 * 60 * 60;

    /** 用户信息缓存前缀 */
    public static final String USER_INFO_PREFIX = "user:info:";

    /** 商品缓存前缀 */
    public static final String PRODUCT_PREFIX = "product:";

    /** 购物车缓存前缀 */
    public static final String CART_PREFIX = "cart:";

    /** 分类缓存前缀 */
    public static final String CATEGORY_PREFIX = "category:";

    /** 订单缓存前缀 */
    public static final String ORDER_PREFIX = "order:";

    /** 验证码前缀 */
    public static final String CODE_PREFIX = "code:";

    /** 验证码过期时间（秒） - 5分钟 */
    public static final long CODE_EXPIRE_TIME = 5 * 60;
}
