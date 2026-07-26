-- =============================================================================
-- takeout-2026-05-25-01-schema.sql
-- 职能：全量建表（V2.1 完整版，与 Java DO 字段一一对应，无后续 ALTER）
-- 目标库：db-canyin-local（餐饮业务库）
-- 执行：新库必跑；旧库勿跑（会 DROP 表）→ 仅遗留环境改跑 02-schema-upgrade
-- 下一脚本：03-demo-merchant1.sql
-- =============================================================================
-- 餐饮外卖小程序 - 数据库设计 V2.1
-- 版本: 2.1
-- 日期: 2026-05-25
-- 说明:
-- 1. 基于 V2，按评审意见修订（展示表统一、轮播去重、购物车/评价/库存约束等）
-- 2. 店铺展示对齐已落地代码 takeout_merchant_display_image（废弃 takeout_shop_showcase）
-- 3. 轮播图统一走 takeout_config.config_key=carousel；homepage_config 仅管精选内容
-- 依赖: system_users、pay_order、pay_refund、infra_file；积分余额一期以 member 模块为准
-- ========================================

-- ========================================
-- 芋道规范说明
-- ========================================
-- 1. 标准字段: creator / create_time / updater / update_time / deleted / tenant_id
-- 2. 字符集: utf8mb4，排序规则: utf8mb4_unicode_ci
-- 3. 引擎: InnoDB；软删除: deleted BIT(1)
-- 4. 金额单位: 分（INT）
-- 5. 平台预设配置: merchant_id=0 且 tenant_id=0，商家未配置时 fallback 查询
-- ========================================

-- ========================================
-- 一、商家与运营
-- ========================================

-- V2 废弃表（从 V2 升级时执行）
DROP TABLE IF EXISTS takeout_shop_showcase;

DROP TABLE IF EXISTS takeout_merchant;
CREATE TABLE takeout_merchant (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '商家ID',
  name VARCHAR(255) NOT NULL COMMENT '商家名称',
  license_url VARCHAR(512) NOT NULL COMMENT '营业执照URL（主图，详情见 display_image）',
  province VARCHAR(50) COMMENT '省份',
  city VARCHAR(50) COMMENT '城市',
  district VARCHAR(50) COMMENT '区县',
  address_detail VARCHAR(255) COMMENT '详细地址',
  latitude DECIMAL(10, 8) COMMENT '纬度',
  longitude DECIMAL(11, 8) COMMENT '经度',
  contact_phone VARCHAR(20) COMMENT '联系电话',
  business_status TINYINT NOT NULL DEFAULT 1 COMMENT '营业状态（1营业/0歇业）',
  owner_user_id BIGINT NULL COMMENT '店主会员用户ID',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_business_status (business_status, deleted) COMMENT '营业状态索引',
  INDEX idx_geo (latitude, longitude) COMMENT '地理位置索引',
  INDEX idx_owner_user_id (owner_user_id, deleted) COMMENT '店主用户索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖商家信息表';

-- 厨房多媒体表（仅厨房直播/宣传视频/厨房实拍，不含营业执照等静态展示）
DROP TABLE IF EXISTS takeout_merchant_media;
CREATE TABLE takeout_merchant_media (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '媒体ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  media_type TINYINT NOT NULL COMMENT '媒体类型（1图片/2视频/3直播）',
  media_url VARCHAR(512) NOT NULL COMMENT '资源URL',
  thumbnail_url VARCHAR(512) COMMENT '缩略图URL',
  title VARCHAR(100) COMMENT '媒体标题',
  description TEXT COMMENT '描述内容',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  duration INT COMMENT '视频时长（秒）',
  live_status TINYINT DEFAULT 0 COMMENT '直播状态（0待开始/1直播中/2已结束）',
  scheduled_start DATETIME COMMENT '直播计划开始时间',
  scheduled_end DATETIME COMMENT '直播计划结束时间',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '审核状态（0待审核/1已通过/2已拒绝）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_type (merchant_id, media_type, deleted) COMMENT '商家媒体类型索引',
  INDEX idx_live_schedule (scheduled_start) COMMENT '直播排期索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家厨房多媒体表';

-- 商家展示图片表（对应前端 show-shop，一行一图，与 MerchantDisplayImageDO 对齐）
DROP TABLE IF EXISTS takeout_merchant_display_image;
CREATE TABLE takeout_merchant_display_image (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  image_url VARCHAR(512) NOT NULL COMMENT '图片URL',
  image_type TINYINT NOT NULL DEFAULT 1 COMMENT '图片类型（1营业执照/2店铺环境/3菜品展示/4其他）',
  description VARCHAR(200) COMMENT '图片描述',
  sort_order INT NOT NULL DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_type (merchant_id, image_type, status, sort_order, deleted) COMMENT '商家展示类型索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家展示图片表';

DROP TABLE IF EXISTS takeout_merchant_schedule;
CREATE TABLE takeout_merchant_schedule (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  meal_type TINYINT NOT NULL COMMENT '餐段类型（1午餐/2晚餐）',
  order_before_days TINYINT NOT NULL DEFAULT 1 COMMENT '提前预订天数',
  start_time TIME NOT NULL COMMENT '开始接单时间',
  end_time TIME NOT NULL COMMENT '截止接单时间',
  open_hours TIME COMMENT '出餐开始时间',
  max_orders INT COMMENT '最大接单量',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_meal (merchant_id, meal_type, deleted) COMMENT '商家餐段唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家接单时间规则表';

DROP TABLE IF EXISTS takeout_merchant_schedule_override;
CREATE TABLE takeout_merchant_schedule_override (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '规则ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  rule_date DATE NOT NULL COMMENT '特殊日期',
  meal_type TINYINT NOT NULL COMMENT '餐段类型（1午餐/2晚餐）',
  order_before_days TINYINT NOT NULL DEFAULT 1 COMMENT '提前预订天数',
  start_time TIME NOT NULL COMMENT '开始接单时间',
  end_time TIME NOT NULL COMMENT '截止接单时间',
  open_hours TIME COMMENT '出餐开始时间',
  max_orders INT COMMENT '最大接单量',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_date_meal (merchant_id, rule_date, meal_type, deleted) COMMENT '商家日期餐段唯一约束',
  INDEX idx_rule_date (rule_date) COMMENT '日期索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家特殊日期时间规则表';

DROP TABLE IF EXISTS takeout_merchant_announcement;
CREATE TABLE takeout_merchant_announcement (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  title VARCHAR(200) NOT NULL COMMENT '公告标题',
  content TEXT NOT NULL COMMENT '公告内容（支持富文本HTML）',
  image_url VARCHAR(512) COMMENT '公告图片URL',
  type TINYINT NOT NULL DEFAULT 1 COMMENT '公告类型（1普通公告）',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_status (merchant_id, status, create_time DESC, deleted) COMMENT '商家公告索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家公告表';

DROP TABLE IF EXISTS takeout_ingredient;
CREATE TABLE takeout_ingredient (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '食材展示ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  image_url VARCHAR(512) NOT NULL COMMENT '图片URL',
  description VARCHAR(512) NOT NULL COMMENT '文字说明',
  photo_date DATE NOT NULL COMMENT '拍摄日期（默认当日）',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_status (merchant_id, status, sort_order, deleted) COMMENT '商家食材展示索引',
  INDEX idx_merchant_create_time (merchant_id, create_time, status, deleted) COMMENT '首页今日食材索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='每日食材展示表';

-- 首页精选配置（轮播图统一走 takeout_config.config_key=carousel，本表不再存轮播）
DROP TABLE IF EXISTS takeout_homepage_config;
CREATE TABLE takeout_homepage_config (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  config_type TINYINT NOT NULL COMMENT '配置类型（1精选菜品/2精选菜系）',
  config_data JSON NOT NULL COMMENT '配置数据（精选菜品含 dishId/img；精选菜系含 cuisineId/名称）',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_merchant_type (merchant_id, config_type, status, deleted) COMMENT '商家精选配置索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='首页精选配置表';

-- 店铺配置表（about_us / privacy / ordering_tips / carousel / beverage_brand_specs）
DROP TABLE IF EXISTS takeout_config;
CREATE TABLE takeout_config (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID（0=平台预设，商家未配置时 fallback）',
  config_key VARCHAR(64) NOT NULL COMMENT '配置键（about_us/privacy/ordering_tips/carousel/beverage_brand_specs）',
  config_value TEXT COMMENT '配置值（carousel 存 JSON 数组 [{img,link,sort}]）',
  type TINYINT NOT NULL DEFAULT 1 COMMENT '配置类型（1关于我们/2隐私协议/3点餐须知/99其他）',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_config_key (merchant_id, config_key, deleted) COMMENT '商家配置键唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='店铺配置表';

-- ========================================
-- 二、分类与取餐点
-- ========================================

DROP TABLE IF EXISTS takeout_cuisine_category;
CREATE TABLE takeout_cuisine_category (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '菜系ID',
  name VARCHAR(50) NOT NULL COMMENT '菜系名称',
  icon_url VARCHAR(512) COMMENT '图标URL',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_cuisine_name (name, deleted) COMMENT '菜系名称唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜系字典表';

DROP TABLE IF EXISTS takeout_beverage_category;
CREATE TABLE takeout_beverage_category (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '饮品分类ID',
  name VARCHAR(50) NOT NULL COMMENT '饮品名称',
  specifications JSON NOT NULL COMMENT '可选规格数组',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_beverage_name (name, deleted) COMMENT '饮品名称唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='饮品分类字典表';

-- 遗留表（CategoryDO 兼容；业务已迁移至 takeout_cuisine_category）
DROP TABLE IF EXISTS takeout_category;
CREATE TABLE takeout_category (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  name VARCHAR(50) NOT NULL COMMENT '分类名称',
  image_url VARCHAR(512) COMMENT '分类图片URL',
  description VARCHAR(512) COMMENT '分类描述',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  sort INT DEFAULT 0 COMMENT '排序',
  popular BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否热门',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_category_name (name, deleted) COMMENT '分类名称唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='菜系分类表（遗留）';

DROP TABLE IF EXISTS takeout_merchant_cuisine;
CREATE TABLE takeout_merchant_cuisine (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  cuisine_id BIGINT NOT NULL COMMENT '菜系ID',
  name VARCHAR(50) NOT NULL COMMENT '商家自定义菜系名称',
  cover_image VARCHAR(512) COMMENT '封面图片URL',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_cuisine (merchant_id, cuisine_id, deleted) COMMENT '商家菜系唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家菜系关联表';

DROP TABLE IF EXISTS takeout_delivery_point;
CREATE TABLE takeout_delivery_point (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '取餐点ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  point_name VARCHAR(100) NOT NULL COMMENT '取餐点名称',
  province VARCHAR(50) NOT NULL COMMENT '省份',
  city VARCHAR(50) NOT NULL COMMENT '城市',
  district VARCHAR(50) NOT NULL COMMENT '区县',
  address_detail VARCHAR(255) NOT NULL COMMENT '详细地址',
  scene_images JSON COMMENT '场景图片URL数组',
  latitude DECIMAL(10, 8) NOT NULL COMMENT '纬度',
  longitude DECIMAL(11, 8) NOT NULL COMMENT '经度',
  open_hours VARCHAR(100) COMMENT '营业时间段，例如 11:40~12:30,17:50~18:20',
  contact_phone VARCHAR(20) COMMENT '联系电话',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  sort_order INT DEFAULT 0 COMMENT '排序序号',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_geo (latitude, longitude) COMMENT '地理坐标索引',
  INDEX idx_merchant_status (merchant_id, status, deleted) COMMENT '商家状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商家取餐点信息表';

-- ========================================
-- 三、商品（菜品 + 饮品 统一单表）
-- ========================================

DROP TABLE IF EXISTS takeout_dish;
CREATE TABLE takeout_dish (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '商品ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  merchant_cuisine_id BIGINT COMMENT '所属商家菜系ID',
  product_type TINYINT NOT NULL DEFAULT 1 COMMENT '商品类型（1菜品/2饮品）',
  beverage_category_id BIGINT COMMENT '饮品分类ID（遗留字段，V2.1 已废弃）',
  name VARCHAR(128) NOT NULL COMMENT '商品名称',
  brand VARCHAR(64) COMMENT '品牌名称（饮品使用）',
  cover_images JSON NOT NULL COMMENT '封面图URL数组',
  description TEXT COMMENT '商品描述/详情介绍',
  frame_price INT COMMENT '一格价格（分，菜品）',
  frame_portion INT COMMENT '一格材料用量（克，菜品）',
  small_portion_price INT COMMENT '小份价格（分，菜品）',
  small_portion INT COMMENT '小份材料用量（克，菜品）',
  standard_price INT COMMENT '标准价格（分，菜品）',
  standard_portion INT COMMENT '标准份材料用量（克，菜品）',
  beverage_price INT COMMENT '饮品价格（遗留，请用 unit_price）',
  beverage_specification VARCHAR(128) COMMENT '饮品规格（遗留，请用 specification）',
  unit_price INT COMMENT '饮品单价（分，饮品）',
  specification VARCHAR(128) COMMENT '当前选用规格',
  optional_specifications JSON COMMENT '可选规格数组（饮品）',
  discount_price INT COMMENT '折扣价（分）',
  discount_rate DECIMAL(5, 2) COMMENT '折扣率，如 8.80 表示 8.8 折',
  heat_per_100g INT COMMENT '每百克热量值（卡）',
  is_h TINYINT COMMENT '荤素标识（0素菜/1荤菜，仅菜品）',
  tips VARCHAR(512) COMMENT '温馨提示',
  sales_cycle TINYINT NOT NULL DEFAULT 3 COMMENT '销售时段（1午餐/2晚餐/3全天）',
  daily_stock INT COMMENT '日库存量（商品级默认，细粒度见 dish_inventory）',
  cumulative_sales INT DEFAULT 0 COMMENT '累计销量',
  monthly_sales INT DEFAULT 0 COMMENT '月销售量',
  category TINYINT DEFAULT 1 COMMENT '展示分类（遗留：1普通/2推荐/3精选，请用 is_recommend/is_selected）',
  is_recommend TINYINT NOT NULL DEFAULT 0 COMMENT '是否推荐（0否/1是）',
  is_selected TINYINT NOT NULL DEFAULT 0 COMMENT '是否精选（0否/1是）',
  sort_order INT DEFAULT 0 COMMENT '排序权重',
  status TINYINT DEFAULT 0 COMMENT '状态（0草稿/1上架/2下架）',
  rating DECIMAL(3, 2) UNSIGNED DEFAULT 0.00 COMMENT '平均评分（冗余，评价写入后异步回写）',
  rating_count INT UNSIGNED DEFAULT 0 COMMENT '评分次数（冗余，评价写入后异步回写）',
  last_rated_at DATETIME COMMENT '最近评分时间',
  cached_rating JSON COMMENT '缓存评分统计（JSON）',
  like_count INT NOT NULL DEFAULT 0 COMMENT '点赞数量',
  dislike_count INT NOT NULL DEFAULT 0 COMMENT '踩数量',
  average_rating DECIMAL(3, 2) DEFAULT NULL COMMENT '平均评分（1.00-5.00分）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  FULLTEXT INDEX idx_dish_search (name, description) COMMENT '商品搜索索引',
  INDEX idx_merchant_product (merchant_id, product_type, status, deleted) COMMENT '商家商品类型索引',
  INDEX idx_merchant_recommend (merchant_id, is_recommend, status, deleted) COMMENT '推荐商品索引',
  INDEX idx_merchant_selected (merchant_id, is_selected, status, deleted) COMMENT '精选商品索引',
  INDEX idx_cuisine (merchant_cuisine_id, status, deleted) COMMENT '菜系商品索引',
  INDEX idx_like_count (like_count) COMMENT '点赞数索引',
  INDEX idx_average_rating (average_rating) COMMENT '平均评分索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品信息表（菜品+饮品统一）';

DROP TABLE IF EXISTS takeout_week_menu;
CREATE TABLE takeout_week_menu (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '周菜谱ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  day_of_week TINYINT NOT NULL COMMENT '星期几（0周一/1周二/.../5周六，业务不含周日）',
  menu_list JSON NOT NULL COMMENT '菜品ID列表或菜品对象列表',
  status TINYINT NOT NULL DEFAULT 1 COMMENT '状态（0禁用/1启用）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_merchant_day (merchant_id, day_of_week, deleted) COMMENT '商家星期唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='周菜谱表';

-- 库存状态机（应用层必须遵守）:
--   可售库存 = remaining_stock - reserved_stock
--   创建订单(待支付)  → reserved_stock += qty
--   支付成功          → remaining_stock -= qty, reserved_stock -= qty
--   取消/超时未支付   → reserved_stock -= qty
--   初始化/补货       → total_stock / remaining_stock 增加，reserved_stock 不变
DROP TABLE IF EXISTS takeout_dish_inventory;
CREATE TABLE takeout_dish_inventory (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '库存ID',
  merchant_id BIGINT NOT NULL COMMENT '关联商家ID',
  dish_id BIGINT NOT NULL COMMENT '关联商品ID',
  delivery_point_id BIGINT COMMENT '取餐点ID（null=全取餐点共享）',
  delivery_point_scope BIGINT GENERATED ALWAYS AS (IFNULL(delivery_point_id, 0)) STORED COMMENT '取餐点范围键（0=全取餐点共享，用于唯一约束）',
  inventory_date DATE NOT NULL COMMENT '库存日期',
  time_slot TINYINT NOT NULL COMMENT '时段（1午餐/2晚餐）',
  total_stock INT NOT NULL COMMENT '总库存量',
  remaining_stock INT NOT NULL COMMENT '剩余库存',
  reserved_stock INT NOT NULL DEFAULT 0 COMMENT '预扣库存',
  version INT NOT NULL DEFAULT 0 COMMENT '乐观锁版本',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_inventory (merchant_id, dish_id, delivery_point_scope, inventory_date, time_slot, deleted) COMMENT '库存唯一约束',
  INDEX idx_date_slot (inventory_date, time_slot) COMMENT '日期时段索引',
  CONSTRAINT chk_inventory_reserved CHECK (reserved_stock >= 0),
  CONSTRAINT chk_inventory_remaining CHECK (remaining_stock >= 0),
  CONSTRAINT chk_inventory_total CHECK (total_stock >= 0),
  CONSTRAINT chk_inventory_reserved_le_remaining CHECK (reserved_stock <= remaining_stock)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='商品库存管理表';

-- ========================================
-- 四、购物车
-- ========================================

DROP TABLE IF EXISTS takeout_cart;
CREATE TABLE takeout_cart (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '购物车ID',
  user_id BIGINT NOT NULL COMMENT '用户ID（关联 system_users）',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  dish_id BIGINT NOT NULL COMMENT '商品ID',
  quantity INT NOT NULL DEFAULT 1 COMMENT '数量',
  specification VARCHAR(128) NOT NULL DEFAULT '' COMMENT '规格（一格/小份/标准/饮品规格；无规格用空串）',
  selected TINYINT NOT NULL DEFAULT 1 COMMENT '是否选中（0否/1是）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_user_merchant_dish_spec (user_id, merchant_id, dish_id, specification) COMMENT '用户商家商品规格唯一（购物车删除走物理删）',
  INDEX idx_user (user_id, deleted) COMMENT '用户购物车索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='购物车表';

-- ========================================
-- 五、订单
-- ========================================

DROP TABLE IF EXISTS takeout_order;
CREATE TABLE takeout_order (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单ID',
  order_no VARCHAR(64) NOT NULL COMMENT '订单号',
  merchant_id BIGINT NOT NULL COMMENT '商家ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  delivery_point_id BIGINT COMMENT '取餐点ID',
  pickup_address VARCHAR(512) COMMENT '取餐地址文本快照',
  pickup_code VARCHAR(16) COMMENT '取餐码（支付成功后生成）',
  meal_type TINYINT NOT NULL COMMENT '餐段类型（1午餐/2晚餐）',
  expected_date DATE NOT NULL COMMENT '期望取餐日期',
  have_meals_time DATETIME COMMENT '用户期望用餐时间',
  items JSON COMMENT '商品清单快照（展示用；业务以 order_item 为准）',
  original_amount INT NOT NULL COMMENT '原始金额（分）',
  discount_amount INT DEFAULT 0 COMMENT '优惠金额（分）',
  total_amount INT NOT NULL COMMENT '实付金额（分）',
  coupon_id BIGINT COMMENT '使用的优惠券ID',
  coupon_name VARCHAR(128) COMMENT '优惠券名称',
  used_points INT DEFAULT 0 COMMENT '使用积分数',
  notes VARCHAR(512) COMMENT '订单备注',
  status TINYINT DEFAULT 0 COMMENT '订单状态（0待支付/1已支付/2制作中/3待取餐/4已完成/5已取消/6超时未取）',
  pay_order_id BIGINT COMMENT '支付订单ID（关联 pay_order.id）',
  payment_time DATETIME COMMENT '支付时间',
  accepted_time DATETIME COMMENT '商家接单时间',
  preparing_time DATETIME COMMENT '开始制作时间',
  ready_time DATETIME COMMENT '制作完成时间',
  estimated_time VARCHAR(64) COMMENT '预计取餐时间',
  delivered_time DATETIME COMMENT '送达时间',
  completed_time DATETIME COMMENT '订单完成时间',
  canceled_time DATETIME COMMENT '取消时间',
  cancel_reason VARCHAR(255) COMMENT '取消原因',
  auto_cancel_time DATETIME COMMENT '自动取消时间',
  like_status TINYINT NOT NULL DEFAULT 0 COMMENT '点赞状态（0未操作/1点赞/2踩）',
  user_rating DECIMAL(2, 1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_order_no (order_no, deleted) COMMENT '订单号唯一',
  INDEX idx_user_status_time (user_id, status, create_time DESC, deleted) COMMENT '用户订单状态索引',
  INDEX idx_merchant_time (merchant_id, create_time DESC, deleted) COMMENT '商家订单索引',
  INDEX idx_expected_date (expected_date) COMMENT '取餐日期索引',
  INDEX idx_pickup_code (pickup_code, deleted) COMMENT '取餐码索引',
  INDEX idx_status (status, deleted) COMMENT '订单状态索引',
  INDEX idx_like_status (like_status) COMMENT '点赞状态索引',
  INDEX idx_user_rating (user_rating) COMMENT '用户评分索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖订单表';

DROP TABLE IF EXISTS takeout_order_item;
CREATE TABLE takeout_order_item (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '明细ID',
  order_id BIGINT NOT NULL COMMENT '所属订单ID',
  dish_id BIGINT NOT NULL COMMENT '商品ID（冗余）',
  product_type TINYINT NOT NULL DEFAULT 1 COMMENT '商品类型（1菜品/2饮品）',
  dish_name VARCHAR(128) NOT NULL COMMENT '商品名称',
  dish_img VARCHAR(512) COMMENT '商品图片URL',
  price INT NOT NULL COMMENT '单价（分）',
  quantity INT NOT NULL COMMENT '购买数量',
  subtotal INT NOT NULL COMMENT '小计金额（分）',
  specification VARCHAR(128) NOT NULL DEFAULT '' COMMENT '规格描述',
  merchant_cuisine_id BIGINT COMMENT '所属商家菜系ID',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_order_id (order_id, deleted) COMMENT '订单明细索引',
  INDEX idx_dish_id (dish_id, deleted) COMMENT '商品销量统计索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单明细表';

-- ========================================
-- 六、评价（按订单明细维度，一条明细一条评价）
-- ========================================

DROP TABLE IF EXISTS takeout_comment;
CREATE TABLE takeout_comment (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '评价ID',
  order_id BIGINT NOT NULL COMMENT '关联订单ID',
  order_item_id BIGINT NOT NULL COMMENT '关联订单明细ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  dish_id BIGINT NOT NULL COMMENT '关联商品ID（冗余）',
  dish_name VARCHAR(128) COMMENT '商品名称（冗余快照）',
  rating TINYINT NOT NULL COMMENT '评分（1-5星）',
  content TEXT COMMENT '评价内容',
  images JSON COMMENT '评价图片URL数组',
  is_anonymous TINYINT NOT NULL DEFAULT 0 COMMENT '是否匿名（0否/1是）',
  reply_content TEXT COMMENT '商家回复',
  reply_time DATETIME COMMENT '回复时间',
  like_count INT DEFAULT 0 COMMENT '点赞数',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_order_item (order_id, order_item_id, deleted) COMMENT '同一订单明细只能评价一次',
  INDEX idx_dish_rating (dish_id, rating, create_time DESC, deleted) COMMENT '商品评分索引',
  INDEX idx_user_time (user_id, create_time DESC, deleted) COMMENT '用户评价索引',
  INDEX idx_order (order_id, deleted) COMMENT '订单评价索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评价表';

-- 评价回写策略: 新增/修改/删除评价后，异步聚合更新 takeout_dish.rating / rating_count / last_rated_at

DROP TABLE IF EXISTS takeout_dish_like;
CREATE TABLE takeout_dish_like (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  dish_id BIGINT NOT NULL COMMENT '菜品ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  like_type TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  rating DECIMAL(2, 1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）',
  comment VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uk_dish_user (dish_id, user_id, deleted) COMMENT '用户菜品唯一',
  INDEX idx_user_id (user_id) COMMENT '用户索引',
  INDEX idx_like_type (like_type) COMMENT '操作类型索引',
  INDEX idx_rating (rating) COMMENT '评分索引',
  INDEX idx_create_time (create_time) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖菜品点赞记录表';

DROP TABLE IF EXISTS takeout_order_like;
CREATE TABLE takeout_order_like (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  order_id BIGINT NOT NULL COMMENT '订单ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  like_type TINYINT NOT NULL COMMENT '操作类型（1点赞/2踩）',
  rating DECIMAL(2, 1) DEFAULT NULL COMMENT '用户评分（1.0-5.0分）',
  comment VARCHAR(500) DEFAULT NULL COMMENT '评价内容',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uk_order_user (order_id, user_id, deleted) COMMENT '用户订单唯一',
  INDEX idx_user_id (user_id) COMMENT '用户索引',
  INDEX idx_like_type (like_type) COMMENT '操作类型索引',
  INDEX idx_create_time (create_time) COMMENT '创建时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='外卖订单点赞记录表';

-- ========================================
-- 七、营销（优惠券 / 抽奖 / 积分）
-- ========================================

DROP TABLE IF EXISTS takeout_coupon_template;
CREATE TABLE takeout_coupon_template (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '模板ID',
  merchant_id BIGINT COMMENT '关联商家ID（null=平台券）',
  name VARCHAR(128) NOT NULL COMMENT '优惠券名称',
  description TEXT COMMENT '优惠券描述',
  type TINYINT NOT NULL COMMENT '优惠券类型（1折扣券/2满减券/3礼品券）',
  value INT NOT NULL COMMENT '面值（分；折扣券为折扣率*100）',
  min_amount INT COMMENT '最低消费金额（分）',
  max_amount INT COMMENT '最高优惠金额（分）',
  valid_days INT NOT NULL COMMENT '有效天数',
  total_count INT NOT NULL COMMENT '发行总量',
  received_count INT DEFAULT 0 COMMENT '已领取数量',
  used_count INT DEFAULT 0 COMMENT '已使用数量',
  max_receive_count INT DEFAULT 1 COMMENT '每人限领次数',
  applicable_scope TINYINT NOT NULL DEFAULT 1 COMMENT '适用范围（1全场/2指定菜系/3指定菜品）',
  code VARCHAR(32) COMMENT '券码（核销用）',
  start_time DATETIME NOT NULL COMMENT '开始时间',
  end_time DATETIME NOT NULL COMMENT '结束时间',
  status TINYINT DEFAULT 1 COMMENT '状态（0禁用/1启用/2过期）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_status_time (status, start_time, end_time, deleted) COMMENT '状态时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券模板表';

DROP TABLE IF EXISTS takeout_coupon_applicable;
CREATE TABLE takeout_coupon_applicable (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  template_id BIGINT NOT NULL COMMENT '优惠券模板ID',
  target_type TINYINT NOT NULL COMMENT '类型（1菜系ID/2菜品ID）',
  target_id BIGINT NOT NULL COMMENT '菜系ID或菜品ID',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_template_target (template_id, target_type, target_id, deleted) COMMENT '模板适用范围唯一'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='优惠券适用范围表';

DROP TABLE IF EXISTS takeout_user_coupon;
CREATE TABLE takeout_user_coupon (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户券ID',
  user_id BIGINT NOT NULL COMMENT '关联用户ID',
  template_id BIGINT NOT NULL COMMENT '优惠券模板ID',
  merchant_id BIGINT COMMENT '关联商家ID',
  name VARCHAR(128) NOT NULL COMMENT '优惠券名称',
  description TEXT NOT NULL COMMENT '优惠券描述',
  type TINYINT NOT NULL COMMENT '优惠券类型（1折扣券/2满减券/3礼品券）',
  value INT NOT NULL COMMENT '面值（分/折扣率*100）',
  min_amount INT COMMENT '使用条件（分）',
  max_amount INT COMMENT '最高优惠金额（分）',
  status TINYINT DEFAULT 1 COMMENT '使用状态（1未使用/2已使用/3已过期）',
  start_date DATE NOT NULL COMMENT '有效期开始',
  expire_date DATE NOT NULL COMMENT '有效期截止',
  used_time DATETIME COMMENT '使用时间',
  used_order_id BIGINT COMMENT '使用的订单ID',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_user_status (user_id, status, deleted) COMMENT '用户券状态索引',
  INDEX idx_expire_status (expire_date, status, deleted) COMMENT '有效期状态索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户优惠券表';

DROP TABLE IF EXISTS takeout_lottery_activity;
CREATE TABLE takeout_lottery_activity (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '活动ID',
  merchant_id BIGINT COMMENT '关联商家ID（null=平台活动）',
  title VARCHAR(128) NOT NULL COMMENT '活动标题',
  description TEXT COMMENT '活动描述/规则（富文本）',
  start_time DATETIME NOT NULL COMMENT '开始时间',
  end_time DATETIME NOT NULL COMMENT '结束时间',
  prize_config JSON NOT NULL COMMENT '奖品配置（type/name/value/probability）',
  daily_free_count INT DEFAULT 1 COMMENT '每日免费次数',
  ad_reward_count INT DEFAULT 1 COMMENT '观看广告奖励次数',
  paid_lottery_price INT DEFAULT 0 COMMENT '付费抽奖单价（分，0=未开启）',
  daily_paid_count INT DEFAULT 0 COMMENT '每日付费抽奖次数上限（0=不限制）',
  status TINYINT DEFAULT 1 COMMENT '活动状态（0禁用/1启用/2过期）',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_status_time (status, start_time, end_time, deleted) COMMENT '状态时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='抽奖活动配置表';

DROP TABLE IF EXISTS takeout_lottery_record;
CREATE TABLE takeout_lottery_record (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  user_id BIGINT NOT NULL COMMENT '关联用户ID',
  activity_id BIGINT NOT NULL COMMENT '关联活动ID',
  lottery_type TINYINT NOT NULL COMMENT '抽奖类型（1免费/2广告奖励/3付费）',
  pay_order_id BIGINT COMMENT '付费抽奖支付单ID',
  prize_type VARCHAR(50) COMMENT '奖品类型（coupon/points/cash）',
  prize_name VARCHAR(100) COMMENT '奖品名称',
  prize_value INT COMMENT '奖品价值',
  prize_detail JSON COMMENT '奖品详情',
  is_winning TINYINT DEFAULT 0 COMMENT '是否中奖（0未中奖/1中奖）',
  status TINYINT DEFAULT 0 COMMENT '领取状态（0待领取/1已领取/2已过期）',
  claimed_time DATETIME COMMENT '领取时间',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_user_lottery (user_id, create_time DESC, deleted) COMMENT '用户抽奖记录索引',
  INDEX idx_winning_time (is_winning, create_time DESC, deleted) COMMENT '中奖时间索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户抽奖记录表';

DROP TABLE IF EXISTS takeout_user_lottery_count;
CREATE TABLE takeout_user_lottery_count (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  user_id BIGINT NOT NULL COMMENT '关联用户ID',
  activity_id BIGINT NOT NULL COMMENT '关联活动ID',
  lottery_date DATE NOT NULL COMMENT '抽奖日期',
  free_count INT DEFAULT 0 COMMENT '免费抽奖次数',
  ad_count INT DEFAULT 0 COMMENT '广告奖励次数',
  paid_count INT DEFAULT 0 COMMENT '付费抽奖次数',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  UNIQUE KEY uniq_user_activity_date (user_id, activity_id, lottery_date, deleted) COMMENT '用户活动日期唯一约束'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户每日抽奖次数统计表';

-- 积分流水（业务明细；用户积分余额以 member 模块为准，本表 balance 为流水快照）
DROP TABLE IF EXISTS takeout_points_log;
CREATE TABLE takeout_points_log (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '流水ID',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  type TINYINT NOT NULL COMMENT '类型（1获得/2使用）',
  points INT NOT NULL COMMENT '积分变动数量（正数）',
  source VARCHAR(64) NOT NULL COMMENT '来源描述',
  related_order_id BIGINT COMMENT '关联订单ID',
  balance INT NOT NULL COMMENT '变动后余额快照（展示用，权威余额见 member_point）',
  remark VARCHAR(256) COMMENT '备注',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_user_points (user_id, create_time DESC, deleted) COMMENT '用户积分流水索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='积分流水表';

-- ========================================
-- 八、退款（二期启用，一期人工电话处理）
-- ========================================

DROP TABLE IF EXISTS takeout_refund;
CREATE TABLE takeout_refund (
  id BIGINT NOT NULL AUTO_INCREMENT COMMENT '退款ID',
  order_id BIGINT NOT NULL COMMENT '关联订单ID',
  order_no VARCHAR(64) NOT NULL COMMENT '订单号（冗余）',
  merchant_id BIGINT NOT NULL COMMENT '商家ID（冗余，便于商家端查询）',
  user_id BIGINT NOT NULL COMMENT '用户ID',
  refund_amount INT NOT NULL COMMENT '退款金额（分）',
  refund_reason VARCHAR(512) COMMENT '退款原因',
  refund_type TINYINT NOT NULL COMMENT '退款类型（1自动退款/2人工审核）',
  status TINYINT NOT NULL DEFAULT 0 COMMENT '状态（0申请中/1已退款/2已拒绝/3已取消）',
  reject_reason VARCHAR(255) COMMENT '拒绝原因',
  pay_refund_id BIGINT COMMENT '退款单ID（关联 pay_refund.id）',
  apply_time DATETIME COMMENT '申请时间',
  complete_time DATETIME COMMENT '完成时间',
  creator VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '创建者',
  create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  updater VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT '' COMMENT '更新者',
  update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  deleted BIT(1) NOT NULL DEFAULT b'0' COMMENT '是否删除',
  tenant_id BIGINT NOT NULL DEFAULT 0 COMMENT '租户编号',
  PRIMARY KEY (id),
  INDEX idx_order (order_id, deleted) COMMENT '订单退款索引',
  INDEX idx_merchant_time (merchant_id, create_time DESC, deleted) COMMENT '商家退款索引',
  INDEX idx_user_time (user_id, create_time DESC, deleted) COMMENT '用户退款索引'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='退款表（二期启用）';

-- ========================================
-- 初始化数据
-- ========================================

INSERT INTO takeout_cuisine_category (id, name, sort_order, creator, tenant_id) VALUES
(1, '川菜', 1, 'system', 1),
(2, '粤菜', 2, 'system', 1),
(3, '湘菜', 3, 'system', 1),
(4, '鲁菜', 4, 'system', 1),
(5, '苏菜', 5, 'system', 1),
(6, '浙菜', 6, 'system', 1),
(7, '闽菜', 7, 'system', 1),
(8, '徽菜', 8, 'system', 1),
(9, '饮品', 9, 'system', 1),
(10, '汤品', 10, 'system', 1);

INSERT INTO takeout_config (id, merchant_id, config_key, config_value, type, creator) VALUES
(1, 0, 'beverage_brand_specs', '[
 {"brand":"可口可乐","specifications":["300ml*24 迷你瓶","300ml*24 矮罐","330ml*24 高细罐","600ml*24","1.25L*12","2L*6"]},
 {"brand":"零度可乐","specifications":["330ml*24"]},
 {"brand":"百事可乐","specifications":["300ml*12 迷你瓶","300ml*24 矮罐","600ml*24"]},
 {"brand":"雪碧","specifications":["300ml*24 迷你瓶","330ml*24 矮罐","330ml*24 高细罐","600ml*24","1.25L*12","2L*6"]},
 {"brand":"芬达","specifications":["300ml*24 迷你瓶","330ml*24 矮罐","330ml*24 高细罐","600ml*12","1.25L*12"]},
 {"brand":"七喜/美年达","specifications":["300ml*12 迷你瓶"]},
 {"brand":"怡宝 矿泉水","specifications":["350ml*24","550ml*24"]},
 {"brand":"百岁山 矿泉水","specifications":["348ml*24","570ml*24"]},
 {"brand":"农夫山泉 矿泉水","specifications":["380ml*24","550ml*28"]},
 {"brand":"冰露 矿泉水","specifications":["350ml*24","550ml*24"]},
 {"brand":"纯悦 矿泉水","specifications":["350ml*24"]},
 {"brand":"康师傅 矿泉水","specifications":["550ml*24"]},
 {"brand":"娃哈哈 矿泉水","specifications":["596ml*24"]},
 {"brand":"康师傅 冰红茶","specifications":["250ml*24","500ml*24"]},
 {"brand":"康师傅 绿茶","specifications":["500ml*24"]},
 {"brand":"康师傅 茉莉蜜茶","specifications":["250ml*24","500ml*24"]},
 {"brand":"康师傅 茉莉清茶","specifications":["500ml*24"]},
 {"brand":"康师傅 酸梅汤","specifications":["500ml*15"]},
 {"brand":"统一冰红茶","specifications":["500ml*18"]},
 {"brand":"三得利乌龙茶（无糖）","specifications":["500ml*15"]},
 {"brand":"维他柠檬茶","specifications":["250ml*24"]},
 {"brand":"脉动","specifications":["600ml*15"]},
 {"brand":"尖叫","specifications":["550ml*24"]},
 {"brand":"海之言","specifications":["500ml*15"]},
 {"brand":"红牛","specifications":["250ml*24"]},
 {"brand":"王老吉/加多宝","specifications":["310ml*24"]}
]', 99, 'system');

-- ========================================
-- V2.1 变更摘要（相对 V2）
-- ========================================
-- 【删除/废弃】
-- 1. 删除 takeout_shop_showcase，统一为 takeout_merchant_display_image（对齐 MerchantDisplayImageDO）
-- 2. takeout_homepage_config 不再承载轮播图（config_type 改为 1精选菜品/2精选菜系）
-- 3. takeout_config 移除 type=4 轮播图枚举，轮播统一 config_key=carousel
-- 4. takeout_dish 保留 category / beverage_* 等遗留字段，与 DishDO 查询列一致
-- 5. takeout_order 使用 like_status / user_rating（非 is_liked）
-- 6. 新增 takeout_beverage_category / takeout_dish_like / takeout_order_like / takeout_category（遗留）
--
-- 【约束修复】
-- 1. takeout_cart.specification 改为 NOT NULL DEFAULT ''，修复唯一键 NULL 重复问题
-- 2. takeout_cart 唯一键不含 deleted；购物车删除走物理删，避免软删唯一键冲突
-- 2. takeout_order_item.specification 同步 NOT NULL DEFAULT ''
-- 3. takeout_comment 改为按明细评价：order_item_id NOT NULL，唯一键 (order_id, order_item_id)
-- 4. takeout_dish_inventory 增加 CHECK 约束 + 库存状态机注释
--
-- 【规范增强】
-- 1. 所有表显式 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
-- 2. takeout_dish.rating 字段注明「评价异步回写」策略
-- 3. takeout_points_log.balance 注明以 member 模块为权威余额
-- 4. takeout_refund 新增 merchant_id，pay_refund_id 关联 pay_refund.id
-- 5. takeout_merchant_media 职责收窄为厨房多媒体，静态展示走 display_image
