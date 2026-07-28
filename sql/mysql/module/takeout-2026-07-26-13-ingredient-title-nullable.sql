-- =============================================================================
-- takeout-2026-07-26-13-ingredient-title-nullable.sql
-- 职能：废弃字段 title 改为可空（新创建食材不再写 title，否则 MySQL 报 Field 'title' doesn't have a default value）
-- 目标库：db-canyin-local
-- =============================================================================

SET @db = DATABASE();
SET @has_title = (SELECT COUNT(1) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_ingredient' AND COLUMN_NAME = 'title');

SET @sql = IF(@has_title > 0,
  'ALTER TABLE takeout_ingredient MODIFY COLUMN title VARCHAR(256) NULL COMMENT ''(废弃)原标题''',
  'SELECT ''skip title nullable''');
PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
