CREATE DATABASE IF NOT EXISTS log_system 
    DEFAULT CHARACTER SET utf8mb4 
    COLLATE utf8mb4_unicode_ci;

USE log_system;

CREATE TABLE IF NOT EXISTS `log_record` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `trace_id` VARCHAR(64) NOT NULL COMMENT '链路追踪ID',
    `level` VARCHAR(20) NOT NULL COMMENT '日志级别: INFO/WARN/ERROR/DEBUG',
    `source` VARCHAR(100) NOT NULL COMMENT '日志来源服务',
    `content` TEXT COMMENT '日志内容',
    `class_name` VARCHAR(255) DEFAULT NULL COMMENT '类名',
    `method_name` VARCHAR(100) DEFAULT NULL COMMENT '方法名',
    `cost_time` BIGINT DEFAULT NULL COMMENT '耗时(毫秒)',
    `exception` TEXT COMMENT '异常信息',
    `ip_address` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    INDEX `idx_trace_id` (`trace_id`),
    INDEX `idx_level` (`level`),
    INDEX `idx_source` (`source`),
    INDEX `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='日志记录表';