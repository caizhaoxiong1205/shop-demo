package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.common.utils.JwtUtil;
import com.shop.dto.UserLoginDTO;
import com.shop.entity.Admin;
import com.shop.mapper.AdminMapper;
import com.shop.service.AdminService;
import com.shop.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 管理员服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final AdminMapper adminMapper;
    private final JwtUtil jwtUtil;

    @Override
    public LoginVO adminLogin(UserLoginDTO adminLoginDTO) {
        log.info("管理员登录, 用户名: {}", adminLoginDTO.getUsername());

        // 查询管理员
        LambdaQueryWrapper<Admin> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Admin::getUsername, adminLoginDTO.getUsername());
        Admin admin = adminMapper.selectOne(queryWrapper);

        if (admin == null) {
            throw new BusinessException(ErrorCode.ADMIN_PASSWORD_ERROR);
        }

        // 校验密码
        if (!BCrypt.checkpw(adminLoginDTO.getPassword(), admin.getPassword())) {
            throw new BusinessException(ErrorCode.ADMIN_PASSWORD_ERROR);
        }

        // 校验管理员状态
        if (admin.getStatus() == 0) {
            throw new BusinessException(ErrorCode.ADMIN_DISABLED);
        }

        // 生成Token
        String token = jwtUtil.generateToken(admin.getId(), admin.getUsername());

        // 返回登录信息
        return LoginVO.builder()
                .token(token)
                .userId(admin.getId())
                .username(admin.getUsername())
                .avatar(null)
                .build();
    }
}
