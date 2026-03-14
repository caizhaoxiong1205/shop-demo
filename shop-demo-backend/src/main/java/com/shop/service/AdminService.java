package com.shop.service;

import com.shop.dto.UserLoginDTO;
import com.shop.vo.LoginVO;

/**
 * 管理员服务接口
 *
 * @author claude
 * @since 2026-03-13
 */
public interface AdminService {

    /**
     * 管理员登录
     *
     * @param adminLoginDTO 管理员登录DTO
     * @return 登录响应VO
     */
    LoginVO adminLogin(UserLoginDTO adminLoginDTO);
}
