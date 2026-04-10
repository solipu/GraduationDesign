-- 内河航道典型场景声光学多模态数据库管理系统 - 数据库初始化脚本
-- 创建数据库
CREATE DATABASE IF NOT EXISTS waterway_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE waterway_db;

-- =============================================
-- 用户表
-- =============================================
CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名',
    `password`    VARCHAR(255) NOT NULL COMMENT '加密密码',
    `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    `email`       VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'USER' COMMENT '角色: ADMIN/USER',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像路径',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =============================================
-- 场景表（内河航道典型场景分类）
-- =============================================
CREATE TABLE IF NOT EXISTS `scene` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '场景ID',
    `name`        VARCHAR(100) NOT NULL COMMENT '场景名称',
    `code`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '场景编码',
    `description` TEXT         DEFAULT NULL COMMENT '场景描述',
    `location`    VARCHAR(200) DEFAULT NULL COMMENT '地理位置描述',
    `longitude`   DECIMAL(10,6) DEFAULT NULL COMMENT '经度',
    `latitude`    DECIMAL(10,6) DEFAULT NULL COMMENT '纬度',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态: 1启用 0禁用',
    `create_by`   BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='场景表';

-- =============================================
-- 光学图像数据表
-- =============================================
CREATE TABLE IF NOT EXISTS `optical_data` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '数据ID',
    `scene_id`      BIGINT       NOT NULL COMMENT '所属场景ID',
    `file_name`     VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_path`     VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    `file_size`     BIGINT       DEFAULT NULL COMMENT '文件大小(字节)',
    `file_type`     VARCHAR(20)  DEFAULT NULL COMMENT '文件类型: JPG/PNG/TIFF等',
    `image_type`    VARCHAR(50)  DEFAULT NULL COMMENT '图像类型: VISIBLE/INFRARED/NIGHT等',
    `width`         INT          DEFAULT NULL COMMENT '图像宽度(px)',
    `height`        INT          DEFAULT NULL COMMENT '图像高度(px)',
    `channel`       INT          DEFAULT NULL COMMENT '图像通道数',
    `resolution`    VARCHAR(50)  DEFAULT NULL COMMENT '分辨率描述',
    `capture_time`  DATETIME     DEFAULT NULL COMMENT '采集时间',
    `capture_device` VARCHAR(100) DEFAULT NULL COMMENT '采集设备',
    `weather`       VARCHAR(50)  DEFAULT NULL COMMENT '天气条件',
    `visibility`    VARCHAR(50)  DEFAULT NULL COMMENT '能见度',
    `description`   TEXT         DEFAULT NULL COMMENT '数据描述',
    `tags`          VARCHAR(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `thumbnail_path` VARCHAR(500) DEFAULT NULL COMMENT '缩略图路径',
    `upload_by`     BIGINT       DEFAULT NULL COMMENT '上传人ID',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_scene_id` (`scene_id`),
    INDEX `idx_capture_time` (`capture_time`),
    INDEX `idx_image_type` (`image_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='光学图像数据表';

-- =============================================
-- 声学数据表（水下声纳等）
-- =============================================
CREATE TABLE IF NOT EXISTS `acoustic_data` (
    `id`             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '数据ID',
    `scene_id`       BIGINT       NOT NULL COMMENT '所属场景ID',
    `file_name`      VARCHAR(255) NOT NULL COMMENT '原始文件名',
    `file_path`      VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    `file_size`      BIGINT       DEFAULT NULL COMMENT '文件大小(字节)',
    `file_type`      VARCHAR(20)  DEFAULT NULL COMMENT '文件类型: WAV/MP3/BMP等',
    `acoustic_type`  VARCHAR(50)  DEFAULT NULL COMMENT '声学类型: SONAR/HYDROPHONE/PASSIVE等',
    `frequency_range` VARCHAR(100) DEFAULT NULL COMMENT '频率范围(Hz)',
    `sample_rate`    INT          DEFAULT NULL COMMENT '采样率(Hz)',
    `duration`       DECIMAL(10,2) DEFAULT NULL COMMENT '时长(秒)',
    `depth`          DECIMAL(8,2) DEFAULT NULL COMMENT '水深(m)',
    `water_temp`     DECIMAL(5,2) DEFAULT NULL COMMENT '水温(℃)',
    `capture_time`   DATETIME     DEFAULT NULL COMMENT '采集时间',
    `capture_device` VARCHAR(100) DEFAULT NULL COMMENT '采集设备',
    `description`    TEXT         DEFAULT NULL COMMENT '数据描述',
    `tags`           VARCHAR(500) DEFAULT NULL COMMENT '标签(逗号分隔)',
    `spectrogram_path` VARCHAR(500) DEFAULT NULL COMMENT '声谱图路径',
    `upload_by`      BIGINT       DEFAULT NULL COMMENT '上传人ID',
    `create_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_scene_id` (`scene_id`),
    INDEX `idx_capture_time` (`capture_time`),
    INDEX `idx_acoustic_type` (`acoustic_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='声学数据表';

-- =============================================
-- 数据分析结果表
-- =============================================
CREATE TABLE IF NOT EXISTS `analysis_result` (
    `id`            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '结果ID',
    `data_id`       BIGINT       NOT NULL COMMENT '关联数据ID',
    `data_type`     VARCHAR(20)  NOT NULL COMMENT '数据类型: OPTICAL/ACOUSTIC',
    `scene_id`      BIGINT       DEFAULT NULL COMMENT '场景ID',
    `result_type`   VARCHAR(50)  NOT NULL COMMENT '分析类型: TARGET_DETECT/CLASSIFY/SEGMENT等',
    `result_data`   JSON         DEFAULT NULL COMMENT '分析结果JSON',
    `confidence`    DECIMAL(5,4) DEFAULT NULL COMMENT '置信度',
    `model_name`    VARCHAR(100) DEFAULT NULL COMMENT '使用模型名称',
    `model_version` VARCHAR(50)  DEFAULT NULL COMMENT '模型版本',
    `result_image_path` VARCHAR(500) DEFAULT NULL COMMENT '结果可视化图片路径',
    `status`        VARCHAR(20)  NOT NULL DEFAULT 'COMPLETED' COMMENT '状态: PENDING/RUNNING/COMPLETED/FAILED',
    `error_msg`     TEXT         DEFAULT NULL COMMENT '错误信息',
    `analyze_time`  DATETIME     DEFAULT NULL COMMENT '分析时间',
    `create_by`     BIGINT       DEFAULT NULL COMMENT '创建人ID',
    `create_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    INDEX `idx_data_id` (`data_id`),
    INDEX `idx_scene_id` (`scene_id`),
    INDEX `idx_data_type` (`data_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据分析结果表';

-- =============================================
-- 操作日志表
-- =============================================
CREATE TABLE IF NOT EXISTS `operation_log` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
    `user_id`     BIGINT       DEFAULT NULL COMMENT '操作用户ID',
    `username`    VARCHAR(50)  DEFAULT NULL COMMENT '用户名',
    `operation`   VARCHAR(100) NOT NULL COMMENT '操作描述',
    `method`      VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
    `params`      TEXT         DEFAULT NULL COMMENT '请求参数',
    `ip`          VARCHAR(50)  DEFAULT NULL COMMENT '操作IP',
    `status`      TINYINT      DEFAULT 1 COMMENT '状态: 1成功 0失败',
    `error_msg`   TEXT         DEFAULT NULL COMMENT '错误信息',
    `time_cost`   BIGINT       DEFAULT NULL COMMENT '耗时(ms)',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_user_id` (`user_id`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- =============================================
-- 初始化管理员账号 (密码: admin123, BCrypt加密)
-- =============================================
INSERT INTO `user` (`username`, `password`, `real_name`, `email`, `role`, `status`)
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBpwTTyPPHMO5O', '系统管理员', 'admin@waterway.com', 'ADMIN', 1);

-- =============================================
-- 初始化示例场景数据
-- =============================================
INSERT INTO `scene` (`name`, `code`, `description`, `location`, `longitude`, `latitude`, `status`, `create_by`) VALUES
('长江武汉段主航道', 'CJ-WH-001', '长江武汉段主航道，水流湍急，船舶密度高', '湖北省武汉市', 114.298569, 30.584354, 1, 1),
('京杭运河苏州段', 'JH-SZ-001', '京杭运河苏州段，典型内河航道场景', '江苏省苏州市', 120.585316, 31.299379, 1, 1),
('珠江广州段水道', 'ZJ-GZ-001', '珠江广州河段，航运繁忙，多种船型', '广东省广州市', 113.264434, 23.129162, 1, 1);
