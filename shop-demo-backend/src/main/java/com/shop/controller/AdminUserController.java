package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.common.enums.ErrorCode;
import com.shop.common.exception.BusinessException;
import com.shop.common.model.Result;
import com.shop.entity.User;
import com.shop.mapper.UserMapper;
import com.shop.service.UserService;
import com.shop.vo.UserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 后台用户管理控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
@Tag(name = "后台用户管理", description = "后台用户管理接口")
public class AdminUserController {

    private final UserMapper userMapper;
    private final UserService userService;

    /**
     * 分页查询用户列表
     */
    @GetMapping
    @Operation(summary = "分页查询用户列表")
    public Result<IPage<UserVO>> listUsers(
            @RequestParam(defaultValue = "1") Integer current,
            @RequestParam(defaultValue = "10") Integer size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<User> page = new Page<>(current, size);

        IPage<User> userPage = userMapper.selectPage(page, null);

        // 转换为VO
        Page<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream()
                .map(user -> {
                    UserVO vo = new UserVO();
                    vo.setId(user.getId());
                    vo.setUsername(user.getUsername());
                    vo.setEmail(user.getEmail());
                    vo.setPhone(user.getPhone());
                    vo.setAvatar(user.getAvatar());
                    vo.setCreateTime(user.getCreateTime());
                    return vo;
                })
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        return Result.success(voPage);
    }

    /**
     * 根据ID查询用户详情
     */
    @GetMapping("/{userId}")
    @Operation(summary = "根据ID查询用户详情")
    public Result<UserVO> getUserById(@PathVariable Long userId) {
        UserVO userVO = userService.getUserById(userId);
        return Result.success(userVO);
    }

    /**
     * 禁用用户
     */
    @PutMapping("/{userId}/disable")
    @Operation(summary = "禁用用户")
    public Result<Void> disableUser(@PathVariable Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        user.setStatus(0);
        userMapper.updateById(user);
        return Result.success();
    }

    /**
     * 启用用户
     */
    @PutMapping("/{userId}/enable")
    @Operation(summary = "启用用户")
    public Result<Void> enableUser(@PathVariable Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }
        user.setStatus(1);
        userMapper.updateById(user);
        return Result.success();
    }

    /**
     * 获取统计数据
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取用户统计数据")
    public Result<Map<String, Object>> getStatistics() {
        Map<String, Object> data = new HashMap<>();
        // TODO: 实现统计数据逻辑
        data.put("total", 0);
        data.put("normal", 0);
        data.put("disabled", 0);
        data.put("todayNew", 0);
        return Result.success(data);
    }
}
