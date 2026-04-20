package com.waterway.controller;

import com.waterway.dto.DataQueryDTO;
import com.waterway.dto.PageResult;
import com.waterway.dto.Result;
import com.waterway.entity.AcousticData;
import com.waterway.service.AcousticDataService;
import com.waterway.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Map;

/**
 * 声学数据控制器
 * 
 * 负责处理声学数据的 CRUD 操作，包括：
 * 1. 分页查询声学数据列表（支持多条件筛选）
 * 2. 上传声学文件及相关元数据（频率范围、采样率等）
 * 3. 更新声学数据信息（支持文件和元数据分离更新）
 * 4. 删除声学数据（需管理员权限）
 * 5. 批量下载声学文件为 ZIP 压缩包
 * 6. 统计数据概览（总数、类型分布等）
 * 
 * 权限控制说明：
 * - 查询接口：所有登录用户可访问
 * - 上传/更新接口：所有登录用户可访问（自动记录上传者 ID）
 * - 删除接口：仅限 ADMIN 角色访问
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/acoustic")
public class AcousticDataController {

    @Autowired
    private AcousticDataService acousticDataService;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 分页查询声学数据列表
     * 
     * @param queryDTO 查询参数对象，支持以下字段：
     *                 - sceneId: 场景 ID 筛选
     *                 - acousticType: 声学类型筛选（SONAR/HYDROPHONE 等）
     *                 - keyword: 关键词搜索（描述、标签）
     *                 - pageNum: 页码（默认 1）
     *                 - pageSize: 每页大小（默认 10）
     * @return Result<PageResult<AcousticData>> 分页结果包含数据列表和总数
     */
    @GetMapping
    public Result<PageResult<AcousticData>> list(DataQueryDTO queryDTO) {
        return Result.success(acousticDataService.queryPage(queryDTO));
    }

    /**
     * 根据 ID 查询声学数据详情
     * 
     * @param id 声学数据 ID
     * @return Result<AcousticData> 声学数据详细信息（包含元数据和文件路径）
     */
    @GetMapping("/{id}")
    public Result<AcousticData> getById(@PathVariable Long id) {
        return Result.success(acousticDataService.getById(id));
    }

    /**
     * 上传声学数据文件
     * 
     * 功能说明：
     * 1. 接收音频文件（支持 WAV/MP3/FLAC/OGG等格式）
     * 2. 记录声学数据的元数据信息（类型、频率、采样率等）
     * 3. 自动提取当前登录用户 ID 作为上传者
     * 4. 将文件保存到指定目录，元数据写入数据库
     * 
     * @param file 音频文件（MultipartFile 格式）
     * @param sceneId 关联的场景 ID（必填）
     * @param acousticType 声学数据类型，默认 "SONAR"（声呐）
     *                     可选值：SONAR（声呐）、HYDROPHONE（水听器）等
     * @param frequencyRange 频率范围描述（如 "20Hz-20kHz"）
     * @param sampleRate 采样率（单位：Hz，如 44100）
     * @param depth 水深数据（单位：米，可选）
     * @param description 数据描述信息（可选）
     * @param tags 标签集合，逗号分隔（可选）
     * @param authHeader Authorization 请求头，格式：Bearer {token}
     *                   用于提取当前登录用户 ID
     * @return Result<AcousticData> 上传成功提示及保存后的声学数据信息
     */
    @PostMapping("/upload")
    public Result<AcousticData> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam("sceneId") Long sceneId,
            @RequestParam(value = "acousticType", defaultValue = "SONAR") String acousticType,
            @RequestParam(value = "frequencyRange", required = false) String frequencyRange,
            @RequestParam(value = "sampleRate", required = false) Integer sampleRate,
            @RequestParam(value = "depth", required = false) Double depth,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestHeader("Authorization") String authHeader) {

        AcousticData meta = new AcousticData();
        meta.setSceneId(sceneId);
        meta.setAcousticType(acousticType);
        meta.setFrequencyRange(frequencyRange);
        meta.setSampleRate(sampleRate);
        if (depth != null) meta.setDepth(new java.math.BigDecimal(depth));
        meta.setDescription(description);
        meta.setTags(tags);

        Long uploaderId = jwtUtils.getUserIdFromToken(authHeader.substring(7));
        AcousticData saved = acousticDataService.upload(file, meta, uploaderId);
        return Result.success("上传成功", saved);
    }

    /**
     * 更新声学数据信息
     * 
     * 特性说明：
     * 1. 支持部分更新（只传需要修改的字段）
     * 2. 支持替换音频文件（可选）
     * 3. 避免覆盖原有数据（只有非空参数才设置）
     * 
     * @param id 要更新的声学数据 ID
     * @param file 新的音频文件（可选，不传则保持原文件）
     * @param acousticType 新的声学类型（可选）
     * @param frequencyRange 新的频率范围（可选）
     * @param sampleRate 新的采样率（可选）
     * @param depth 新的水深数据（可选）
     * @param tags 新的标签集合（可选）
     * @param description 新的描述信息（可选）
     * @param sceneId 新的场景 ID（可选）
     * @return Result<?> 更新成功提示
     */
    @PostMapping("/{id}/update")
    public Result<?> update(
            @PathVariable Long id,
            @RequestParam(value = "file", required = false) MultipartFile file,
            @RequestParam(value = "acousticType", required = false) String acousticType,
            @RequestParam(value = "frequencyRange", required = false) String frequencyRange,
            @RequestParam(value = "sampleRate", required = false) Integer sampleRate,
            @RequestParam(value = "depth", required = false) Double depth,
            @RequestParam(value = "tags", required = false) String tags,
            @RequestParam(value = "description", required = false) String description,
            @RequestParam(value = "sceneId", required = false) Long sceneId) {
        
        AcousticData data = new AcousticData();
        data.setId(id);
        
        // 只有非空的参数才设置，避免覆盖原有数据
        if (acousticType != null) data.setAcousticType(acousticType);
        if (frequencyRange != null) data.setFrequencyRange(frequencyRange);
        if (sampleRate != null) data.setSampleRate(sampleRate);
        if (depth != null) data.setDepth(new java.math.BigDecimal(depth));
        if (tags != null) data.setTags(tags);
        if (description != null) data.setDescription(description);
        if (sceneId != null) data.setSceneId(sceneId);
        
        acousticDataService.update(data, file);
        return Result.success("更新成功");
    }

    /**
     * 删除声学数据（仅限管理员）
     * 
     * 安全特性：
     * - 使用@PreAuthorize 注解进行权限校验
     * - 同时删除数据库记录和物理文件
     * 
     * @param id 要删除的声学数据 ID
     * @return Result<?> 删除成功提示
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        acousticDataService.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 批量下载声学文件为 ZIP 压缩包
     * 
     * @param ids 要下载的声学数据 ID 列表（JSON 数组格式）
     * @param response HTTP 响应对象，用于输出 ZIP 文件流
     */
    @PostMapping("/download")
    public void download(@RequestBody List<Long> ids, HttpServletResponse response) {
        acousticDataService.downloadZip(ids, response);
    }

    /**
     * 获取声学数据统计信息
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
        return Result.success(acousticDataService.getStatistics());
    }
}
