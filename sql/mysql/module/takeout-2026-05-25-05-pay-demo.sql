-- =============================================================================
-- takeout-2026-05-25-05-pay-demo.sql
-- 职能：外卖支付应用 + mock 渠道（本地下单联调）
-- 目标库：db-canyin-local 或含 pay_app 的库
-- 前置：04-admin-menu.sql
-- 下一脚本：06-notify-template.sql（可选）
-- =============================================================================
-- 外卖支付应用配置（需 pay 模块表已存在，tenant_id=1）
INSERT INTO pay_app
(id, app_key, name, status, remark, order_notify_url, refund_notify_url, transfer_notify_url, tenant_id)
VALUES
(9, 'takeout', '餐饮外卖', 0, '外卖小程序支付',
 'http://127.0.0.1:48080/app-api/takeout/order/update-paid',
 '',
 '', 1)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  order_notify_url = VALUES(order_notify_url),
  refund_notify_url = VALUES(refund_notify_url);

-- mock 支付渠道（本地联调，无需真实微信/支付宝）
INSERT INTO pay_channel
(id, code, status, remark, fee_rate, app_id, config, tenant_id)
VALUES
(46, 'mock', 0, '外卖 mock 支付', 0, 9,
 '{"@class":"cn.iocoder.yudao.framework.pay.core.client.impl.NonePayClientConfig","name":"mock-conf"}', 1)
ON DUPLICATE KEY UPDATE app_id = VALUES(app_id), status = VALUES(status);
