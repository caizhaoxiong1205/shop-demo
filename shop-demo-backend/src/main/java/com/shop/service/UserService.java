package com.shop.service;

import com.shop.dto.UserLoginDTO;
import com.shop.dto.UserRegisterDTO;
import com.shop.dto.UserUpdateDTO;
import com.shop.vo.LoginVO;
import com.shop.vo.UserVO;

/**
 * 用户服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface UserService {

    /**
     * 用户注册
     *
     * @param userRegisterDTO 用户注册DTO
     */
    void register(UserRegisterDTO userRegisterDTO);

    /**
     * 用户登录
     *
     * @param userLoginDTO 用户登录DTO
     * @return 登录响应VO
     */
    LoginVO login(UserLoginDTO userLoginDTO);

    /**
     * 根据用户ID查询用户信息
     *
     * @param userId 用户ID
     * @return 用户信息VO
     */
    UserVO getUserById(Long userId);

    /**
     * 更新用户信息
     *
     * @param userId         用户ID
     * @param userUpdateDTO 用户更新DTO
     */
    void updateUser(Long userId, UserUpdateDTO userUpdateDTO);
}
