package com.shop.service;

import com.shop.dto.AddressDTO;
import com.shop.vo.AddressVO;

import java.util.List;

/**
 * 收货地址服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface AddressService {

    /**
     * 添加收货地址
     *
     * @param userId     用户ID
     * @param addressDTO 地址DTO
     * @return 地址ID
     */
    Long addAddress(Long userId, AddressDTO addressDTO);

    /**
     * 更新收货地址
     *
     * @param userId     用户ID
     * @param addressId  地址ID
     * @param addressDTO 地址DTO
     */
    void updateAddress(Long userId, Long addressId, AddressDTO addressDTO);

    /**
     * 删除收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    void deleteAddress(Long userId, Long addressId);

    /**
     * 设置默认地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     */
    void setDefaultAddress(Long userId, Long addressId);

    /**
     * 获取用户的所有收货地址
     *
     * @param userId 用户ID
     * @return 收货地址列表
     */
    List<AddressVO> listAddresses(Long userId);

    /**
     * 根据ID查询收货地址
     *
     * @param userId    用户ID
     * @param addressId 地址ID
     * @return 收货地址VO
     */
    AddressVO getAddressById(Long userId, Long addressId);
}
