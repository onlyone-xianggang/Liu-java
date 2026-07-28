-- =============================================================================
-- takeout-2026-07-28-14-order-print-reserve.sql
-- 职能：外卖订单预留打印平台单据字段（对接由外部完成，本脚本仅落库位）
-- 目标库：db-canyin-local
-- =============================================================================

SET @db = DATABASE();

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_status'),
  'SELECT ''skip print_status''',
  'ALTER TABLE takeout_order ADD COLUMN print_status TINYINT NOT NULL DEFAULT 0 COMMENT ''打印状态（0未推送/1已推送/2成功/3失败）'' AFTER user_rating'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_platform'),
  'SELECT ''skip print_platform''',
  'ALTER TABLE takeout_order ADD COLUMN print_platform VARCHAR(32) NULL COMMENT ''打印平台标识'' AFTER print_status'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_ticket_no'),
  'SELECT ''skip print_ticket_no''',
  'ALTER TABLE takeout_order ADD COLUMN print_ticket_no VARCHAR(64) NULL COMMENT ''外部打印单据号'' AFTER print_platform'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_content'),
  'SELECT ''skip print_content''',
  'ALTER TABLE takeout_order ADD COLUMN print_content JSON NULL COMMENT ''出单内容快照/扩展'' AFTER print_ticket_no'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_time'),
  'SELECT ''skip print_time''',
  'ALTER TABLE takeout_order ADD COLUMN print_time DATETIME NULL COMMENT ''打印时间'' AFTER print_content'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;

SET @sql = (SELECT IF(
  EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'takeout_order' AND COLUMN_NAME = 'print_error_msg'),
  'SELECT ''skip print_error_msg''',
  'ALTER TABLE takeout_order ADD COLUMN print_error_msg VARCHAR(512) NULL COMMENT ''打印失败原因'' AFTER print_time'
)); PREPARE s FROM @sql; EXECUTE s; DEALLOCATE PREPARE s;
