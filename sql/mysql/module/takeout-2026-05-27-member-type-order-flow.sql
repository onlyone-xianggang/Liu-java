-- =============================================================================
-- 会员岗位类型 + 订单状态语义升级 + 配餐地点申请 + 餐损申请
-- member_type: 0店主 1配送员 3顾客（默认）
-- 订单状态: 0待支付 1待出餐 2配送中 3已送达 4已完成 5已取消
-- =============================================================================

-- 1) 会员岗位
ALTER TABLE member_user
  ADD COLUMN member_type TINYINT NOT NULL DEFAULT 3 COMMENT '会员岗位（0店主/1配送员/3顾客）' AFTER register_terminal;

-- 示例：将指定用户设为店主（请按实际 user id 修改）
-- UPDATE member_user SET member_type = 0 WHERE id = 1;
-- UPDATE member_user SET member_type = 1 WHERE id = 2;

-- 2) 历史订单状态迁移（旧：2制作中→1待出餐，3待取餐→2配送中，6超时→4已完成）
UPDATE takeout_order SET status = 1 WHERE status = 2 AND deleted = b'0';
UPDATE takeout_order SET status = 2 WHERE status = 3 AND deleted = b'0';
UPDATE takeout_order SET status = 4 WHERE status = 6 AND deleted = b'0';

-- 3) 配餐地点申请（工地/聚会等临时大批量配送）
DROP TABLE IF EXISTS takeout_delivery_location_apply;
CREATE TABLE takeout_delivery_location_apply (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  merchant_id BIGINT NOT NULL DEFAULT 1 COMMENT '商家ID',
  user_id BIGINT NOT NULL COMMENT '申请人会员ID',
  location_name VARCHAR(128) NOT NULL COMMENT '地点名称（工地/聚会等）',
  address_detail VARCHAR(512) NOT NULL COMMENT '详细地址',
  contact_name VARCHAR(64) COMMENT '联系人',
  contact_phone VARCHAR(20) COMMENT '联系电话',
  expected_date DATE NOT NULL COMMENT '期望配餐日期',
  meal_type TINYINT NOT NULL COMMENT '餐段（1午餐/2晚餐）',
  portion_count INT NOT NULL COMMENT '配餐份数',
  meal_standard VARCHAR(512) NOT NULL COMMENT '配餐标准说明',
  remark VARCHAR(512) COMMENT '补充说明',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0待审核/1已通过/2已拒绝）',
  audit_remark VARCHAR(512) COMMENT '审核备注',
  audit_time DATETIME COMMENT '审核时间',
  creator VARCHAR(64) NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_user (user_id, deleted),
  INDEX idx_merchant_status (merchant_id, status, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='临时配餐地点申请';

-- 4) 餐损赔付申请（审核后走微信退款，业务层对接 pay 模块）
DROP TABLE IF EXISTS takeout_order_damage_claim;
CREATE TABLE takeout_order_damage_claim (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '申请ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  user_id BIGINT NOT NULL COMMENT '申请人',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  description VARCHAR(512) NOT NULL COMMENT '餐损说明',
  image_urls JSON COMMENT '凭证图片',
  claim_amount INT NOT NULL COMMENT '申请赔付金额（分）',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0待审核/1已赔付/2已拒绝）',
  audit_remark VARCHAR(512) COMMENT '审核备注',
  refund_id BIGINT COMMENT '退款单ID（pay_refund）',
  creator VARCHAR(64) NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_order (order_id, deleted),
  INDEX idx_user (user_id, deleted)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单餐损赔付申请';
