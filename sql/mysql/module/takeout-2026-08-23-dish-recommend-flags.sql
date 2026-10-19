-- =============================================================================
-- 菜品推荐/精选：从遗留 category 回填 is_recommend / is_selected
-- =============================================================================

UPDATE takeout_dish
SET is_recommend = 1
WHERE category = 2
  AND deleted = b'0'
  AND (is_recommend IS NULL OR is_recommend = 0);

UPDATE takeout_dish
SET is_selected = 1
WHERE category = 3
  AND deleted = b'0'
  AND (is_selected IS NULL OR is_selected = 0);

-- 非推荐/非精选的普通菜品，确保标志位为 0
UPDATE takeout_dish
SET is_recommend = 0, is_selected = 0
WHERE category = 1
  AND deleted = b'0'
  AND (is_recommend IS NULL OR is_selected IS NULL);
