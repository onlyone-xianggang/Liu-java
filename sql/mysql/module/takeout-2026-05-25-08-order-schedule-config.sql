-- 提前预订天数改为 2 天（takeout_merchant_schedule.order_before_days 可配置）
-- 执行前请确认 merchant_id=1

UPDATE takeout_merchant_schedule
SET order_before_days = 2, updater = 'system', update_time = NOW()
WHERE merchant_id = 1 AND deleted = 0;

UPDATE takeout_merchant_schedule_override
SET order_before_days = 2, updater = 'system', update_time = NOW()
WHERE merchant_id = 1 AND deleted = 0;

SELECT merchant_id, meal_type, order_before_days, start_time, end_time, open_hours, max_orders, status
FROM takeout_merchant_schedule
WHERE merchant_id = 1 AND deleted = 0;

SELECT merchant_id, rule_date, meal_type, order_before_days, start_time, end_time, max_orders, status
FROM takeout_merchant_schedule_override
WHERE merchant_id = 1 AND deleted = 0
ORDER BY rule_date;
