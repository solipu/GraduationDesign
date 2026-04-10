package com.waterway.controller;

import com.waterway.dto.LoginRequest;
import com.waterway.dto.Result;
import com.waterway.entity.User;
import com.waterway.service.AuthService;
import com.waterway.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * 
 * 处理用户认证相关的 HTTP 请求，包括：
 * 1. 用户登录 - 验证用户名密码，返回 JWT 令牌
 * 2. 用户注册 - 创建新用户账户
 * 3. 修改密码 - 更新当前登录用户的密码
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthService authService;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户登录接口
     * 
     * @param request 包含用户名和密码的登录请求对象（@Validated 校验）
     * @return Result<Map<String, Object>> 登录成功时返回用户信息和 JWT 令牌
     *         - token: JWT 访问令牌
     *         - user: 用户基本信息
     */
    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginRequest request) {
        Map<String, Object> data = authService.login(request);
        return Result.success("登录成功", data);
    }

    /**
     * 用户注册接口
     * 
     * @param user 用户信息对象（包含用户名、真实姓名、邮箱等）
     * @param password 密码参数
     * @return Result<?> 注册成功提示
     */
    @PostMapping("/register")
    public Result<?> register(@RequestBody User user,
                              @RequestParam String password) {
        authService.register(user, password);
        return Result.success("注册成功");
    }

    /**
     * 修改密码接口（需要登录认证）
     * 
     * @param authHeader Authorization 请求头，格式：Bearer {token}
     * @param oldPassword 原密码
     * @param newPassword 新密码
     * @return Result<?> 密码修改成功提示
     */
    @PostMapping("/change-password")
    public Result<?> changePassword(@RequestHeader("Authorization") String authHeader,
                                     @RequestParam String oldPassword,
                                     @RequestParam String newPassword) {
        String token = authHeader.substring(7);
        Long userId = jwtUtils.getUserIdFromToken(token);
        authService.changePassword(userId, oldPassword, newPassword);
        return Result.success("密码修改成功");
    }
}
