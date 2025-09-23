/*
 Navicat Premium Data Transfer

 Source Server         : 127.0.0.1 MySQL
 Source Server Type    : MySQL
 Source Server Version : 80200 (8.2.0)
 Source Host           : 127.0.0.1:3306
 Source Server Schema  : ruoyi-vue-pro

 Target Server Type    : MySQL
 Target Server Version : 80200 (8.2.0)
 File Encoding         : 65001

 Date: 15/01/2025 10:00:00
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for stock_analysis_task
-- ----------------------------
DROP TABLE IF EXISTS `stock_analysis_task`;
CREATE TABLE `stock_analysis_task` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '任务ID',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'TradingAgents任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `stock_symbol` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '股票代码',
  `stock_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '股票名称',
  `market_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '市场类型(US/CN/HK)',
  `analysis_date` date DEFAULT NULL COMMENT '分析日期',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'submitted' COMMENT '任务状态(submitted/queued/running/completed/failed/cancelled)',
  `priority` int DEFAULT 5 COMMENT '优先级(1-10)',
  `research_depth` int DEFAULT 3 COMMENT '研究深度(1-5)',
  `analysts` json DEFAULT NULL COMMENT '分析师列表',
  `llm_config` json DEFAULT NULL COMMENT 'LLM配置',
  `kronos_config` json DEFAULT NULL COMMENT 'Kronos预测配置',
  `callback_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '回调URL',
  `estimated_duration` int DEFAULT NULL COMMENT '预计耗时(秒)',
  `actual_duration` int DEFAULT NULL COMMENT '实际耗时(秒)',
  `progress_percentage` int DEFAULT 0 COMMENT '进度百分比(0-100)',
  `current_step` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '当前步骤',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误信息',
  `error_code` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误代码',
  `worker_id` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '工作节点ID',
  `batch_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '批次ID',
  `request_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '请求ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `started_at` datetime DEFAULT NULL COMMENT '开始时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_task_id` (`task_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_stock_symbol` (`stock_symbol`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_create_time` (`create_time`) USING BTREE,
  KEY `idx_batch_id` (`batch_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='股票分析任务表';

-- ----------------------------
-- Table structure for stock_analysis_result
-- ----------------------------
DROP TABLE IF EXISTS `stock_analysis_result`;
CREATE TABLE `stock_analysis_result` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '结果ID',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `stock_symbol` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '股票代码',
  `analysis_date` date NOT NULL COMMENT '分析日期',
  `analysis_time` datetime NOT NULL COMMENT '分析时间',
  `decision` json DEFAULT NULL COMMENT '投资决策',
  `confidence_score` decimal(5,2) DEFAULT NULL COMMENT '信心度评分(0-100)',
  `sentiment_analysis` json DEFAULT NULL COMMENT '情绪分析',
  `risk_assessment` json DEFAULT NULL COMMENT '风险评估',
  `technical_indicators` json DEFAULT NULL COMMENT '技术指标',
  `analyst_reports` json DEFAULT NULL COMMENT '分析师报告',
  `market_report` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '市场技术分析报告',
  `fundamentals_report` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '基本面分析报告',
  `sentiment_report` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '市场情绪分析报告',
  `news_report` json DEFAULT NULL COMMENT '新闻事件分析',
  `investment_plan` json DEFAULT NULL COMMENT '投资计划',
  `debate_states` json DEFAULT NULL COMMENT '团队辩论状态',
  `kronos_prediction` json DEFAULT NULL COMMENT 'K线预测',
  `summary` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '分析摘要',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_task_id` (`task_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_stock_symbol` (`stock_symbol`) USING BTREE,
  KEY `idx_analysis_date` (`analysis_date`) USING BTREE,
  KEY `idx_created_at` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='股票分析结果表';

-- ----------------------------
-- Table structure for stock_analysis_progress
-- ----------------------------
DROP TABLE IF EXISTS `stock_analysis_progress`;
CREATE TABLE `stock_analysis_progress` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '进度ID',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `current_step` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '当前步骤',
  `step_index` int NOT NULL COMMENT '步骤索引',
  `total_steps` int NOT NULL COMMENT '总步骤数',
  `progress_percentage` int NOT NULL DEFAULT 0 COMMENT '进度百分比(0-100)',
  `step_description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '步骤描述',
  `step_status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT 'pending' COMMENT '步骤状态(pending/running/completed/failed)',
  `step_start_time` datetime DEFAULT NULL COMMENT '步骤开始时间',
  `step_end_time` datetime DEFAULT NULL COMMENT '步骤结束时间',
  `step_duration` int DEFAULT NULL COMMENT '步骤耗时(秒)',
  `step_details` json DEFAULT NULL COMMENT '步骤详情',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_task_id` (`task_id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_step_index` (`step_index`) USING BTREE,
  KEY `idx_created_at` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='股票分析进度表';

-- ----------------------------
-- Table structure for stock_user_quota
-- ----------------------------
DROP TABLE IF EXISTS `stock_user_quota`;
CREATE TABLE `stock_user_quota` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配额ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `quota_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配额类型(daily/monthly/yearly)',
  `total_quota` int NOT NULL DEFAULT 0 COMMENT '总配额',
  `used_quota` int NOT NULL DEFAULT 0 COMMENT '已使用配额',
  `remaining_quota` int NOT NULL DEFAULT 0 COMMENT '剩余配额',
  `reset_date` date NOT NULL COMMENT '重置日期',
  `expire_date` date DEFAULT NULL COMMENT '过期日期',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT '状态(active/expired/suspended)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_user_quota_type` (`user_id`, `quota_type`, `reset_date`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_quota_type` (`quota_type`) USING BTREE,
  KEY `idx_reset_date` (`reset_date`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户配额表';

-- ----------------------------
-- Table structure for stock_export_record
-- ----------------------------
DROP TABLE IF EXISTS `stock_export_record`;
CREATE TABLE `stock_export_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '导出记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `task_id` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '任务ID',
  `export_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '导出类型(markdown/pdf/excel)',
  `export_format` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '导出格式',
  `file_name` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件名',
  `file_path` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '文件路径',
  `file_size` bigint DEFAULT NULL COMMENT '文件大小(字节)',
  `download_count` int NOT NULL DEFAULT 0 COMMENT '下载次数',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'pending' COMMENT '状态(pending/processing/completed/failed)',
  `error_message` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '错误信息',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_task_id` (`task_id`) USING BTREE,
  KEY `idx_export_type` (`export_type`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE,
  KEY `idx_created_at` (`create_time`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='导出记录表';

-- ----------------------------
-- Table structure for stock_api_config
-- ----------------------------
DROP TABLE IF EXISTS `stock_api_config`;
CREATE TABLE `stock_api_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置键',
  `config_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '配置值',
  `config_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'string' COMMENT '配置类型(string/json/number/boolean)',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '配置描述',
  `is_system` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否系统配置',
  `is_encrypted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否加密存储',
  `status` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'active' COMMENT '状态(active/inactive)',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_config_key` (`config_key`) USING BTREE,
  KEY `idx_config_type` (`config_type`) USING BTREE,
  KEY `idx_status` (`status`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='股票API配置表';

-- ----------------------------
-- Table structure for stock_market_info
-- ----------------------------
DROP TABLE IF EXISTS `stock_market_info`;
CREATE TABLE `stock_market_info` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '市场信息ID',
  `stock_symbol` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '股票代码',
  `stock_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '股票名称',
  `market_type` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '市场类型(US/CN/HK)',
  `exchange` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '交易所',
  `industry` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '行业',
  `sector` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '板块',
  `market_cap` decimal(20,2) DEFAULT NULL COMMENT '市值',
  `currency` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '货币',
  `is_active` bit(1) NOT NULL DEFAULT b'1' COMMENT '是否活跃',
  `last_updated` datetime DEFAULT NULL COMMENT '最后更新时间',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_stock_symbol` (`stock_symbol`) USING BTREE,
  KEY `idx_market_type` (`market_type`) USING BTREE,
  KEY `idx_exchange` (`exchange`) USING BTREE,
  KEY `idx_industry` (`industry`) USING BTREE,
  KEY `idx_is_active` (`is_active`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='股票市场信息表';

-- ----------------------------
-- Table structure for stock_user_preference
-- ----------------------------
DROP TABLE IF EXISTS `stock_user_preference`;
CREATE TABLE `stock_user_preference` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '偏好ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `preference_key` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '偏好键',
  `preference_value` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '偏好值',
  `preference_type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'string' COMMENT '偏好类型(string/json/number/boolean)',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '偏好描述',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `uk_user_preference` (`user_id`, `preference_key`) USING BTREE,
  KEY `idx_user_id` (`user_id`) USING BTREE,
  KEY `idx_preference_type` (`preference_type`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好设置表';

-- ----------------------------
-- Records of stock_api_config
-- ----------------------------
BEGIN;
INSERT INTO `stock_api_config` VALUES (1, 'tradingagents.api.base_url', 'http://localhost:8000', 'string', 'TradingAgents API基础URL', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (2, 'tradingagents.api.timeout', '30000', 'number', 'API请求超时时间(毫秒)', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (3, 'tradingagents.api.retry_count', '3', 'number', 'API请求重试次数', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (4, 'tradingagents.api.rate_limit', '10', 'number', 'API请求频率限制(每分钟)', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (5, 'stock.quota.default_daily', '10', 'number', '默认每日配额', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (6, 'stock.quota.default_monthly', '300', 'number', '默认每月配额', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (7, 'stock.export.max_file_size', '10485760', 'number', '导出文件最大大小(字节)', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_api_config` VALUES (8, 'stock.export.file_expire_days', '7', 'number', '导出文件过期天数', b'1', b'0', 'active', NOW(), NOW(), 'system', 'system', b'0', 0);
COMMIT;

-- ----------------------------
-- Records of stock_market_info
-- ----------------------------
BEGIN;
INSERT INTO `stock_market_info` VALUES (1, 'AAPL', 'Apple Inc.', 'US', 'NASDAQ', 'Technology', 'Consumer Electronics', 3000000000000.00, 'USD', b'1', NOW(), NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_market_info` VALUES (2, '000001', '平安银行', 'CN', 'SZSE', 'Financial Services', 'Banking', 200000000000.00, 'CNY', b'1', NOW(), NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_market_info` VALUES (3, '0700', '腾讯控股', 'HK', 'HKEX', 'Technology', 'Internet Services', 3000000000000.00, 'HKD', b'1', NOW(), NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_market_info` VALUES (4, 'TSLA', 'Tesla Inc.', 'US', 'NASDAQ', 'Automotive', 'Electric Vehicles', 800000000000.00, 'USD', b'1', NOW(), NOW(), NOW(), 'system', 'system', b'0', 0);
INSERT INTO `stock_market_info` VALUES (5, '600036', '招商银行', 'CN', 'SSE', 'Financial Services', 'Banking', 150000000000.00, 'CNY', b'1', NOW(), NOW(), NOW(), 'system', 'system', b'0', 0);
COMMIT;

SET FOREIGN_KEY_CHECKS = 1;
