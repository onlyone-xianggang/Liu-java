-- =============================================================================
-- takeout-2026-07-26-11-ingredient-admin-menu.sql
-- 职能：每日食材管理后台菜单 + 超管权限
-- 目标库：db-yudao-cloud（含 system_menu 的主库）
-- 注意：system_menu 无 tenant_id；system_role_menu 有 tenant_id
-- =============================================================================

-- 若上次菜单插入失败、角色菜单已写入，可直接重跑本脚本（ON DUPLICATE KEY 幂等）

INSERT INTO system_menu
(id, name, permission, type, sort, parent_id, path, icon, component, component_name, status, visible, keep_alive, always_show, creator)
VALUES
(5460, '每日食材', 'takeout:ingredient:query', 2, 17, 5300, 'ingredient', 'ep:orange', 'takeout/ingredient/index', 'TakeoutIngredient', 0, b'1', b'1', b'1', '1'),
(5461, '食材查询', 'takeout:ingredient:query', 3, 1, 5460, '', '', '', NULL, 0, b'1', b'1', b'1', '1'),
(5462, '食材创建', 'takeout:ingredient:create', 3, 2, 5460, '', '', '', NULL, 0, b'1', b'1', b'1', '1'),
(5463, '食材更新', 'takeout:ingredient:update', 3, 3, 5460, '', '', '', NULL, 0, b'1', b'1', b'1', '1'),
(5464, '食材删除', 'takeout:ingredient:delete', 3, 4, 5460, '', '', '', NULL, 0, b'1', b'1', b'1', '1'),
(5465, '食材导出', 'takeout:ingredient:export', 3, 5, 5460, '', '', '', NULL, 0, b'1', b'1', b'1', '1')
ON DUPLICATE KEY UPDATE name = VALUES(name), component = VALUES(component), permission = VALUES(permission);

INSERT INTO system_role_menu (id, role_id, menu_id, creator, tenant_id)
VALUES
(53090, 1, 5460, '1', 1),
(53091, 1, 5461, '1', 1),
(53092, 1, 5462, '1', 1),
(53093, 1, 5463, '1', 1),
(53094, 1, 5464, '1', 1),
(53095, 1, 5465, '1', 1)
ON DUPLICATE KEY UPDATE role_id = VALUES(role_id), menu_id = VALUES(menu_id);
