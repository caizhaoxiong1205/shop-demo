package com.shop.controller;

import com.shop.common.model.Result;
import com.shop.dto.AddressDTO;
import com.shop.service.AddressService;
import com.shop.vo.AddressVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 收货地址控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/addresses")
@RequiredArgsConstructor
@Tag(name = "收货地址管理", description = "收货地址相关接口")
public class AddressController {

    private final AddressService addressService;

    /**
     * 添加收货地址
     */
    @PostMapping
    @Operation(summary = "添加收货地址")
    public Result<Long> addAddress(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody AddressDTO addressDTO) {
        Long addressId = addressService.addAddress(userId, addressDTO);
        return Result.success(addressId);
    }

    /**
     * 更新收货地址
     */
    @PutMapping("/{addressId}")
    @Operation(summary = "更新收货地址")
    public Result<Void> updateAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId,
            @Valid @RequestBody AddressDTO addressDTO) {
        addressService.updateAddress(userId, addressId, addressDTO);
        return Result.success();
    }

    /**
     * 删除收货地址
     */
    @DeleteMapping("/{addressId}")
    @Operation(summary = "删除收货地址")
    public Result<Void> deleteAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId) {
        addressService.deleteAddress(userId, addressId);
        return Result.success();
    }

    /**
     * 设置默认地址
     */
    @PutMapping("/{addressId}/default")
    @Operation(summary = "设置默认地址")
    public Result<Void> setDefaultAddress(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId) {
        addressService.setDefaultAddress(userId, addressId);
        return Result.success();
    }

    /**
     * 获取用户的所有收货地址
     */
    @GetMapping
    @Operation(summary = "获取用户的所有收货地址")
    public Result<List<AddressVO>> listAddresses(@RequestHeader("X-User-Id") Long userId) {
        List<AddressVO> addresses = addressService.listAddresses(userId);
        return Result.success(addresses);
    }

    /**
     * 根据ID查询收货地址
     */
    @GetMapping("/{addressId}")
    @Operation(summary = "根据ID查询收货地址")
    public Result<AddressVO> getAddressById(
            @RequestHeader("X-User-Id") Long userId,
            @PathVariable Long addressId) {
        AddressVO address = addressService.getAddressById(userId, addressId);
        return Result.success(address);
    }
}
