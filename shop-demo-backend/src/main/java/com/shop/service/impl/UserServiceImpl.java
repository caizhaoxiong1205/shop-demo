package com.shop.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.common.constant.RedisConstant;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.common.utils.JwtUtil;
import com.shop.dto.UserLoginDTO;
import com.shop.dto.UserRegisterDTO;
import com.shop.dto.UserUpdateDTO;
import com.shop.entity.User;
import com.shop.mapper.UserMapper;
import com.shop.service.UserService;
import com.shop.vo.LoginVO;
import com.shop.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.util.Objects;

/**
 * 用户服务实现类
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(UserRegisterDTO userRegisterDTO) {
        log.info("用户注册, 用户名: {}", userRegisterDTO.getUsername());

        // 校验两次密码是否一致
        if (!Objects.equals(userRegisterDTO.getPassword(), userRegisterDTO.getConfirmPassword())) {
            throw new BusinessException(ErrorCode.PARAM_ERROR.getCode(), "两次密码不一致");
        }

        // 检查用户名是否已存在
        LambdaQueryWrapper<User> usernameQuery = new LambdaQueryWrapper<>();
        usernameQuery.eq(User::getUsername, userRegisterDTO.getUsername());
        User existUser = userMapper.selectOne(usernameQuery);
        if (existUser != null) {
            throw new BusinessException(ErrorCode.USER_ALREADY_EXISTS);
        }

        // 检查邮箱是否已存在
        if (userRegisterDTO.getEmail() != null) {
            LambdaQueryWrapper<User> emailQuery = new LambdaQueryWrapper<>();
            emailQuery.eq(User::getEmail, userRegisterDTO.getEmail());
            User existEmail = userMapper.selectOne(emailQuery);
            if (existEmail != null) {
                throw new BusinessException(ErrorCode.USER_EMAIL_EXISTS);
            }
        }

        // 检查手机号是否已存在
        if (userRegisterDTO.getPhone() != null) {
            LambdaQueryWrapper<User> phoneQuery = new LambdaQueryWrapper<>();
            phoneQuery.eq(User::getPhone, userRegisterDTO.getPhone());
            User existPhone = userMapper.selectOne(phoneQuery);
            if (existPhone != null) {
                throw new BusinessException(ErrorCode.USER_PHONE_EXISTS);
            }
        }

        // 创建用户
        User user = new User();
        user.setUsername(userRegisterDTO.getUsername());
        // 使用BCrypt加密密码
        user.setPassword(BCrypt.hashpw(userRegisterDTO.getPassword()));
        user.setEmail(userRegisterDTO.getEmail());
        user.setPhone(userRegisterDTO.getPhone());
        user.setStatus(1);

        int result = userMapper.insert(user);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        log.info("用户注册成功, 用户ID: {}", user.getId());
    }

    @Override
    public LoginVO login(UserLoginDTO userLoginDTO) {
        log.info("用户登录, 用户名: {}", userLoginDTO.getUsername());

        // 查询用户
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, userLoginDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
        }

        // 校验密码
        if (!BCrypt.checkpw(userLoginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.USER_PASSWORD_ERROR);
        }

        // 校验用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.USER_DISABLED);
        }

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());

        // 缓存Token
        String tokenKey = RedisConstant.TOKEN_PREFIX + user.getId();
        redisTemplate.opsForValue().set(tokenKey, token, Duration.ofSeconds(RedisConstant.TOKEN_EXPIRE_TIME));

        // 缓存用户信息
        String userKey = RedisConstant.USER_INFO_PREFIX + user.getId();
        redisTemplate.opsForValue().set(userKey, user, Duration.ofSeconds(RedisConstant.TOKEN_EXPIRE_TIME));

        // 返回登录信息
        return LoginVO.builder()
                .token(token)
                .userId(user.getId())
                .username(user.getUsername())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    public UserVO getUserById(Long userId) {
        String cacheKey = RedisConstant.USER_INFO_PREFIX + userId;
        User user = (User) redisTemplate.opsForValue().get(cacheKey);

        if (user == null) {
            user = userMapper.selectById(userId);
            if (user != null) {
                redisTemplate.opsForValue().set(cacheKey, user, Duration.ofSeconds(RedisConstant.TOKEN_EXPIRE_TIME));
            }
        }

        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        return BeanUtil.copyProperties(user, UserVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long userId, UserUpdateDTO userUpdateDTO) {
        log.info("更新用户信息, 用户ID: {}", userId);

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 更新字段
        if (userUpdateDTO.getEmail() != null) {
            user.setEmail(userUpdateDTO.getEmail());
        }
        if (userUpdateDTO.getPhone() != null) {
            user.setPhone(userUpdateDTO.getPhone());
        }
        if (userUpdateDTO.getAvatar() != null) {
            user.setAvatar(userUpdateDTO.getAvatar());
        }

        int result = userMapper.updateById(user);
        if (result <= 0) {
            throw new BusinessException(ErrorCode.SYSTEM_ERROR);
        }

        // 清除缓存
        String cacheKey = RedisConstant.USER_INFO_PREFIX + userId;
        redisTemplate.delete(cacheKey);

        log.info("用户信息更新成功, 用户ID: {}", userId);
    }
}
