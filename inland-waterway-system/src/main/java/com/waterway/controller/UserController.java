package com.waterway.controller;

import com.waterway.dto.Result;
import com.waterway.entity.User;
import com.waterway.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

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

    @Value("${file.upload.avatar-path:./uploads/avatars}")
    private String avatarPath;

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

    /**
     * 上传用户头像
     * 
     * @param id 用户 ID
     * @param file 头像文件（支持 JPG/PNG/GIF 格式）
     * @return Result<?> 上传成功返回头像访问路径
     */
    @PostMapping("/{id}/avatar")
    public Result<?> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        System.out.println("========== 开始上传头像 ==========");
        System.out.println("用户ID: " + id);
        System.out.println("文件名: " + file.getOriginalFilename());
        System.out.println("文件大小: " + file.getSize());
        System.out.println("头像存储路径配置: " + avatarPath);
        
        if (file.isEmpty()) {
            System.out.println("错误: 文件为空");
            return Result.error("请选择要上传的头像文件");
        }

        User user = userMapper.findById(id);
        if (user == null) {
            System.out.println("错误: 用户不存在");
            return Result.error("用户不存在");
        }

        try {
            // 获取文件扩展名
            String originalFilename = file.getOriginalFilename();
            String extension = originalFilename != null && originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";

            // 生成唯一文件名
            String fileName = UUID.randomUUID().toString() + extension;
            
            // 使用项目运行目录下的相对路径
            Path uploadPath = Paths.get(avatarPath).toAbsolutePath().normalize();
            
            System.out.println("当前工作目录: " + System.getProperty("user.dir"));
            System.out.println("头像存储路径配置: " + avatarPath);
            System.out.println("绝对路径: " + uploadPath.toString());
            
            // 创建目录（如果不存在）
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("创建目录: " + uploadPath.toString());
            }

            // 保存文件
            Path filePath = uploadPath.resolve(fileName);
            System.out.println("文件保存路径: " + filePath.toString());
            Files.write(filePath, file.getBytes());
            
            // 验证文件是否真的保存成功
            if (Files.exists(filePath)) {
                System.out.println("文件保存成功，大小: " + Files.size(filePath) + " bytes");
            } else {
                System.out.println("错误: 文件保存失败");
                return Result.error("文件保存失败");
            }

            // 更新数据库中的头像路径
            String avatarUrl = "/uploads/avatars/" + fileName;
            System.out.println("数据库头像路径: " + avatarUrl);
            
            user.setAvatar(avatarUrl);
            userMapper.update(user);
            
            System.out.println("数据库更新成功");
            System.out.println("========== 头像上传完成 ==========");

            return Result.success("头像上传成功", avatarUrl);
        } catch (IOException e) {
            System.out.println("IO异常: " + e.getMessage());
            e.printStackTrace();
            return Result.error("头像上传失败：" + e.getMessage());
        }
    }
}
