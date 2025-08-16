-- ==============================================
-- 外卖模块 - 添加点赞评分相关字段
-- 作者：芋道源码
-- 创建时间：2024年
-- ==============================================

-- 1. 为takeout_order表添加点赞状态和评分字段
ALTER TABLE `takeout_order` 
ADD COLUMN `like_status` TINYINT NOT NULL DEFAULT 0 COMMENT '点赞状态（0未操作/1点赞/2踩）' AFTER `auto_cancel_time`,
ADD COLUMN `user_rating` DECIMAL(2,1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）' AFTER `like_status`;

-- 2. 为takeout_dish表添加点赞数量和评分字段
ALTER TABLE `takeout_dish` 
ADD COLUMN `like_count` INT NOT NULL DEFAULT 0 COMMENT '点赞数量' AFTER `cached_rating`,
ADD COLUMN `dislike_count` INT NOT NULL DEFAULT 0 COMMENT '踩数量' AFTER `like_count`,
ADD COLUMN `average_rating` DECIMAL(3,2) DEFAULT NULL COMMENT '平均评分（1.00-5.00分）' AFTER `dislike_count`;

-- 3. 添加索引以提升查询性能
ALTER TABLE `takeout_order` ADD INDEX `idx_like_status` (`like_status`);
ALTER TABLE `takeout_order` ADD INDEX `idx_user_rating` (`user_rating`);
ALTER TABLE `takeout_dish` ADD INDEX `idx_like_count` (`like_count`);
ALTER TABLE `takeout_dish` ADD INDEX `idx_average_rating` (`average_rating`);

-- 4. 创建订单点赞记录表（用于防止重复点赞和统计）
CREATE TABLE IF NOT EXISTS `takeout_order_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_id` BIGINT NOT NULL COMMENT '订单ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `like_type` TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  `rating` DECIMAL(2,1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）',
  `comment` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `creator` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_user` (`order_id`, `user_id`, `deleted`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_like_type` (`like_type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖订单点赞记录表';

-- 5. 创建菜品点赞记录表
CREATE TABLE IF NOT EXISTS `takeout_dish_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `dish_id` BIGINT NOT NULL COMMENT '菜品ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `like_type` TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  `rating` DECIMAL(2,1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）',
  `comment` VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  `creator` VARCHAR(64) NOT NULL DEFAULT '' COMMENT '创建者',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` VARCHAR(64) DEFAULT '' COMMENT '更新者',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_dish_user` (`dish_id`, `user_id`, `deleted`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_like_type` (`like_type`),
  KEY `idx_rating` (`rating`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖菜品点赞记录表';

-- 6. 插入一些测试数据（可选）
-- INSERT INTO `takeout_order_like` (`order_id`, `user_id`, `like_type`, `rating`, `comment`) 
-- VALUES (1, 1, 1, 4.5, '味道不错，服务很好！');

-- INSERT INTO `takeout_dish_like` (`dish_id`, `user_id`, `like_type`, `rating`, `comment`) 
-- VALUES (1, 1, 1, 5.0, '非常美味，强烈推荐！');

-- 执行完毕后的说明
-- 1. takeout_order表新增：like_status（点赞状态）、user_rating（用户评分）
-- 2. takeout_dish表新增：like_count（点赞数）、dislike_count（踩数）、average_rating（平均评分）
-- 3. 新增takeout_order_like表：记录订单点赞详情
-- 4. 新增takeout_dish_like表：记录菜品点赞详情
-- 5. 添加相关索引提升查询性能
