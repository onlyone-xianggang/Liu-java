-- 会员默认餐盒（与默认取餐点同模式）
-- 库：业务库

SET @db := DATABASE();

SET @sql := (
  SELECT IF(COUNT(*) = 0,
    'ALTER TABLE member_user ADD COLUMN lunch_box_id BIGINT NULL COMMENT ''默认餐盒ID''',
    'SELECT 1')
  FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'member_user' AND COLUMN_NAME = 'lunch_box_id'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
