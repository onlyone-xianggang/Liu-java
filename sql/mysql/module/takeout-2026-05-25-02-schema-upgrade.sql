-- =============================================================================
-- takeout-2026-05-25-02-schema-upgrade.sql
-- 职能：旧库增量升级（仅遗留环境，新库请直接跑 01-schema）
-- 目标库：db-canyin-local
-- 执行：仅旧库 / 已跑过 test_data 的库；新库已跑 01 则跳过
-- 下一脚本：03-demo-merchant1.sql
-- =============================================================================
-- 本地旧库增量修复
-- 兼容 MySQL 5.7 / 8.0（Navicat 可整段执行）
-- 若已执行 tools/migrate_takeout_local_schema.py 可跳过

-- ============================================================
-- 1. takeout_dish 补 V2.1 字段（逐列检测，避免 IF NOT EXISTS 语法差异）
-- ============================================================

SET @db = DATABASE();

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'product_type'),
  'SELECT ''skip product_type''',
  'ALTER TABLE takeout_dish ADD COLUMN product_type TINYINT NOT NULL DEFAULT 1 COMMENT ''商品类型（1菜品/2饮品）'' AFTER merchant_cuisine_id'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'brand'),
  'SELECT ''skip brand''',
  'ALTER TABLE takeout_dish ADD COLUMN brand VARCHAR(64) COMMENT ''品牌'' AFTER name'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'unit_price'),
  'SELECT ''skip unit_price''',
  'ALTER TABLE takeout_dish ADD COLUMN unit_price INT COMMENT ''饮品单价（分）'' AFTER standard_portion'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'specification'),
  'SELECT ''skip specification''',
  'ALTER TABLE takeout_dish ADD COLUMN specification VARCHAR(128) COMMENT ''规格'' AFTER unit_price'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'optional_specifications'),
  'SELECT ''skip optional_specifications''',
  'ALTER TABLE takeout_dish ADD COLUMN optional_specifications JSON COMMENT ''可选规格'' AFTER specification'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'discount_rate'),
  'SELECT ''skip discount_rate''',
  'ALTER TABLE takeout_dish ADD COLUMN discount_rate DECIMAL(5,2) COMMENT ''折扣率'' AFTER discount_price'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'is_h'),
  'SELECT ''skip is_h''',
  'ALTER TABLE takeout_dish ADD COLUMN is_h TINYINT COMMENT ''荤素'' AFTER heat_per_100g'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'is_recommend'),
  'SELECT ''skip is_recommend''',
  'ALTER TABLE takeout_dish ADD COLUMN is_recommend TINYINT NOT NULL DEFAULT 0 COMMENT ''是否推荐'' AFTER monthly_sales'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'is_selected'),
  'SELECT ''skip is_selected''',
  'ALTER TABLE takeout_dish ADD COLUMN is_selected TINYINT NOT NULL DEFAULT 0 COMMENT ''是否精选'' AFTER is_recommend'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'sort_order'),
  'SELECT ''skip sort_order''',
  'ALTER TABLE takeout_dish ADD COLUMN sort_order INT DEFAULT 0 COMMENT ''排序'' AFTER is_selected'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- 旧库有 category 字段时，从 category 回填 is_recommend / is_selected
SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'category'),
  'UPDATE takeout_dish SET is_recommend = IF(category IN (2, 3), 1, 0), is_selected = IF(category = 3, 1, 0), product_type = IF(beverage_category_id IS NOT NULL OR beverage_price IS NOT NULL, 2, 1) WHERE deleted = 0',
  'UPDATE takeout_dish SET product_type = IF(beverage_category_id IS NOT NULL OR beverage_price IS NOT NULL, 2, 1) WHERE deleted = 0'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ============================================================
-- 2. 周菜谱表
-- ============================================================

CREATE TABLE IF NOT EXISTS takeout_week_menu (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '周菜谱ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  day_of_week TINYINT NOT NULL COMMENT '星期几（0周一/.../5周六）',
  menu_list JSON NOT NULL COMMENT '菜品ID列表',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) NOT NULL DEFAULT '',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater VARCHAR(64) NOT NULL DEFAULT '',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted BIT(1) NOT NULL DEFAULT b'0',
  tenant_id BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_day (merchant_id, day_of_week, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='周菜谱表';

INSERT INTO takeout_week_menu (id, merchant_id, day_of_week, menu_list, status, tenant_id, creator, updater) VALUES
(1, 1, 0, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 3)), 1, 1, 'system', 'system'),
(2, 1, 1, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2)), 1, 1, 'system', 'system'),
(3, 1, 2, JSON_ARRAY(JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 3)), 1, 1, 'system', 'system'),
(4, 1, 3, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 3)), 1, 1, 'system', 'system'),
(5, 1, 4, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 3)), 1, 1, 'system', 'system'),
(6, 1, 5, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2)), 1, 1, 'system', 'system')
ON DUPLICATE KEY UPDATE menu_list = VALUES(menu_list), status = VALUES(status), tenant_id = VALUES(tenant_id);

-- ============================================================
-- 3. 库存预扣 + 订单积分字段（原 v2.1-increment 已合并）
-- ============================================================

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish_inventory' AND COLUMN_NAME = 'reserved_stock'),
  'SELECT ''skip reserved_stock''',
  'ALTER TABLE takeout_dish_inventory ADD COLUMN reserved_stock INT NOT NULL DEFAULT 0 COMMENT ''预扣库存'' AFTER remaining_stock'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'used_points'),
  'SELECT ''skip used_points''',
  'ALTER TABLE takeout_order ADD COLUMN used_points INT DEFAULT 0 COMMENT ''使用积分数'' AFTER coupon_name'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ============================================================
-- 4. 菜系字典 tenant_id 修正（旧数据 tenant_id=0 导致 App 查不到）
-- ============================================================

UPDATE takeout_cuisine_category SET tenant_id = 1 WHERE tenant_id = 0;

-- ============================================================
-- 5. DishDO / OrderDO 遗留字段补齐（与 01-schema 对齐）
-- ============================================================

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'beverage_category_id'),
  'SELECT ''skip beverage_category_id''',
  'ALTER TABLE takeout_dish ADD COLUMN beverage_category_id BIGINT COMMENT ''饮品分类ID（遗留）'' AFTER product_type'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'beverage_price'),
  'SELECT ''skip beverage_price''',
  'ALTER TABLE takeout_dish ADD COLUMN beverage_price INT COMMENT ''饮品价格（遗留）'' AFTER standard_portion'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'beverage_specification'),
  'SELECT ''skip beverage_specification''',
  'ALTER TABLE takeout_dish ADD COLUMN beverage_specification VARCHAR(128) COMMENT ''饮品规格（遗留）'' AFTER beverage_price'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'category'),
  'SELECT ''skip category''',
  'ALTER TABLE takeout_dish ADD COLUMN category TINYINT DEFAULT 1 COMMENT ''展示分类（遗留）'' AFTER monthly_sales'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'cached_rating'),
  'SELECT ''skip cached_rating''',
  'ALTER TABLE takeout_dish ADD COLUMN cached_rating JSON COMMENT ''缓存评分统计'' AFTER last_rated_at'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'like_count'),
  'SELECT ''skip like_count''',
  'ALTER TABLE takeout_dish ADD COLUMN like_count INT NOT NULL DEFAULT 0 COMMENT ''点赞数量'' AFTER cached_rating'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'dislike_count'),
  'SELECT ''skip dislike_count''',
  'ALTER TABLE takeout_dish ADD COLUMN dislike_count INT NOT NULL DEFAULT 0 COMMENT ''踩数量'' AFTER like_count'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'average_rating'),
  'SELECT ''skip average_rating''',
  'ALTER TABLE takeout_dish ADD COLUMN average_rating DECIMAL(3,2) DEFAULT NULL COMMENT ''平均评分'' AFTER dislike_count'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- takeout_order: is_liked → like_status + user_rating
SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'like_status'),
  'SELECT ''skip like_status''',
  IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'is_liked'),
    'ALTER TABLE takeout_order CHANGE COLUMN is_liked like_status TINYINT NOT NULL DEFAULT 0 COMMENT ''点赞状态（0未操作/1点赞/2踩）''',
    'ALTER TABLE takeout_order ADD COLUMN like_status TINYINT NOT NULL DEFAULT 0 COMMENT ''点赞状态（0未操作/1点赞/2踩）'' AFTER auto_cancel_time'
  )
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'user_rating'),
  'SELECT ''skip user_rating''',
  'ALTER TABLE takeout_order ADD COLUMN user_rating DECIMAL(2,1) DEFAULT NULL COMMENT ''用户评分'' AFTER like_status'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

CREATE TABLE IF NOT EXISTS takeout_beverage_category (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '饮品分类ID',
  name VARCHAR(50) NOT NULL COMMENT '饮品名称',
  specifications JSON NOT NULL COMMENT '可选规格数组',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) NOT NULL DEFAULT '',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater VARCHAR(64) NOT NULL DEFAULT '',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted BIT(1) NOT NULL DEFAULT b'0',
  tenant_id BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uniq_beverage_name (name, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='饮品分类字典表';

CREATE TABLE IF NOT EXISTS takeout_dish_like (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  dish_id BIGINT NOT NULL COMMENT '菜品ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  like_type TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  rating DECIMAL(2,1) DEFAULT NULL COMMENT '用户评分',
  comment VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  creator VARCHAR(64) NOT NULL DEFAULT '',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater VARCHAR(64) NOT NULL DEFAULT '',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted BIT(1) NOT NULL DEFAULT b'0',
  tenant_id BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_dish_user (dish_id, user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖菜品点赞记录表';

CREATE TABLE IF NOT EXISTS takeout_order_like (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  like_type TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  rating DECIMAL(2,1) DEFAULT NULL COMMENT '用户评分',
  comment VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  creator VARCHAR(64) NOT NULL DEFAULT '',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updater VARCHAR(64) NOT NULL DEFAULT '',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  deleted BIT(1) NOT NULL DEFAULT b'0',
  tenant_id BIGINT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_user (order_id, user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖订单点赞记录表';

-- ============================================================
-- 6. 库存表去重 + 唯一约束修复（delivery_point_id=NULL 时 MySQL 允许多行）
-- ============================================================

DELETE t1 FROM takeout_dish_inventory t1
INNER JOIN takeout_dish_inventory t2
  ON t1.merchant_id = t2.merchant_id
 AND t1.dish_id = t2.dish_id
 AND t1.inventory_date = t2.inventory_date
 AND t1.time_slot = t2.time_slot
 AND t1.deleted = t2.deleted
 AND t1.delivery_point_id <=> t2.delivery_point_id
 AND t1.id > t2.id;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish_inventory' AND COLUMN_NAME = 'delivery_point_scope'),
  'SELECT ''skip delivery_point_scope''',
  'ALTER TABLE takeout_dish_inventory ADD COLUMN delivery_point_scope BIGINT GENERATED ALWAYS AS (IFNULL(delivery_point_id, 0)) STORED COMMENT ''取餐点范围键（0=全取餐点共享）'' AFTER delivery_point_id'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish_inventory' AND INDEX_NAME = 'uniq_inventory' AND COLUMN_NAME = 'delivery_point_scope'),
  'SELECT ''skip uniq_inventory scope''',
  CONCAT(
    'ALTER TABLE takeout_dish_inventory DROP INDEX uniq_inventory, ',
    'ADD UNIQUE KEY uniq_inventory (merchant_id, dish_id, delivery_point_scope, inventory_date, time_slot, deleted)'
  )
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- ============================================================
-- 7. 购物车软删唯一键冲突修复（清理软删行 + 唯一键去掉 deleted）
-- ============================================================

DELETE FROM takeout_cart WHERE deleted = b'1';

SET @sql = (SELECT IF(
  EXISTS(
    SELECT 1 FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_cart'
      AND INDEX_NAME = 'uniq_user_merchant_dish_spec'
      AND COLUMN_NAME = 'deleted'
  ),
  CONCAT(
    'ALTER TABLE takeout_cart DROP INDEX uniq_user_merchant_dish_spec, ',
    'ADD UNIQUE KEY uniq_user_merchant_dish_spec (user_id, merchant_id, dish_id, specification)'
  ),
  'SELECT ''skip cart uniq without deleted'''
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
