-- 抽奖活动奖项补齐（与前端转盘顺序一致，概率单位：千分比）
-- 目标库：db-yudao-cloud
UPDATE takeout_lottery_activity
SET prize_config = '[
  {"prizeId":1,"prizeName":"12元现金卷","prizeType":"CASH","prizeValue":1200,"probability":5,"stock":-1,"status":1},
  {"prizeId":2,"prizeName":"9.5折卷","prizeType":"COUPON","prizeValue":95,"probability":60,"stock":-1,"status":1},
  {"prizeId":3,"prizeName":"9折卷","prizeType":"COUPON","prizeValue":90,"probability":40,"stock":-1,"status":1},
  {"prizeId":8,"prizeName":"8.5折卷","prizeType":"COUPON","prizeValue":85,"probability":20,"stock":-1,"status":1},
  {"prizeId":0,"prizeName":"开始","prizeType":"START","prizeValue":0,"probability":0,"stock":-1,"status":1},
  {"prizeId":4,"prizeName":"随机小礼品","prizeType":"GIFT","prizeValue":0,"probability":50,"stock":-1,"status":1},
  {"prizeId":7,"prizeName":"1积分","prizeType":"POINTS","prizeValue":1,"probability":300,"stock":-1,"status":1},
  {"prizeId":6,"prizeName":"再来一次","prizeType":"AGAIN","prizeValue":0,"probability":50,"stock":-1,"status":1},
  {"prizeId":5,"prizeName":"谢谢参与","prizeType":"NONE","prizeValue":0,"probability":475,"stock":-1,"status":1}
]'
WHERE id = 1 AND deleted = 0;
