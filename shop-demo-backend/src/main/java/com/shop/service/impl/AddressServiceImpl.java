package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.dto.AddressDTO;
import com.shop.entity.Address;
import com.shop.mapper.AddressMapper;
import com.shop.service.AddressService;
import com.shop.vo.AddressVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 收货地址服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AddressServiceImpl implements AddressService {

    private final AddressMapper addressMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addAddress(Long userId, AddressDTO addressDTO) {
        log.info("添加收货地址, 用户ID: {}", userId);

        // 如果设置为默认，先取消其他默认地址
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault() == 1) {
            addressMapper.cancelDefaultByUserId(userId);
        }

        Address address = BeanUtil.copyProperties(addressDTO, Address.class);
        address.setUserId(userId);
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }

        int result = addressMapper.insert(address);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("收货地址添加成功, 地址ID: {}", address.getId());
        return address.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAddress(Long userId, Long addressId, AddressDTO addressDTO) {
        log.info("更新收货地址, 用户ID: {}, 地址ID: {}", userId, addressId);

        Address address = addressMapper.selectById(addressId);
        if (address == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 校验地址归属
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 如果设置为默认，先取消其他默认地址
        if (addressDTO.getIsDefault() != null && addressDTO.getIsDefault() == 1) {
            addressMapper.cancelDefaultByUserId(userId);
        }

        // 更新字段
        if (addressDTO.getReceiverName() != null) {
            address.setReceiverName(addressDTO.getReceiverName());
        }
        if (addressDTO.getReceiverPhone() != null) {
            address.setReceiverPhone(addressDTO.getReceiverPhone());
        }
        if (addressDTO.getProvince() != null) {
            address.setProvince(addressDTO.getProvince());
        }
        if (addressDTO.getCity() != null) {
            address.setCity(addressDTO.getCity());
        }
        if (addressDTO.getDistrict() != null) {
            address.setDistrict(addressDTO.getDistrict());
        }
        if (addressDTO.getDetailAddress() != null) {
            address.setDetailAddress(addressDTO.getDetailAddress());
        }
        if (addressDTO.getIsDefault() != null) {
            address.setIsDefault(addressDTO.getIsDefault());
        }

        int result = addressMapper.updateById(address);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("收货地址更新成功, 地址ID: {}", addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAddress(Long userId, Long addressId) {
        log.info("删除收货地址, 用户ID: {}, 地址ID: {}", userId, addressId);

        Address address = addressMapper.selectById(addressId);
        if (address == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 校验地址归属
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        int result = addressMapper.deleteById(addressId);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("收货地址删除成功, 地址ID: {}", addressId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefaultAddress(Long userId, Long addressId) {
        log.info("设置默认地址, 用户ID: {}, 地址ID: {}", userId, addressId);

        Address address = addressMapper.selectById(addressId);
        if (address == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 校验地址归属
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        // 取消其他默认地址
        addressMapper.cancelDefaultByUserId(userId);

        // 设置当前地址为默认
        address.setIsDefault(1);
        int result = addressMapper.updateById(address);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("默认地址设置成功, 地址ID: {}", addressId);
    }

    @Override
    public List<AddressVO> listAddresses(Long userId) {
        LambdaQueryWrapper<Address> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Address::getUserId, userId);
        queryWrapper.orderByDesc(Address::getIsDefault);
        queryWrapper.orderByDesc(Address::getCreateTime);

        List<Address> addresses = addressMapper.selectList(queryWrapper);
        if (CollUtil.isEmpty(addresses)) {
            return CollUtil.newArrayList();
        }

        return addresses.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public AddressVO getAddressById(Long userId, Long addressId) {
        Address address = addressMapper.selectById(addressId);
        if (address == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND);
        }

        // 校验地址归属
        if (!address.getUserId().equals(userId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }

        return convertToVO(address);
    }

    /**
     * 转换为VO
     *
     * @param address 地址实体
     * @return 地址VO
     */
    private AddressVO convertToVO(Address address) {
        AddressVO vo = BeanUtil.copyProperties(address, AddressVO.class);
        // 设置完整地址
        vo.setFullAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        return vo;
    }
}
