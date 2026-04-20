package com.waterway.controller;

import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.dto.Result;
import com.waterway.entity.OpticalData;
import com.waterway.service.OpticalDataService;
import com.waterway.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 光学图像数据控制器
 * 
 * 负责处理光学图像数据的 CRUD 操作，包括：
 * 1. 分页查询光学数据列表（支持多条件筛选）
 * 2. 上传光学图像文件及相关元数据（拍摄设备、天气、分辨率等）
 * 3. 更新光学数据信息（支持文件和元数据分离更新）
 * 4. 删除光学数据（需管理员权限）
 * 5. 批量下载光学图像为 ZIP 压缩包
 * 6. 统计数据概览（总数、类型分布等）
 * 
 * 权限控制说明：
 * - 查询接口：所有登录用户可访问
 * - 上传接口：所有登录用户可访问（自动记录上传者 ID）
 * - 更新/删除接口：仅限 ADMIN 角色访问
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/optical")
public class OpticalDataController {

    @Autowired
    private OpticalDataService opticalDataService;
    @Autowired
    private JwtUtils jwtUtils;
    
    /**
     * 分页查询光学数据列表
     * 
     * @param queryDTO 查询参数对象，支持以下字段：
     *                 - sceneId: 场景 ID 筛选
     *                 - imageType: 图像类型筛选（VISIBLE/INFRARED/NIGHTVISION 等）
     *                 - keyword: 关键词搜索（描述、标签）
     *                 - pageNum: 页码（默认 1）
     *                 - pageSize: 每页大小（默认 10）
     * @return Result<PageResult<OpticalData>> 分页结果包含数据列表和总数
     */
    @GetMapping
    public Result<PageResult<OpticalData>> list(DataQueryDTO queryDTO) {
        return Result.success(opticalDataService.queryPage(queryDTO));
    }
    
    /**
     * 根据 ID 查询光学数据详情
     * 
     * @param id 光学数据 ID
     * @return Result<OpticalData> 光学数据详细信息（包含元数据和文件路径）
     */
    @GetMapping("/{id}")
    public Result<OpticalData> getById(@PathVariable Long id) {
        return Result.success(opticalDataService.getById(id));
    }

    /**
     * 上传光学图像数据
     * 
     * 功能说明：
     * 1. 接收图像文件（支持 JPG/PNG/GIF/BMP 等格式）
     * 2. 记录光学数据的元数据信息（图像类型、拍摄设备、天气等）
     * 3. 自动提取当前登录用户 ID 作为上传者
     * 4. 将文件保存到指定目录，元数据写入数据库
     * 
     * @param file 图像文件（MultipartFile 格式）
     * @param sceneId 关联的场景 ID（必填）
     * @param imageType 图像类型，默认 "VISIBLE"（可见光）
     *                  可选值：VISIBLE（可见光）、INFRARED（红外）、NIGHTVISION（夜视）等
     * @param description 数据描述信息（可选）
     * @param tags 标签集合，逗号分隔（可选）
     * @param captureDevice 拍摄设备名称（可选，如"海康威视摄像头"）
     * @param weather 拍摄时天气状况（可选，如"晴"、"雨"、"雾"）
     * @param resolution 图像分辨率（可选，如"1920x1080"）
     * @param captureTime 拍摄时间，ISO-8601 格式字符串（可选）
     * @param authHeader Authorization 请求头，格式：Bearer {token}
     *                   用于提取当前登录用户 ID
     * @return Result<OpticalData> 上传成功提示及保存后的光学数据信息
     */
    @PostMapping("/upload")
    public Result<OpticalData> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "sceneId") Long sceneId,
            @RequestParam(value = "imageType", defaultValue = "VISIBLE") String imageType,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "captureDevice", required = false) String captureDevice,
            @RequestParam(value = "weather", required = false) String weather,
            @RequestParam(value = "resolution", required = false) String resolution,
            @RequestParam(value = "captureTime", required = false) String captureTime,
            @RequestHeader("Authorization") String authHeader) {

        OpticalData meta = new OpticalData();
        meta.setSceneId(sceneId);
        meta.setImageType(imageType);
        meta.setDescription(description);
        meta.setTags(tags);
        meta.setCaptureDevice(captureDevice);
        meta.setWeather(weather);
        meta.setResolution(resolution);
        if (captureTime != null && !captureTime.isEmpty()) {
            meta.setCaptureTime(LocalDateTime.parse(captureTime));
        }

        String token = authHeader.substring(7);
        Long uploaderId = jwtUtils.getUserIdFromToken(token);

        OpticalData saved = opticalDataService.upload(file, meta, uploaderId);
        return Result.success("上传成功", saved);
    }


    /**
     * 更新光学数据信息（支持同时更新文件和元数据）
     * 
     * 特性说明：
     * 1. 支持部分更新（只传需要修改的字段）
     * 2. 支持替换图像文件（可选）
     * 3. 避免覆盖原有数据（只有非空参数才设置）
     * 4. 需要管理员权限
     * 
     * @param id 要更新的光学数据 ID
     * @param file 新的图像文件（可选，不传则保持原文件）
     * @param imageType 新的图像类型（可选）
     * @param captureDevice 新的拍摄设备（可选）
     * @param weather 新的天气状况（可选）
     * @param resolution 新的分辨率（可选）
     * @param captureTime 新的拍摄时间，ISO-8601 格式字符串（可选）
     * @param width 图像宽度（像素，可选）
     * @param height 图像高度（像素，可选）
     * @param tags 新的标签集合（可选）
     * @param description 新的描述信息（可选）
     * @param sceneId 新的场景 ID（可选）
     * @return Result<?> 更新成功提示
     */
    @PostMapping("/{id}/update")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> update(
            @PathVariable Long id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "imageType", required = false) String imageType,
            @RequestParam(value = "captureDevice", required = false) String captureDevice,
            @RequestParam(value = "weather", required = false) String weather,
            @RequestParam(value = "resolution", required = false) String resolution,
            @RequestParam(value = "captureTime", required = false) String captureTime,
            @RequestParam(value = "width", required = false) Integer width,
            @RequestParam(value = "height", required = false) Integer height,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "sceneId", required = false) Long sceneId) {
        
        // 调试日志
        System.out.println("[光学数据更新] ID: " + id);
        System.out.println("[光学数据更新] 接收到文件: " + (file != null ? file.getOriginalFilename() : "null"));
        System.out.println("[光学数据更新] imageType: " + imageType);
        System.out.println("[光学数据更新] weather: " + weather);
        System.out.println("[光学数据更新] captureDevice: " + captureDevice);
        System.out.println("[光学数据更新] width: " + width);
        System.out.println("[光学数据更新] height: " + height);
        
        OpticalData data = new OpticalData();
        data.setId(id);
        
        // 只有非空的参数才设置，避免覆盖原有数据
        if (imageType != null) data.setImageType(imageType);
        if (captureDevice != null) data.setCaptureDevice(captureDevice);
        if (weather != null) data.setWeather(weather);
        if (resolution != null) data.setResolution(resolution);
        if (width != null) data.setWidth(width);
        if (height != null) data.setHeight(height);
        if (tags != null) data.setTags(tags);
        if (description != null) data.setDescription(description);
        if (sceneId != null) data.setSceneId(sceneId);
        
        if (captureTime != null && !captureTime.isEmpty()) {
            data.setCaptureTime(LocalDateTime.parse(captureTime));
        }
        
        opticalDataService.update(data, file);
        return Result.success("更新成功");
    }

    /**
     * 删除光学数据（仅限管理员）
     * 
     * 安全特性：
     * - 使用@PreAuthorize 注解进行权限校验
     * - 同时删除数据库记录和物理文件
     * 
     * @param id 要删除的光学数据 ID
     * @return Result<?> 删除成功提示
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        opticalDataService.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量下载光学图像为 ZIP 压缩包
     * 
     * @param ids 要下载的光学数据 ID 列表（JSON 数组格式）
     * @param response HTTP 响应对象，用于输出 ZIP 文件流
     */
    @PostMapping("/download")
    public void download(@RequestBody List<Long> ids, HttpServletResponse response) {
        opticalDataService.downloadZip(ids, response);
    }

    /**
     * 获取光学数据统计信息
     * 
     * 统计维度包括：
     * - 总数量
     * - 按类型分组统计
     * - 按场景分组统计
     * - 文件大小统计等
     * 
     * @return Result<Map<String, Object>> 统计数据 Map
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(opticalDataService.getStatistics());
    }
}
