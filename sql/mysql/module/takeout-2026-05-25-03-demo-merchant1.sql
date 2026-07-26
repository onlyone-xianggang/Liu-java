-- =============================================================================
-- takeout-2026-05-25-03-demo-merchant1.sql
-- 职能：单商户演示数据（merchant_id=1，tenant_id=1）
-- 目标库：db-canyin-local
-- 前置：01-schema 或 02-schema-upgrade（新库仅跑 01）
-- 下一脚本：04-admin-menu.sql（主库）→ 05-pay-demo → 06-notify-template
-- =============================================================================

SET NAMES utf8mb4;

-- 图片常量（OSS 演示图）
SET @img1 = 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg';
SET @img2 = 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg';
SET @img3 = 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg';
SET @img4 = 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg';
SET @img5 = 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg';

-- -----------------------------------------------------------------------------
-- 1. 菜系字典（tenant_id 必须为 1，否则 App 多租户过滤查不到）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_cuisine_category (id, name, icon_url, sort_order, status, creator, updater, tenant_id) VALUES
(1, '川菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 1, 1, 'system', 'system', 1),
(2, '粤菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg', 2, 1, 'system', 'system', 1),
(3, '湘菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg', 3, 1, 'system', 'system', 1),
(4, '家常菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg', 4, 1, 'system', 'system', 1),
(5, '饮品', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg', 5, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), icon_url = VALUES(icon_url), tenant_id = 1, status = 1;

UPDATE takeout_cuisine_category SET tenant_id = 1 WHERE tenant_id = 0;

-- -----------------------------------------------------------------------------
-- 2. 商家基础信息
-- -----------------------------------------------------------------------------
INSERT INTO takeout_merchant (
  id, name, license_url, province, city, district, address_detail,
  latitude, longitude, contact_phone, business_status, owner_user_id, creator, updater, tenant_id
) VALUES (
  1, '川香美食',
  'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg',
  '广东省', '深圳市', '南山区', '科技园南区深南大道9988号',
  22.53620000, 113.94010000, '0755-12345678', 1, NULL, 'system', 'system', 1
) ON DUPLICATE KEY UPDATE name = VALUES(name), business_status = 1, contact_phone = VALUES(contact_phone);
-- owner_user_id 为空时：店主角色首次操作店铺会自动认领；也可手动 UPDATE 绑定

-- -----------------------------------------------------------------------------
-- 3. 商家菜系
-- -----------------------------------------------------------------------------
INSERT INTO takeout_merchant_cuisine (id, merchant_id, cuisine_id, name, cover_image, sort_order, status, creator, updater, tenant_id) VALUES
(1, 1, 1, '经典川菜', @img1, 1, 1, 'system', 'system', 1),
(2, 1, 4, '家常小炒', @img4, 2, 1, 'system', 'system', 1),
(3, 1, 5, '清凉饮品', @img3, 3, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), status = 1, cover_image = VALUES(cover_image);

-- -----------------------------------------------------------------------------
-- 3b. 饮品分类字典（点餐页饮品规格）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_beverage_category (id, name, specifications, sort_order, status, creator, updater, tenant_id) VALUES
(1, '可口可乐', '["330ml*24","500ml*24","1.25L*12"]', 1, 1, 'system', 'system', 1),
(2, '雪碧', '["330ml*24","500ml*24","2L*6"]', 2, 1, 'system', 'system', 1),
(3, '怡宝矿泉水', '["350ml*24","550ml*24"]', 3, 1, 'system', 'system', 1),
(4, '红牛', '["250ml*24"]', 4, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), specifications = VALUES(specifications), status = 1;

-- -----------------------------------------------------------------------------
-- 4. 公告
-- -----------------------------------------------------------------------------
INSERT INTO takeout_merchant_announcement (id, merchant_id, title, content, image_url, status, sort_order, creator, updater, tenant_id) VALUES
(1, 1, '开业大酬宾', '川香美食隆重开业！即日起全场8.8折，欢迎新老客户光临！',
 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 1, 1, 'system', 'system', 1),
(2, 1, '新品上市', '本店新推出麻婆豆腐、宫保鸡丁、水煮鱼等经典川菜，口味正宗，欢迎品尝！', @img2, 1, 2, 'system', 'system', 1),
(3, 1, '午餐预订提醒', '午餐取餐 11:40-12:30，晚餐取餐 17:50-18:20，请提前 2 小时下单。', @img4, 1, 3, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE title = VALUES(title), status = 1;

-- -----------------------------------------------------------------------------
-- 5. 取餐点
-- -----------------------------------------------------------------------------
INSERT INTO takeout_delivery_point (
  id, merchant_id, point_name, province, city, district, address_detail,
  scene_images, latitude, longitude, open_hours, contact_phone, status, sort_order, creator, updater, tenant_id
) VALUES (
  1, 1, '川香美食南山店取餐点', '广东省', '深圳市', '南山区', '科技园南区深南大道9988号1楼',
  JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg'),
  22.53620000, 113.94010000, '11:00-13:30,17:00-20:30', '0755-12345678', 1, 1, 'system', 'system', 1
) ON DUPLICATE KEY UPDATE point_name = VALUES(point_name), status = 1;

-- -----------------------------------------------------------------------------
-- 6. 菜品（category: 1普通/2推荐/3精选 — 首页推荐 API 依赖此字段）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_dish (
  id, merchant_id, merchant_cuisine_id, product_type, beverage_category_id, name, brand, cover_images, description,
  frame_price, frame_portion, small_portion_price, small_portion, standard_price, standard_portion,
  beverage_price, beverage_specification, unit_price, specification, optional_specifications,
  discount_price, heat_per_100g, is_h, tips, sales_cycle, daily_stock,
  cumulative_sales, monthly_sales, category, is_recommend, is_selected, sort_order, status,
  rating, rating_count, like_count, average_rating, creator, updater, tenant_id
) VALUES
-- 经典川菜
(1, 1, 1, 1, NULL, '麻婆豆腐', NULL,
 JSON_ARRAY(@img1), '正宗川味麻婆豆腐，麻辣鲜香，豆腐嫩滑',
 800, 150, 1200, 250, 1500, 350, NULL, NULL, NULL, NULL, NULL,
 1200, 120, 1, '微辣可调，老少皆宜', 3, 50, 256, 89, 3, 1, 1, 1, 1, 4.50, 23, 128, 4.50, 'system', 'system', 1),
(2, 1, 1, 1, NULL, '宫保鸡丁', NULL,
 JSON_ARRAY(@img2), '经典川菜宫保鸡丁，鸡肉嫩滑，花生脆香',
 1000, 180, 1600, 280, 2000, 380, NULL, NULL, NULL, NULL, NULL,
 1800, 150, 1, '含花生，过敏者慎用', 3, 40, 189, 67, 2, 1, 0, 2, 1, 4.30, 18, 96, 4.30, 'system', 'system', 1),
(4, 1, 1, 1, NULL, '水煮鱼', NULL,
 JSON_ARRAY(@img5), '鲜嫩鱼片配麻辣汤底，下饭神器',
 1200, 200, 1800, 320, 2400, 450, NULL, NULL, NULL, NULL, NULL,
 2200, 200, 1, '重辣，可备注减辣', 3, 30, 145, 52, 2, 1, 0, 3, 1, 4.60, 21, 88, 4.60, 'system', 'system', 1),
(5, 1, 1, 1, NULL, '鱼香肉丝', NULL,
 JSON_ARRAY(@img4), '鱼香味型，酸甜微辣，肉丝滑嫩',
 900, 160, 1400, 260, 1800, 360, NULL, NULL, NULL, NULL, NULL,
 1600, 130, 1, '经典下饭菜', 3, 45, 132, 48, 2, 1, 0, 4, 1, 4.40, 16, 72, 4.40, 'system', 'system', 1),
(6, 1, 1, 1, NULL, '夫妻肺片', NULL,
 JSON_ARRAY(@img1), '凉菜经典，麻辣鲜香，口感丰富',
 1100, 180, 1700, 300, 2100, 400, NULL, NULL, NULL, NULL, NULL,
 1900, 140, 1, '含牛杂，介意者慎点', 3, 25, 98, 35, 1, 0, 0, 5, 1, 4.20, 12, 45, 4.20, 'system', 'system', 1),
-- 家常小炒
(3, 1, 2, 1, NULL, '家常回锅肉', NULL,
 JSON_ARRAY(@img3), '家常风味回锅肉，肥瘦相间，香辣下饭',
 1200, 200, 1800, 300, 2200, 400, NULL, NULL, NULL, NULL, NULL,
 2000, 180, 1, '含五花肉，口感丰富', 3, 35, 167, 54, 1, 0, 0, 1, 1, 4.20, 15, 58, 4.20, 'system', 'system', 1),
(7, 1, 2, 1, NULL, '番茄炒蛋', NULL,
 JSON_ARRAY(@img4), '家常番茄炒蛋，酸甜开胃',
 600, 120, 900, 200, 1200, 280, NULL, NULL, NULL, NULL, NULL,
 1000, 90, 0, '少油少盐，儿童友好', 3, 60, 210, 78, 3, 0, 1, 2, 1, 4.70, 28, 112, 4.70, 'system', 'system', 1),
(8, 1, 2, 1, NULL, '青椒肉丝', NULL,
 JSON_ARRAY(@img4), '青椒爽脆，肉丝嫩滑',
 800, 150, 1200, 250, 1500, 350, NULL, NULL, NULL, NULL, NULL,
 1400, 110, 1, '微辣', 3, 40, 156, 61, 1, 0, 0, 3, 1, 4.10, 14, 42, 4.10, 'system', 'system', 1),
(9, 1, 2, 1, NULL, '干煸四季豆', NULL,
 JSON_ARRAY(@img3), '干香四季豆，配米饭绝佳',
 700, 140, 1100, 240, 1400, 320, NULL, NULL, NULL, NULL, NULL,
 1300, 100, 0, '素食推荐', 3, 35, 124, 43, 1, 0, 0, 4, 1, 4.00, 11, 38, 4.00, 'system', 'system', 1),
-- 饮品（product_type=2）
(10, 1, 3, 2, 1, '可口可乐', '可口可乐',
 JSON_ARRAY(@img3), '经典可乐，冰爽解腻',
 NULL, NULL, NULL, NULL, NULL, NULL, 350, '330ml*24', 350, '330ml*24', JSON_ARRAY('330ml*24', '500ml*24'),
 350, NULL, NULL, '冷藏更佳', 3, 200, 520, 186, 1, 0, 0, 1, 1, 4.80, 45, 210, 4.80, 'system', 'system', 1),
(11, 1, 3, 2, 2, '雪碧', '雪碧',
 JSON_ARRAY(@img3), '柠檬味汽水，清爽解渴',
 NULL, NULL, NULL, NULL, NULL, NULL, 350, '330ml*24', 350, '330ml*24', JSON_ARRAY('330ml*24', '500ml*24'),
 350, NULL, NULL, '冷藏更佳', 3, 180, 468, 162, 1, 0, 0, 2, 1, 4.70, 38, 185, 4.70, 'system', 'system', 1),
(12, 1, 3, 2, 3, '怡宝矿泉水', '怡宝',
 JSON_ARRAY(@img3), '天然矿泉水，健康之选',
 NULL, NULL, NULL, NULL, NULL, NULL, 200, '550ml*24', 200, '550ml*24', JSON_ARRAY('350ml*24', '550ml*24'),
 200, NULL, NULL, '常温/冷藏均可', 3, 300, 680, 245, 1, 0, 0, 3, 1, 4.90, 52, 268, 4.90, 'system', 'system', 1),
(13, 1, 3, 2, 4, '红牛', '红牛',
 JSON_ARRAY(@img3), '功能饮料，补充能量',
 NULL, NULL, NULL, NULL, NULL, NULL, 600, '250ml*24', 600, '250ml*24', JSON_ARRAY('250ml*24'),
 600, NULL, NULL, '不宜过量饮用', 3, 80, 156, 58, 1, 0, 0, 4, 1, 4.60, 22, 95, 4.60, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE
  name = VALUES(name), status = 1, category = VALUES(category),
  is_recommend = VALUES(is_recommend), is_selected = VALUES(is_selected),
  merchant_cuisine_id = VALUES(merchant_cuisine_id), product_type = VALUES(product_type);

-- -----------------------------------------------------------------------------
-- 7. 商家展示图
-- -----------------------------------------------------------------------------
INSERT INTO takeout_merchant_display_image (id, merchant_id, image_url, image_type, description, sort_order, status, creator, updater, tenant_id) VALUES
(1, 1, @img1, 2, '店铺环境展示', 1, 1, 'system', 'system', 1),
(2, 1, @img2, 3, '招牌菜品展示', 2, 1, 'system', 'system', 1),
(3, 1, @img4, 3, '后厨明档展示', 3, 1, 'system', 'system', 1),
(4, 1, @img5, 2, '取餐点实景', 4, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE status = 1, image_url = VALUES(image_url);

-- -----------------------------------------------------------------------------
-- 7b. 每日食材展示（首页仅展示今日创建记录）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_ingredient (id, merchant_id, image_url, description, photo_date, status, sort_order, creator, updater, tenant_id) VALUES
(1, 1, @img2, '今日新鲜时蔬', CURDATE(), 1, 1, 'system', 'system', 1),
(2, 1, @img1, '精选肉类食材', CURDATE(), 1, 2, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE image_url = VALUES(image_url), description = VALUES(description), photo_date = VALUES(photo_date), status = 1;

-- -----------------------------------------------------------------------------
-- 8. 店铺配置（轮播 / 文案）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_config (merchant_id, config_key, config_value, type, status, creator, updater, tenant_id) VALUES
(1, 'carousel',
 CONCAT('[',
   '{"title":"开业大酬宾","img":"', @img1, '","link":"/pages/main/menu","sort":1},',
   '{"title":"新品上市","img":"', @img2, '","link":"/pages/main/menu","sort":2},',
   '{"title":"周末特惠","img":"', @img5, '","link":"/pages/main/menu","sort":3},',
   '{"title":"清凉一夏","img":"', @img3, '","link":"/pages/main/menu","sort":4}',
 ']'),
 99, 1, 'system', 'system', 1),
(1, 'about_us',
 '欢迎使用川香美食外卖服务！\n\n我们致力于为您提供新鲜、美味的餐饮体验。\n\n午餐：11:40-12:30\n晚餐：17:50-18:20\n\n联系电话：0755-12345678',
 1, 1, 'system', 'system', 1),
(1, 'privacy',
 '隐私保护协议\n\n1. 我们仅收集为您提供服务所必需的信息。\n2. 您的个人信息仅用于订单处理与客户支持。\n3. 我们采取适当措施保护您的个人信息安全。',
 2, 1, 'system', 'system', 1),
(1, 'ordering_tips',
 '点餐须知\n\n1. 请至少提前2小时预订。\n2. 午餐取餐：11:40-12:30；晚餐取餐：17:50-18:20。\n3. 请按时到指定取餐点领取餐品。',
 3, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE config_value = VALUES(config_value), status = 1, update_time = NOW();

-- App 首页轮播（每行一条，HomeController 按 sort_order 取 url）
INSERT INTO takeout_homepage_config (id, merchant_id, config_type, config_data, sort_order, status, creator, updater, tenant_id) VALUES
(1, 1, 1, JSON_OBJECT('url', @img1, 'title', '开业大酬宾'), 1, 1, 'system', 'system', 1),
(2, 1, 1, JSON_OBJECT('url', @img2, 'title', '新品上市'), 2, 1, 'system', 'system', 1),
(3, 1, 1, JSON_OBJECT('url', @img5, 'title', '周末特惠'), 3, 1, 'system', 'system', 1),
(4, 1, 1, JSON_OBJECT('url', @img3, 'title', '清凉饮品'), 4, 1, 'system', 'system', 1),
(5, 1, 2, JSON_OBJECT('cuisineId', 1, 'name', '川菜', 'img', @img1), 1, 1, 'system', 'system', 1),
(6, 1, 2, JSON_OBJECT('cuisineId', 4, 'name', '家常菜', 'img', @img4), 2, 1, 'system', 'system', 1),
(7, 1, 2, JSON_OBJECT('cuisineId', 5, 'name', '饮品', 'img', @img3), 3, 1, 'system', 'system', 1),
(8, 1, 3, JSON_OBJECT('dishId', 1, 'name', '麻婆豆腐', 'img', @img1), 1, 1, 'system', 'system', 1),
(9, 1, 3, JSON_OBJECT('dishId', 2, 'name', '宫保鸡丁', 'img', @img2), 2, 1, 'system', 'system', 1),
(10, 1, 3, JSON_OBJECT('dishId', 7, 'name', '番茄炒蛋', 'img', @img4), 3, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE config_data = VALUES(config_data), status = 1, sort_order = VALUES(sort_order);

-- -----------------------------------------------------------------------------
-- 9. 接单规则 + 特殊日期覆盖
-- -----------------------------------------------------------------------------
INSERT INTO takeout_merchant_schedule (
  merchant_id, meal_type, order_before_days, start_time, end_time, open_hours, max_orders, status, creator, updater, tenant_id
) VALUES
(1, 1, 2, '09:00:00', '11:30:00', '11:40:00', 200, 1, 'system', 'system', 1),
(1, 2, 2, '14:00:00', '17:30:00', '17:50:00', 200, 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE order_before_days = VALUES(order_before_days), start_time = VALUES(start_time), end_time = VALUES(end_time), status = 1;

INSERT INTO takeout_merchant_schedule_override (
  merchant_id, rule_date, meal_type, order_before_days, start_time, end_time, open_hours, max_orders, status, creator, updater, tenant_id
) VALUES
(1, DATE_ADD(CURDATE(), INTERVAL 1 DAY), 1, 2, '10:00:00', '10:30:00', '11:40:00', 2, 1, 'system', 'system', 1),
(1, DATE_ADD(CURDATE(), INTERVAL 2 DAY), 1, 2, '09:00:00', '11:30:00', '11:40:00', 0, 0, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE start_time = VALUES(start_time), end_time = VALUES(end_time), max_orders = VALUES(max_orders), status = VALUES(status);

-- -----------------------------------------------------------------------------
-- 10. 周菜谱（day_of_week: 0=周一 … 5=周六）
-- -----------------------------------------------------------------------------
INSERT INTO takeout_week_menu (id, merchant_id, day_of_week, menu_list, status, creator, updater, tenant_id) VALUES
(1, 1, 0, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 4), JSON_OBJECT('dishId', 10)), 1, 'system', 'system', 1),
(2, 1, 1, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 5), JSON_OBJECT('dishId', 7), JSON_OBJECT('dishId', 11)), 1, 'system', 'system', 1),
(3, 1, 2, JSON_ARRAY(JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 3), JSON_OBJECT('dishId', 8), JSON_OBJECT('dishId', 12)), 1, 'system', 'system', 1),
(4, 1, 3, JSON_ARRAY(JSON_OBJECT('dishId', 4), JSON_OBJECT('dishId', 6), JSON_OBJECT('dishId', 9), JSON_OBJECT('dishId', 10)), 1, 'system', 'system', 1),
(5, 1, 4, JSON_ARRAY(JSON_OBJECT('dishId', 1), JSON_OBJECT('dishId', 2), JSON_OBJECT('dishId', 3), JSON_OBJECT('dishId', 4), JSON_OBJECT('dishId', 5), JSON_OBJECT('dishId', 10), JSON_OBJECT('dishId', 11)), 1, 'system', 'system', 1),
(6, 1, 5, JSON_ARRAY(JSON_OBJECT('dishId', 7), JSON_OBJECT('dishId', 8), JSON_OBJECT('dishId', 9), JSON_OBJECT('dishId', 11), JSON_OBJECT('dishId', 12), JSON_OBJECT('dishId', 13)), 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE menu_list = VALUES(menu_list), status = 1;

-- -----------------------------------------------------------------------------
-- 11. 优惠券 + 抽奖
-- -----------------------------------------------------------------------------
INSERT INTO takeout_coupon_template (
  id, merchant_id, name, description, type, value, min_amount, valid_days,
  total_count, max_receive_count, applicable_scope, start_time, end_time, status, creator, updater, tenant_id
) VALUES
(1, 1, '新用户立减5元', '新用户专享，满30元可用', 2, 500, 3000, 30, 1000, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 30 DAY), 1, 'system', 'system', 1),
(2, 1, '满50减10', '全场通用，满50元减10元', 2, 1000, 5000, 15, 500, 2, 1, NOW(), DATE_ADD(NOW(), INTERVAL 15 DAY), 1, 'system', 'system', 1),
(3, 1, '8.5折优惠券', '最高优惠20元', 1, 85, 2000, 7, 200, 1, 1, NOW(), DATE_ADD(NOW(), INTERVAL 7 DAY), 1, 'system', 'system', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), status = 1;

INSERT INTO takeout_lottery_activity (
  id, merchant_id, title, description, start_time, end_time, prize_config,
  daily_free_count, ad_reward_count, status, creator, updater, tenant_id
) VALUES (
  1, 1, '幸运大转盘', '每日免费抽奖，奖品自动发放至卡券包/积分账户',
  DATE_SUB(NOW(), INTERVAL 1 DAY), DATE_ADD(NOW(), INTERVAL 90 DAY),
  JSON_ARRAY(
    JSON_OBJECT('prizeType', 'COUPON', 'prizeName', '新用户立减5元', 'prizeValue', 500, 'couponTemplateId', 1, 'probability', 150, 'stock', -1, 'status', 1),
    JSON_OBJECT('prizeType', 'COUPON', 'prizeName', '满50减10', 'prizeValue', 1000, 'couponTemplateId', 2, 'probability', 100, 'stock', -1, 'status', 1),
    JSON_OBJECT('prizeType', 'POINTS', 'prizeName', '50积分', 'prizeValue', 50, 'probability', 200, 'stock', -1, 'status', 1),
    JSON_OBJECT('prizeType', 'POINTS', 'prizeName', '20积分', 'prizeValue', 20, 'probability', 250, 'stock', -1, 'status', 1),
    JSON_OBJECT('prizeType', 'NONE', 'prizeName', '谢谢参与', 'prizeValue', 0, 'probability', 300, 'stock', -1, 'status', 1)
  ), 1, 1, 1, 'system', 'system', 1
) ON DUPLICATE KEY UPDATE prize_config = VALUES(prize_config), status = 1,
  start_time = DATE_SUB(NOW(), INTERVAL 1 DAY), end_time = DATE_ADD(NOW(), INTERVAL 90 DAY);

-- -----------------------------------------------------------------------------
-- 12. 今日库存（午餐+晚餐，全取餐点共享）
-- -----------------------------------------------------------------------------
-- 清理重复库存（MySQL UNIQUE 对 NULL 不生效，多次执行脚本可能产生重复行）
DELETE t1 FROM takeout_dish_inventory t1
INNER JOIN takeout_dish_inventory t2
  ON t1.merchant_id = t2.merchant_id
 AND t1.dish_id = t2.dish_id
 AND t1.inventory_date = t2.inventory_date
 AND t1.time_slot = t2.time_slot
 AND t1.deleted = t2.deleted
 AND t1.delivery_point_id <=> t2.delivery_point_id
 AND t1.id > t2.id;

INSERT INTO takeout_dish_inventory (
  merchant_id, dish_id, delivery_point_id, inventory_date, time_slot,
  total_stock, remaining_stock, reserved_stock, creator, updater, tenant_id
)
SELECT 1, d.id, NULL, CURDATE(), slot.time_slot, d.daily_stock, d.daily_stock, 0, 'system', 'system', 1
FROM takeout_dish d
CROSS JOIN (SELECT 1 AS time_slot UNION ALL SELECT 2) slot
WHERE d.merchant_id = 1 AND d.deleted = 0 AND d.status = 1
ON DUPLICATE KEY UPDATE
  remaining_stock = VALUES(remaining_stock),
  total_stock = VALUES(total_stock);

-- =============================================================================
-- 验证
-- =============================================================================
SELECT 'merchant' AS chk, id, name, business_status FROM takeout_merchant WHERE id = 1;
SELECT 'cuisines' AS chk, COUNT(*) AS cnt FROM takeout_merchant_cuisine WHERE merchant_id = 1 AND deleted = 0;
SELECT 'dishes' AS chk, COUNT(*) AS cnt FROM takeout_dish WHERE merchant_id = 1 AND deleted = 0 AND status = 1;
SELECT 'dishes_by_cuisine' AS chk, merchant_cuisine_id, COUNT(*) AS cnt FROM takeout_dish WHERE merchant_id = 1 AND deleted = 0 AND status = 1 GROUP BY merchant_cuisine_id;
SELECT 'recommended' AS chk, COUNT(*) AS cnt FROM takeout_dish WHERE merchant_id = 1 AND deleted = 0 AND status = 1 AND category IN (2, 3);
SELECT 'carousel' AS chk, COUNT(*) AS cnt FROM takeout_homepage_config WHERE merchant_id = 1 AND config_type = 1 AND status = 1;
SELECT 'inventory_today' AS chk, COUNT(*) AS cnt FROM takeout_dish_inventory WHERE merchant_id = 1 AND inventory_date = CURDATE();
SELECT 'delivery_point' AS chk, id, point_name FROM takeout_delivery_point WHERE merchant_id = 1;
SELECT 'lottery' AS chk, id, title, status FROM takeout_lottery_activity WHERE merchant_id = 1;
SELECT 'week_menu' AS chk, COUNT(*) AS cnt FROM takeout_week_menu WHERE merchant_id = 1;
