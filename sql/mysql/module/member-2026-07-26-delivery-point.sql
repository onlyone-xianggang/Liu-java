-- =============================================================================
-- 会员用户默认取餐点（与订餐 deliveryPointId 同类型，资料/订餐双向同步）
-- =============================================================================

ALTER TABLE member_user
  ADD COLUMN delivery_point_id BIGINT NULL COMMENT '默认取餐点ID（关联 takeout_delivery_point.id）' AFTER area_id;
