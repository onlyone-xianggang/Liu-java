-- =============================================================================
-- takeout-2026-07-26-10-ingredient-fields.sql
-- 职能：每日食材字段调整（image_url / description / photo_date）+ 管理菜单
-- 目标库：db-canyin-local（表结构）；菜单部分目标库 db-yudao-cloud
-- 执行：已有 takeout_ingredient 旧结构库必跑；新库若已跑更新后的 01-schema 可跳过表结构段
-- =============================================================================

SET @db = DATABASE();

-- 1. 新增业务字段
SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'image_url'),
  'SELECT ''skip image_url''',
  'ALTER TABLE takeout_ingredient ADD COLUMN image_url VARCHAR(512) NULL COMMENT ''图片URL'' AFTER merchant_id'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'description'),
  'SELECT ''skip description''',
  'ALTER TABLE takeout_ingredient ADD COLUMN description VARCHAR(512) NULL COMMENT ''文字说明'' AFTER image_url'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'photo_date'),
  'SELECT ''skip photo_date''',
  'ALTER TABLE takeout_ingredient ADD COLUMN photo_date DATE NULL COMMENT ''拍摄日期（默认当日）'' AFTER description'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

-- 2. 旧数据迁移（title/images -> description/image_url）
SET @has_title = (SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'title');
SET @has_images = (SELECT COUNT(1) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'images');

SET @sql = IF(@has_title > 0,
  'UPDATE takeout_ingredient SET description = COALESCE(NULLIF(description, ''''), title) WHERE description IS NULL OR description = ''''',
  'SELECT ''skip migrate description''');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = IF(@has_images > 0,
  'UPDATE takeout_ingredient SET image_url = COALESCE(NULLIF(image_url, ''''), JSON_UNQUOTE(JSON_EXTRACT(images, ''$[0]''))) WHERE image_url IS NULL OR image_url = ''''',
  'SELECT ''skip migrate image_url''');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

UPDATE takeout_ingredient
SET photo_date = COALESCE(photo_date, DATE(create_time), CURDATE())
WHERE photo_date IS NULL;

UPDATE takeout_ingredient SET image_url = '' WHERE image_url IS NULL;
UPDATE takeout_ingredient SET description = '' WHERE description IS NULL;

-- 3. 字段非空约束
ALTER TABLE takeout_ingredient
  MODIFY COLUMN image_url VARCHAR(512) NOT NULL COMMENT '图片URL',
  MODIFY COLUMN description VARCHAR(512) NOT NULL COMMENT '文字说明',
  MODIFY COLUMN photo_date DATE NOT NULL COMMENT '拍摄日期（默认当日）';

-- 4. 废弃旧字段（保留兼容，改为可空）
SET @sql = IF(@has_title > 0,
  'ALTER TABLE takeout_ingredient MODIFY COLUMN title VARCHAR(256) NULL COMMENT ''(废弃)原标题''',
  'SELECT ''skip title nullable''');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND INDEX_NAME = 'idx_merchant_create_time'),
  'SELECT ''skip idx_merchant_create_time''',
  'ALTER TABLE takeout_ingredient ADD INDEX idx_merchant_create_time (merchant_id, create_time, status, deleted)'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
