package com.waterway.controller;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.waterway.dto.Result;
import com.waterway.entity.AnalysisResult;
import com.waterway.mapper.AnalysisResultMapper;
import com.waterway.utils.JwtUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 分析结果控制器
 * 
 * 负责处理 AI 分析结果数据的管理，包括：
 * 1. 按数据 ID 查询分析结果（支持光学/声学数据）
 * 2. 按场景 ID 查询分析结果
 * 3. 分页查询分析结果列表（支持多条件筛选）
 * 4. 创建新的分析结果记录（需管理员权限）
 * 5. 删除分析结果（需管理员权限）
 * 6. 分析结果统计（按类型分组）
 * 7. 仪表盘总览数据统计
 * 
 * 权限控制说明：
 * - 查询接口：所有登录用户可访问
 * - 增删接口：仅限 ADMIN 角色访问
 * 
 * @author Waterway
 * @version 1.0
 */
@RestController
@RequestMapping("/analysis")
public class AnalysisResultController {

    @Autowired
    private AnalysisResultMapper analysisResultMapper;
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 根据数据 ID 查询分析结果列表
     * 
     * @param dataId 数据 ID（光学数据 ID 或声学数据 ID）
     * @param dataType 数据类型，可选值："OPTICAL"（光学）、"ACOUSTIC"（声学）
     * @return Result<List<AnalysisResult>> 分析结果列表
     */
    @GetMapping("/by-data")
    public Result<List<AnalysisResult>> getByData(@RequestParam Long dataId,
                                                    @RequestParam String dataType) {
        return Result.success(analysisResultMapper.findByDataId(dataId, dataType));
    }

    /**
     * 根据场景 ID 查询分析结果列表
     * 
     * @param sceneId 场景 ID
     * @return Result<List<AnalysisResult>> 该场景下所有数据的分析结果列表
     */
    @GetMapping("/by-scene/{sceneId}")
    public Result<List<AnalysisResult>> getByScene(@PathVariable Long sceneId) {
        return Result.success(analysisResultMapper.findBySceneId(sceneId));
    }

    /**
     * 根据 ID 查询分析结果详情
     * 
     * @param id 分析结果 ID
     * @return Result<AnalysisResult> 分析结果详细信息
     *         若不存在则返回错误提示
     */
    @GetMapping("/{id}")
    public Result<AnalysisResult> getById(@PathVariable Long id) {
        AnalysisResult result = analysisResultMapper.findById(id);
        if (result == null) return Result.error("分析结果不存在");
        return Result.success(result);
    }

    /**
     * 分页查询分析结果列表（支持多条件筛选）
     * 
     * @param sceneId 场景 ID 筛选（可选）
     * @param dataType 数据类型筛选（可选），OPTICAL/ACOUSTIC
     * @param keyword 关键词搜索（可选），匹配结果描述、标签等
     * @param pageNum 页码，默认第 1 页
     * @param pageSize 每页大小，默认 10 条
     * @return Result<Map<String, Object>> 包含列表和总数的 Map 对象
     *         - list: 分析结果列表
     *         - total: 总记录数
     */
    @GetMapping
    public Result<Map<String, Object>> list(
            @RequestParam(required = false) Long sceneId,
            @RequestParam(required = false) String dataType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {

        System.out.println("查询参数 - sceneId: " + sceneId + ", dataType: " + dataType + ", keyword: " + keyword);
        PageHelper.startPage(pageNum, pageSize);
        List<AnalysisResult> list = analysisResultMapper.findByCondition(sceneId, dataType, keyword);
        PageInfo<AnalysisResult> pageInfo = new PageInfo<>(list);
        System.out.println("查询结果数量：" + list.size() + ", 总数：" + pageInfo.getTotal());

        Map<String, Object> result = new HashMap<>();
        result.put("list", list);
        result.put("total", pageInfo.getTotal());
        return Result.success(result);
    }

    /**
     * 创建分析结果记录（仅限管理员）
     * 
     * @param analysisResult 分析结果对象，必填字段：
     *                       - dataId: 关联的数据 ID
     *                       - dataType: 数据类型（OPTICAL/ACOUSTIC）
     *                       - resultType: 分析结果类型
     *                       选填字段：
     *                       - analyzeTime: 分析时间（不传则默认为当前时间）
     *                       - status: 分析状态（不传则默认为 COMPLETED）
     * @return Result<?> 创建成功提示
     *         若必填字段缺失则返回错误提示
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> create(@RequestBody AnalysisResult analysisResult) {
        if (analysisResult.getDataId() == null || analysisResult.getDataType() == null) {
            return Result.error("数据 ID 和数据类型不能为空");
        }
        if (analysisResult.getResultType() == null) {
            return Result.error("分析类型不能为空");
        }
        
        // 设置默认值
        if (analysisResult.getAnalyzeTime() == null) {
            analysisResult.setAnalyzeTime(LocalDateTime.now());
        }
        if (analysisResult.getStatus() == null) {
            analysisResult.setStatus("COMPLETED");
        }
        
        analysisResultMapper.insert(analysisResult);
        return Result.success("创建成功");
    }


    /**
     * 删除分析结果记录（仅限管理员）
     * 
     * @param id 要删除的分析结果 ID
     * @return Result<?> 删除成功提示
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Result<?> delete(@PathVariable Long id) {
        analysisResultMapper.deleteById(id);
        return Result.success("删除成功");
    }

    /**
     * 按结果类型分组统计
     * 
     * 统计各分析结果类型的数量分布
     * 
     * @return Result<List<Map<String, Object>>> 统计结果列表
     *         每项包含：resultType（类型）、count（数量）
     */
    @GetMapping("/statistics")
    public Result<List<Map<String, Object>>> statistics() {
        return Result.success(analysisResultMapper.countGroupByResultType());
    }

    /**
     * 总览仪表盘统计
     * 
     * 提供全局维度的统计数据，包括：
     * - 总分析数量
     * - 各类型分析结果占比
     * - 最近分析趋势等
     * 
     * @return Result<Map<String, Object>> 仪表盘统计数据
     */
    @GetMapping("/dashboard")
    public Result<Map<String, Object>> dashboard() {
        return Result.success(analysisResultMapper.getDashboardStats());
    }
}
