package com.waterway.entity;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 光学图像数据实体类
 */
@Data
public class OpticalData {
    private Long id;
    private Long sceneId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    /** 图像类型: VISIBLE(可见光)/INFRARED(红外)/NIGHT(夜视) */
    private String imageType;
    private Integer width;
    private Integer height;
    private Integer channel;
    private String resolution;
    private LocalDateTime captureTime;
    private String captureDevice;
    private String weather;
    private String visibility;
    private String description;
    private String tags;
    private String thumbnailPath;
    private Long uploadBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段（非数据库列）
    private String sceneName;
    private String uploaderName;
}
