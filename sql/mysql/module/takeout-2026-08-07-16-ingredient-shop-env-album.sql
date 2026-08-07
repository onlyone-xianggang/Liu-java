-- 每日食材 / 店铺环境：提交快照表（append-only，展示取最新一条）
-- 库：业务库（如 db-canyin-local / 线上对应 takeout 库）

CREATE TABLE IF NOT EXISTS takeout_ingredient_album (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '快照ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  titles JSON NOT NULL COMMENT '标题数组，与 images 等长',
  images JSON NOT NULL COMMENT '图片URL数组，与 titles 等长',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_latest (merchant_id, status, deleted, id) COMMENT '商家最新食材快照'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日食材提交快照表';

CREATE TABLE IF NOT EXISTS takeout_shop_env_album (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '快照ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  titles JSON NOT NULL COMMENT '标题数组，与 images 等长',
  images JSON NOT NULL COMMENT '图片URL数组，与 titles 等长',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_latest (merchant_id, status, deleted, id) COMMENT '商家最新店铺环境快照'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺环境提交快照表';
