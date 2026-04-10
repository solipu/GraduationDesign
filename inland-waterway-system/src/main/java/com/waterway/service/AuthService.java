package com.waterway.service;

import com.waterway.dto.LoginRequest;
import com.waterway.entity.User;
import java.util.Map;

/**
 * 认证服务接口
 */
public interface AuthService {
    /**
     * 登录，返回token和用户信息
     */
    Map<String, Object> login(LoginRequest request);

    /**
     * 注册
     */
    void register(User user, String rawPassword);

    /**
     * 修改密码
     */
    void changePassword(Long userId, String oldPassword, String newPassword);
}
