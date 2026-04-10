package com.waterway.controller;

import com.waterway.dto.Result;
import com.waterway.entity.Scene;
import com.waterway.mapper.SceneMapper;
import com.waterway.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 场景管理控制器
 * 
 * 处理航道场景数据的 CRUD 操作
 * 场景是内河航道典型场景的抽象，用于组织和管理相关的光学/声学数据
 * 
 * 权限控制：
 * - 查询接口：所有登录用户可访问
 * - 增删改接口：仅管理员可访问
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/scenes")
public class SceneController {

    @Autowired
    private SceneMapper sceneMapper;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 获取所有已启用的场景列表
     * 
     * @return Result<List<Scene>> 场景列表（仅返回 status=1 的场景）
     */
    @GetMapping
    public Result<List<Scene>> list() {
        return Result.success(sceneMapper.findAllEnabled());
    }

    /**
     * 获取所有场景列表（包含禁用状态）
     * 注：当前未启用权限控制，生产环境建议开启
     * 
     * @return Result<List<Scene>> 全部场景列表
     */
    @GetMapping("/all")
    //@PreAuthorize("hasRole('ADMIN')")
    public Result<List<Scene>> listAll() {
        return Result.success(sceneMapper.findAll());
    }

    /**
     * 根据 ID 查询场景详情
     * 
     * @param id 场景 ID
     * @return Result<Scene> 场景详细信息，不存在时返回错误提示
     */
    @GetMapping("/{id}")
    public Result<Scene> getById(@PathVariable Long id) {
        Scene scene = sceneMapper.findById(id);
        if (scene == null) return Result.error("场景不存在");
        return Result.success(scene);
    }

    /**
     * 创建新场景（需要管理员权限）
     * 
     * @param scene 场景信息（包含名称、编码、描述、位置、经纬度等）
     * @param authHeader Authorization 请求头，用于提取当前登录用户 ID
     * @return Result<?> 创建成功提示及场景信息
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody Scene scene,
                             @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        scene.setCreateBy(jwtUtils.getUserIdFromToken(token));
        sceneMapper.insert(scene);
        return Result.success("场景创建成功", scene);
    }

    /**
     * 更新场景信息（需要管理员权限）
     * 
     * @param id 场景 ID
     * @param scene 新的场景信息
     * @return Result<?> 更新成功提示
     *         若场景编码重复则返回错误提示
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(@PathVariable Long id, @RequestBody Scene scene) {
        scene.setId(id);
        // 检查 code 唯一性
        if (sceneMapper.countByCodeExcludeId(scene.getCode(), id) > 0) {
            return Result.error("场景编码已存在");
        }
        sceneMapper.update(scene);
        return Result.success("更新成功");
    }

    /**
     * 删除场景（需要管理员权限）
     * 
     * @param id 场景 ID
     * @return Result<?> 删除成功提示
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        sceneMapper.deleteById(id);
        return Result.success("删除成功");
    }
}
