package com.waterway.dto;

import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

/**
 * 数据查询请求DTO（光学/声学通用）
 */
@Data
public class DataQueryDTO {
    /** 场景ID */
    private Long sceneId;
    /** 数据类型细分 (imageType / acousticType) */
    private String dataSubType;
    /** 关键词搜索（文件名/描述/标签） */
    private String keyword;
    /** 采集开始时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime startTime;
    /** 采集结束时间 */
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    private LocalDateTime endTime;
    /** 页码 */
    private Integer pageNum = 1;
    /** 每页条数 */
    private Integer pageSize = 10;
}
