package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 收货地址Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface AddressMapper extends BaseMapper<Address> {

    /**
     * 取消用户的所有默认地址
     *
     * @param userId 用户ID
     * @return 影响行数
     */
    int cancelDefaultByUserId(@Param("userId") Long userId);

    /**
     * 获取用户的默认地址
     *
     * @param userId 用户ID
     * @return 默认地址
     */
    Address getDefaultByUserId(@Param("userId") Long userId);
}
