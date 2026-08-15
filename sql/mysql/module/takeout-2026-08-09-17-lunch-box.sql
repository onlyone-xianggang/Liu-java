-- 餐盒独立表 + 菜品/购物车/订单归属字段 + 默认餐盒迁移
-- 库：业务库（线上 db-yudao-cloud / 本地 db-canyin-local）

CREATE TABLE IF NOT EXISTS takeout_lunch_box (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '餐盒ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  name VARCHAR(64) NOT NULL DEFAULT '' COMMENT '餐盒名称',
  img VARCHAR(512) NOT NULL COMMENT '展示图URL',
  capacity INT NOT NULL DEFAULT 0 COMMENT '容量（克）',
  tips VARCHAR(512) NOT NULL DEFAULT '' COMMENT '温馨提示',
  is_microwave TINYINT NOT NULL DEFAULT 0 COMMENT '是否可微波：1是/0否',
  price INT NOT NULL DEFAULT 100 COMMENT '餐盒费（分），可为0/1/100等',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '0停用/1启用',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序',
  creator VARCHAR(64) NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_status (merchant_id, status, deleted, sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖餐盒表';

-- 菜品归属（可重复执行：先判断列是否存在由运维控制；此处用简单 ADD，已存在会失败可忽略）
SET @db := DATABASE();

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_dish ADD COLUMN lunch_box_id BIGINT NULL COMMENT ''所属餐盒ID'' AFTER merchant_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'lunch_box_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_dish ADD COLUMN copied_from_dish_id BIGINT NULL COMMENT ''复制来源菜品ID'' AFTER lunch_box_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND COLUMN_NAME = 'copied_from_dish_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_dish ADD INDEX idx_lunch_box (merchant_id, lunch_box_id, status, deleted)',
    'SELECT 1')
  FROM information_schema.STATISTICS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_dish' AND INDEX_NAME = 'idx_lunch_box'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_cart ADD COLUMN lunch_box_id BIGINT NOT NULL DEFAULT 0 COMMENT ''当前选中餐盒ID'' AFTER merchant_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_cart' AND COLUMN_NAME = 'lunch_box_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_order ADD COLUMN lunch_box_id BIGINT NULL COMMENT ''下单餐盒ID'' AFTER merchant_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'lunch_box_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_order ADD COLUMN lunch_box_price INT NOT NULL DEFAULT 0 COMMENT ''餐盒费快照（分）'' AFTER lunch_box_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'lunch_box_price'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_order ADD COLUMN lunch_box_capacity INT NULL COMMENT ''餐盒容量快照（克）'' AFTER lunch_box_price',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'lunch_box_capacity'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_order ADD COLUMN lunch_box_name VARCHAR(64) NULL COMMENT ''餐盒名称快照'' AFTER lunch_box_capacity',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'lunch_box_name'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE takeout_order_item ADD COLUMN lunch_box_id BIGINT NULL COMMENT ''冗余所属餐盒'' AFTER order_id',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order_item' AND COLUMN_NAME = 'lunch_box_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为每个商家创建默认餐盒（若不存在）并把无归属菜品挂上去
INSERT INTO takeout_lunch_box (
  merchant_id, name, img, capacity, tips, is_microwave, price, status, sort_order,
  creator, create_time, updater, update_time, deleted, tenant_id
)
SELECT m.id, '默认餐盒', '', 0, '', 0, 0, 1, 0,
       'system', NOW(), 'system', NOW(), b'0', IFNULL(NULLIF(m.tenant_id, 0), 1)
FROM takeout_merchant m
WHERE m.deleted = b'0'
  AND NOT EXISTS (
    SELECT 1 FROM takeout_lunch_box b
    WHERE b.merchant_id = m.id AND b.deleted = b'0' AND b.name = '默认餐盒'
  );

-- 兼容历史误写入 tenant_id=0 的默认餐盒
UPDATE takeout_lunch_box b
INNER JOIN takeout_merchant m ON m.id = b.merchant_id
SET b.tenant_id = IFNULL(NULLIF(m.tenant_id, 0), 1)
WHERE b.tenant_id = 0 OR b.tenant_id IS NULL;

UPDATE takeout_dish d
INNER JOIN takeout_lunch_box b
  ON b.merchant_id = d.merchant_id AND b.deleted = b'0' AND b.name = '默认餐盒'
SET d.lunch_box_id = b.id
WHERE d.deleted = b'0'
  AND (d.lunch_box_id IS NULL OR d.lunch_box_id = 0);
