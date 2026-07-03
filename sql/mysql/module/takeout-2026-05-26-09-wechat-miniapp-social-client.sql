-- =============================================================================
-- 微信小程序换绑后：社交客户端（手机号一键登录）
-- 错误示例：{"errcode":40013,"errmsg":"invalid appid"}
-- 原因：前端 manifest 的 AppID 与 system_social_client / yaml 中不一致
-- =============================================================================
-- 使用前请替换 YOUR_MINI_APP_SECRET 为新小程序 AppSecret（微信公众平台 → 开发 → 开发管理 → 开发设置）
-- 当前前端 manifest.json 中的 AppID：wx0865b553bc5ebb2c

-- 1) 查看当前配置（在管理库执行）
-- SELECT id, name, social_type, user_type, client_id, client_secret, status, deleted, tenant_id
-- FROM system_social_client
-- WHERE social_type = 34 AND user_type = 1 AND tenant_id = 1;

-- 2) 若已有记录则更新；无记录则插入
INSERT INTO system_social_client
  (id, name, social_type, user_type, client_id, client_secret, agent_id, status, creator, create_time, updater, update_time, deleted, tenant_id)
VALUES
  (43, '餐饮外卖微信小程序', 34, 1, 'wx0865b553bc5ebb2c', 'YOUR_MINI_APP_SECRET', NULL, 0, '1', NOW(), '1', NOW(), b'0', 1)
ON DUPLICATE KEY UPDATE
  name = VALUES(name),
  client_id = VALUES(client_id),
  client_secret = VALUES(client_secret),
  status = 0,
  deleted = b'0',
  updater = '1',
  update_time = NOW();

-- 3) 执行后重启 system-server（member-server 通过 RPC 调 SocialClientApi）
-- 4) 微信开发者工具重新编译上传，真机再试「授权手机号」
