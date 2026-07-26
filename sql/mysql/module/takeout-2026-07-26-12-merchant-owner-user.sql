-- 商家表增加店主会员用户ID（店权校验）
-- 执行库：业务库（含 takeout_merchant）

ALTER TABLE takeout_merchant
  ADD COLUMN owner_user_id BIGINT NULL COMMENT '店主会员用户ID' AFTER business_status;

ALTER TABLE takeout_merchant
  ADD INDEX idx_owner_user_id (owner_user_id, deleted);

-- 演示：将商家 1 绑定到指定会员用户（请改成实际店主 member_user.id 后执行）
-- UPDATE takeout_merchant SET owner_user_id = 285 WHERE id = 1 AND deleted = 0;
