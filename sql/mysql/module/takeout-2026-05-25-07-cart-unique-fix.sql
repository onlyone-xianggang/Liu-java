-- =============================================================================
-- takeout-2026-05-25-07-cart-unique-fix.sql
-- 修复购物车软删触发 uniq_user_merchant_dish_spec 冲突
-- 目标库：db-canyin-local
--
-- 说明：MySQL 生成列不能引用 AUTO_INCREMENT 的 id，故不用 cart_scope。
--       购物车为临时数据，业务层已改为物理删除；唯一键只约束业务字段。
-- =============================================================================

USE `db-canyin-local`;

-- 1. 清理历史软删行（若已执行过可跳过）
DELETE FROM takeout_cart WHERE deleted = b'1';

-- 2. 重建唯一索引：去掉 deleted（及 cart_scope）
ALTER TABLE takeout_cart
  DROP INDEX uniq_user_merchant_dish_spec,
  ADD UNIQUE KEY uniq_user_merchant_dish_spec (user_id, merchant_id, dish_id, specification);
