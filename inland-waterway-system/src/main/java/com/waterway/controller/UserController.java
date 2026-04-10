package com.waterway.controller;

import com.waterway.dto.Result;
import com.waterway.entity.User;
import com.waterway.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理控制器（仅管理员可访问）
 * 
 * 负责系统用户的管理功能，所有接口都需要 ADMIN 角色权限：
 * 1. 查询所有用户列表
 * 2. 根据 ID 查询用户详情
 * 3. 更新用户信息（包括角色、基本信息等）
 * 4. 启用/禁用用户账号
 * 5. 删除用户账号
 * 
 * 权限控制说明：
 * - 类级别使用@PreAuthorize("hasRole('ADMIN')") 注解
 * - 所有接口仅限管理员访问
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserMapper userMapper;

    /**
     * 查询所有用户列表
     * 
     * @return Result<List<User>> 用户列表（包含所有用户的详细信息）
     */
    @GetMapping
    public Result<List<User>> list() {
        return Result.success(userMapper.findAll());
    }

    /**
     * 根据 ID 查询用户详情
     * 
     * @param id 用户 ID
     * @return Result<User> 用户详细信息
     *         若用户不存在则返回错误提示
     */
    @GetMapping("/{id}")
    public Result<User> getById(@PathVariable Long id) {
        User user = userMapper.findById(id);
        if (user == null) return Result.error("用户不存在");
        return Result.success(user);
    }

    /**
     * 更新用户信息
     * 
     * @param id 要更新的用户 ID
     * @param user 新的用户信息对象（包含用户名、真实姓名、邮箱、角色等）
     * @return Result<?> 更新成功提示
     */
    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userMapper.update(user);
        return Result.success("更新成功");
    }

    /**
     * 切换用户账号状态（启用/禁用）
     * 
     * @param id 用户 ID
     * @param status 新的状态值：1-启用，0-禁用
     * @return Result<?> 操作结果提示
     *         若用户不存在则返回错误提示
     */
    @PutMapping("/{id}/status")
    public Result<?> toggleStatus(@PathVariable Long id,
                                   @RequestParam Integer status) {
        User user = userMapper.findById(id);
        if (user == null) return Result.error("用户不存在");
        user.setStatus(status);
        userMapper.update(user);
        return Result.success(status == 1 ? "用户已启用" : "用户已禁用");
    }

    /**
     * 删除用户账号
     * 
     * @param id 要删除的用户 ID
     * @return Result<?> 删除成功提示
     */
    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        userMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
