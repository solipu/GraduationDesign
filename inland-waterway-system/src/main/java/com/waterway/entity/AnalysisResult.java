package com.waterway.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 数据分析结果实体类
 */
@Data
public class AnalysisResult {
    private Long id;
    private Long dataId;
    /** 数据类型: OPTICAL / ACOUSTIC */
    private String dataType;
    private Long sceneId;
    /** 分析类型: TARGET_DETECT(目标检测)/CLASSIFY(分类)/SEGMENT(分割) */
    private String resultType;
    private String resultData;
    private BigDecimal confidence;
    private String modelName;
    private String modelVersion;
    private String resultImagePath;
    /** 状态: PENDING/RUNNING/COMPLETED/FAILED */
    private String status;
    private String errorMsg;
    private LocalDateTime analyzeTime;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String sceneName;
    private String fileName;
}
