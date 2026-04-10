package com.waterway.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 声学数据实体类
 */
@Data
public class AcousticData {
    private Long id;
    private Long sceneId;
    private String fileName;
    private String filePath;
    private Long fileSize;
    private String fileType;
    /** 声学类型: SONAR(主动声纳)/HYDROPHONE(水听器)/PASSIVE(被动声学) */
    private String acousticType;
    private String frequencyRange;
    private Integer sampleRate;
    private BigDecimal duration;
    private BigDecimal depth;
    private BigDecimal waterTemp;
    private LocalDateTime captureTime;
    private String captureDevice;
    private String description;
    private String tags;
    private String spectrogramPath;
    private Long uploadBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 关联字段
    private String sceneName;
    private String uploaderName;
}
