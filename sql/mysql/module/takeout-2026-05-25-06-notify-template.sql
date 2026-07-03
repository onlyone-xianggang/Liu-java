-- =============================================================================
-- takeout-2026-05-25-06-notify-template.sql
-- 职能：站内信模板（取餐通知 / 取餐提醒）
-- 目标库：db-yudao-cloud（含 system_notify_template 的主库）
-- 前置：05-pay-demo.sql（可选）
-- 说明：本批次最后一个脚本
-- =============================================================================
-- 餐饮外卖：站内信模板演示

DELETE FROM system_notify_template WHERE code IN ('takeout_order_ready', 'takeout_order_pickup_remind');

INSERT INTO system_notify_template (
  name, code, nickname, content, type, params, status, remark, creator, updater, deleted
) VALUES (
  '外卖订单待取餐', 'takeout_order_ready', '外卖系统',
  '您的订单 {orderNo} 已制作完成，取餐码 {pickupCode}，请前往 {pickupAddress} 取餐。',
  2, '["orderNo","pickupAddress","pickupCode"]', 0, '制作完成时发送', 'system', 'system', b'0'
);

INSERT INTO system_notify_template (
  name, code, nickname, content, type, params, status, remark, creator, updater, deleted
) VALUES (
  '外卖取餐提醒', 'takeout_order_pickup_remind', '外卖系统',
  '您的订单 {orderNo}（{expectedDate} {mealTypeName}）即将超过取餐时间，请尽快取餐。',
  2, '["orderNo","expectedDate","mealTypeName"]', 0, '取餐截止前 30 分钟提醒', 'system', 'system', b'0'
);

SELECT id, code, name, status FROM system_notify_template WHERE code LIKE 'takeout_order_%';
