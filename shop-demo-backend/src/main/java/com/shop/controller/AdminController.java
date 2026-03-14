package com.shop.controller;

import com.shop.common.model.Result;
import com.shop.dto.UserLoginDTO;
import com.shop.service.AdminService;
import com.shop.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员控制器
 *
 * @author claude
 * @since 2026-03-13
 */
@Slf4j
@RestController
@RequestMapping("/admin")
@RequiredArgsConstructor
@Tag(name = "管理员管理", description = "管理员相关接口")
public class AdminController {

    private final AdminService adminService;

    /**
     * 管理员登录
     */
    @PostMapping("/login")
    @Operation(summary = "管理员登录")
    public Result<LoginVO> adminLogin(@Valid @RequestBody UserLoginDTO adminLoginDTO) {
        LoginVO loginVO = adminService.adminLogin(adminLoginDTO);
        return Result.success(loginVO);
    }
}
