-- 抽奖活动：付费抽奖单价与每日付费次数上限；抽奖记录绑定支付单
-- 执行库：业务库

ALTER TABLE takeout_lottery_activity
  ADD COLUMN paid_lottery_price INT NULL DEFAULT 0 COMMENT '付费抽奖单价（分，0=未开启）' AFTER ad_reward_count,
  ADD COLUMN daily_paid_count INT NULL DEFAULT 0 COMMENT '每日付费抽奖次数上限（0=不限制，需已支付）' AFTER paid_lottery_price;

ALTER TABLE takeout_lottery_record
  ADD COLUMN pay_order_id BIGINT NULL COMMENT '付费抽奖支付单ID' AFTER lottery_type,
  ADD INDEX idx_pay_order_id (pay_order_id);
