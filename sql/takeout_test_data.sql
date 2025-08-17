-- ===========================
-- 外卖系统测试数据脚本
-- ===========================

-- 1. 清理已有测试数据（可选）
-- DELETE FROM takeout_order WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_dish WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_delivery_point WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_merchant_cuisine WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_homepage_config WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_merchant_announcement WHERE merchant_id IN (1, 2, 3);
-- DELETE FROM takeout_category WHERE id IN (1, 2, 3, 4, 5);
-- DELETE FROM takeout_merchant WHERE id IN (1, 2, 3);

-- ===========================
-- 1. 商家基础数据
-- ===========================
INSERT INTO takeout_merchant (
    id, name, license_url, province, city, district, address_detail,
    latitude, longitude, contact_phone, business_status, 
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
(1, '川香美食', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 
 '广东省', '深圳市', '南山区', '科技园南区深南大道9988号', 
 22.5362, 113.9401, '0755-12345678', 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, '粤味轩', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg',
 '广东省', '深圳市', '福田区', '福田中心区益田路1001号', 
 22.5423, 114.0578, '0755-87654321', 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(3, '湘味园', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg',
 '广东省', '深圳市', '罗湖区', '东门老街3008号', 
 22.5569, 114.1233, '0755-11223344', 1,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 2. 菜系分类数据
-- ===========================
INSERT INTO takeout_category (
    id, name, image_url, description, status, sort, popular,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
(1, '川菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 
 '麻辣鲜香的川菜，包含各种经典川菜', 1, 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, '粤菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg',
 '精致清淡的粤菜，注重食材本味', 1, 2, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(3, '湘菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg',
 '香辣浓郁的湘菜，口味重浓', 1, 3, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(4, '家常菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg',
 '经典家常菜系，温馨美味', 1, 4, 0,
 'system', NOW(), 'system', NOW(), 0, 1),

(5, '饮品', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg',
 '各类饮品，清爽解腻', 1, 5, 0,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 3. 商家菜系关联数据
-- ===========================
INSERT INTO takeout_merchant_cuisine (
    id, merchant_id, cuisine_id, name, cover_image, sort_order, status,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
-- 川香美食的菜系
(1, 1, 1, '经典川菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),
(2, 1, 4, '家常小炒', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg', 2, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 粤味轩的菜系
(3, 2, 2, '正宗粤菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),
(4, 2, 5, '港式茶点', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg', 2, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 湘味园的菜系
(5, 3, 3, '正宗湘菜', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 4. 商家公告数据
-- ===========================
INSERT INTO takeout_merchant_announcement (
    id, merchant_id, title, content, image_url, status, sort_order,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
(1, 1, '开业大酬宾', '川香美食隆重开业！即日起全场8.8折，欢迎新老客户光临！', 
 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, 1, '新品上市', '本店新推出麻婆豆腐、宫保鸡丁等经典川菜，口味正宗，欢迎品尝！', 
 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg', 1, 2,
 'system', NOW(), 'system', NOW(), 0, 1),

(3, 2, '粤味轩招牌菜', '本店招牌白切鸡、蒸排骨现已上线，传承正宗粤菜工艺，味道一绝！', 
 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(4, 3, '湘菜特色推荐', '毛血旺、口水鸡等湘菜特色菜品火热供应中，香辣过瘾！', 
 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 5. 首页配置数据
-- ===========================
INSERT INTO takeout_homepage_config (
    id, merchant_id, config_type, config_data, sort_order, status,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
-- 轮播图配置
(1, 1, 1, JSON_OBJECT(
    'images', JSON_ARRAY(
        JSON_OBJECT('url', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 'title', '川香美食开业大酬宾'),
        JSON_OBJECT('url', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg', 'title', '新品上市')
    )
), 1, 1, 'system', NOW(), 'system', NOW(), 0, 1),

(2, 2, 1, JSON_OBJECT(
    'images', JSON_ARRAY(
        JSON_OBJECT('url', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg', 'title', '粤味轩招牌菜'),
        JSON_OBJECT('url', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg', 'title', '港式茶点')
    )
), 1, 1, 'system', NOW(), 'system', NOW(), 0, 1),

(3, 3, 1, JSON_OBJECT(
    'images', JSON_ARRAY(
        JSON_OBJECT('url', 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg', 'title', '湘菜特色推荐')
    )
), 1, 1, 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 6. 取餐点数据
-- ===========================
INSERT INTO takeout_delivery_point (
    id, merchant_id, point_name, province, city, district, address_detail, 
    scene_images, latitude, longitude, open_hours, contact_phone, status, sort_order,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
(1, 1, '川香美食南山店取餐点', '广东省', '深圳市', '南山区', '科技园南区深南大道9988号1楼',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg'),
 22.5362, 113.9401, '11:00-13:30,17:00-20:30', '0755-12345678', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, 2, '粤味轩福田店取餐点', '广东省', '深圳市', '福田区', '福田中心区益田路1001号2楼',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg'),
 22.5423, 114.0578, '10:30-14:00,17:30-21:00', '0755-87654321', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(3, 3, '湘味园罗湖店取餐点', '广东省', '深圳市', '罗湖区', '东门老街3008号1楼',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg'),
 22.5569, 114.1233, '11:30-14:30,17:00-21:30', '0755-11223344', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 7. 菜品数据
-- ===========================
INSERT INTO takeout_dish (
    id, merchant_id, merchant_cuisine_id, name, cover_images, description,
    frame_price, frame_portion, small_portion_price, small_portion,
    standard_price, standard_portion, discount_price, heat_per_100g,
    tips, sales_cycle, daily_stock, cumulative_sales, monthly_sales,
    category, status, rating, rating_count, like_count, dislike_count, average_rating,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
-- 川香美食的菜品
(1, 1, 1, '麻婆豆腐', 
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg'),
 '正宗川味麻婆豆腐，麻辣鲜香，豆腐嫩滑', 
 800, 150, 1200, 250, 1500, 350, 1200, 120,
 '微辣可调，老少皆宜', 3, 50, 256, 89, 2, 1, 4.5, 23, 45, 3, 4.50,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, 1, 1, '宫保鸡丁',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg'),
 '经典川菜宫保鸡丁，鸡肉嫩滑，花生脆香',
 1000, 180, 1600, 280, 2000, 380, 1800, 150,
 '含花生，过敏者慎用', 3, 40, 189, 67, 2, 1, 4.3, 18, 32, 5, 4.30,
 'system', NOW(), 'system', NOW(), 0, 1),

(3, 1, 2, '家常回锅肉',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg'),
 '家常风味回锅肉，肥瘦相间，香辣下饭',
 1200, 200, 1800, 300, 2200, 400, 2000, 180,
 '含五花肉，口感丰富', 3, 35, 167, 54, 1, 1, 4.2, 15, 28, 4, 4.20,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 粤味轩的菜品
(4, 2, 3, '白切鸡',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg'),
 '正宗广式白切鸡，鸡肉鲜嫩，蘸料香浓',
 1500, 250, 2500, 400, 3500, 600, 3200, 140,
 '选用土鸡，营养丰富', 3, 30, 234, 76, 2, 1, 4.6, 31, 52, 2, 4.60,
 'system', NOW(), 'system', NOW(), 0, 1),

(5, 2, 3, '蒜蓉排骨',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg'),
 '港式茶点经典蒜蓉排骨，蒜香浓郁，排骨软糯',
 1800, 200, 2800, 320, 3800, 450, 3500, 160,
 '蒸制工艺，原汁原味', 1, 25, 145, 48, 2, 1, 4.4, 20, 35, 3, 4.40,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 湘味园的菜品
(6, 3, 5, '毛血旺',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg'),
 '正宗重庆毛血旺，麻辣鲜香，料足味浓',
 2000, 300, 2800, 450, 3500, 600, 3200, 200,
 '重辣，不能吃辣者慎点', 2, 20, 198, 65, 3, 1, 4.7, 28, 48, 1, 4.70,
 'system', NOW(), 'system', NOW(), 0, 1),

(7, 3, 5, '口水鸡',
 JSON_ARRAY('http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg'),
 '四川口水鸡，鸡肉嫩滑，调料丰富开胃',
 1600, 220, 2400, 350, 3000, 480, 2700, 130,
 '微辣开胃，适合大众', 3, 45, 176, 58, 2, 1, 4.3, 19, 38, 6, 4.30,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 8. 商家展示图片数据
-- ===========================
INSERT INTO takeout_merchant_display_image (
    id, merchant_id, image_url, image_type, description, sort_order, status,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
-- 川香美食展示图片
(1, 1, 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/10d276c253570678361612b74e145d9d591b1a0c1072b0b4b2d05314c67d720a.jpg', 2, '店铺环境展示', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),
(2, 1, 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/3252933537744e02ccc35812fca37f0f411233e5dda25d17be908856eb95e2f9.jpg', 3, '招牌菜品展示', 2, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 粤味轩展示图片
(3, 2, 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/07d6e6a0f1f7dc959449aef9655953335148d455e7f428a84e0169b3b6172a8d.jpg', 2, '粤式装修风格', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1),
(4, 2, 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/93ebfc641a33baaa20edb263a318f10a724fc19cf6aa85e51ab5e779e41b6e9a.jpg', 3, '港式茶点', 2, 1,
 'system', NOW(), 'system', NOW(), 0, 1),

-- 湘味园展示图片
(5, 3, 'http://lengjiaotec.oss-cn-shenzhen.aliyuncs.com/7579a198a99ba57551ae100a638453854b06d455389cef856c85aedc86859e58.jpg', 2, '湘菜特色环境', 1, 1,
 'system', NOW(), 'system', NOW(), 0, 1);

-- ===========================
-- 9. 示例订单数据
-- ===========================
INSERT INTO takeout_order (
    id, order_no, merchant_id, user_id, delivery_point_id, meal_type, expected_date,
    items, original_amount, discount_amount, total_amount, notes, status,
    creator, create_time, updater, update_time, deleted, tenant_id
) VALUES
(1, 'TO202508170001', 1, 104, 1, 1, CURDATE(),
 JSON_ARRAY(
     JSON_OBJECT('dishId', 1, 'dishName', '麻婆豆腐', 'quantity', 1, 'price', 1500, 'specification', '标准份'),
     JSON_OBJECT('dishId', 2, 'dishName', '宫保鸡丁', 'quantity', 1, 'price', 2000, 'specification', '标准份')
 ),
 3500, 500, 3000, '少辣一点，谢谢！', 1,
 'system', NOW(), 'system', NOW(), 0, 1),

(2, 'TO202508170002', 2, 105, 2, 1, CURDATE(),
 JSON_ARRAY(
     JSON_OBJECT('dishId', 4, 'dishName', '白切鸡', 'quantity', 1, 'price', 3500, 'specification', '标准份')
 ),
 3500, 0, 3500, '正常口味', 3,
 'system', NOW(), 'system', NOW(), 0, 1);

-- 提交数据
COMMIT;

-- ===========================
-- 验证数据插入情况
-- ===========================
SELECT '=== 商家数据 ===' AS info;
SELECT id, name, contact_phone, business_status FROM takeout_merchant WHERE id IN (1,2,3);

SELECT '=== 菜品数据 ===' AS info;  
SELECT id, merchant_id, name, standard_price, status FROM takeout_dish WHERE merchant_id IN (1,2,3);

SELECT '=== 公告数据 ===' AS info;
SELECT id, merchant_id, title, status FROM takeout_merchant_announcement WHERE merchant_id IN (1,2,3);

SELECT '=== 首页配置数据 ===' AS info;
SELECT id, merchant_id, config_type, status FROM takeout_homepage_config WHERE merchant_id IN (1,2,3);

SELECT '=== 插入完成！===' AS info;
