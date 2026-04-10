package com.waterway.entity;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 场景实体类
 */
@Data
public class Scene {
    private Long id;
    private String name;
    private String code;
    private String description;
    private String location;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer status;
    private Long createBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
