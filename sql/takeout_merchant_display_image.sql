-- ----------------------------
-- Table structure for takeout_merchant_display_image
-- ----------------------------
DROP TABLE IF EXISTS `takeout_merchant_display_image`;
CREATE TABLE `takeout_merchant_display_image` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `merchant_id` bigint NOT NULL COMMENT '商家ID',
  `image_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '图片URL',
  `image_type` tinyint NOT NULL DEFAULT '1' COMMENT '图片类型（1营业执照/2店铺环境/3菜品展示/4其他）',
  `description` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT '图片描述',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序序号',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT '状态（0禁用/1启用）',
  `creator` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '创建者',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updater` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci DEFAULT '' COMMENT '更新者',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` bit(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  `tenant_id` bigint NOT NULL DEFAULT '0' COMMENT '租户编号',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_merchant_id` (`merchant_id`) USING BTREE COMMENT '商家ID索引',
  INDEX `idx_tenant_id` (`tenant_id`) USING BTREE COMMENT '租户ID索引'
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '商家展示图片表';

-- ----------------------------
-- Records of takeout_merchant_display_image
-- ----------------------------
-- 插入一些示例数据（可选）
INSERT INTO `takeout_merchant_display_image` (`merchant_id`, `image_url`, `image_type`, `description`, `sort_order`, `status`, `creator`, `updater`, `tenant_id`) VALUES 
(1, 'https://example.com/images/license1.jpg', 1, '营业执照', 1, 1, 'admin', 'admin', 1),
(1, 'https://example.com/images/shop1.jpg', 2, '店铺环境', 2, 1, 'admin', 'admin', 1),
(1, 'https://example.com/images/dish1.jpg', 3, '菜品展示', 3, 1, 'admin', 'admin', 1);
