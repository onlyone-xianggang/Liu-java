-- 文件存储：COS/S3 公开访问 + 清理历史预签名 URL
-- 执行库：infra 所在库（常见 db-yudao-cloud）
--
-- 1) 主配置开启公开访问（否则 upload 会返回带 X-Amz-* 的临时链，86400s 后失效）
-- 2) 清理 infra_file / 业务表里已入库的签名 Query

-- 查看当前主存储器配置
SELECT id, name, storage, master, config
FROM infra_file_config
WHERE deleted = 0 AND master = b'1';

-- 将主配置 enablePublicAccess 设为 true（JSON 内替换）
UPDATE infra_file_config
SET config = JSON_SET(config, '$.enablePublicAccess', true),
    update_time = NOW()
WHERE deleted = 0
  AND master = b'1'
  AND storage = 20
  AND JSON_EXTRACT(config, '$.enablePublicAccess') = false;

-- 若主配置 JSON 无该字段则补上
UPDATE infra_file_config
SET config = JSON_SET(config, '$.enablePublicAccess', true),
    update_time = NOW()
WHERE deleted = 0
  AND master = b'1'
  AND storage = 20
  AND JSON_EXTRACT(config, '$.enablePublicAccess') IS NULL;

-- 清理文件表中的预签名参数
UPDATE infra_file
SET url = SUBSTRING_INDEX(url, '?', 1),
    update_time = NOW()
WHERE deleted = 0
  AND url LIKE '%?%';

-- 可选：业务库 takeout 中封面/轮播等若存了签名 URL，在业务库执行：
-- UPDATE takeout_dish SET cover_image = SUBSTRING_INDEX(cover_image,'?',1) WHERE cover_image LIKE '%?%';
-- （cover_images 为 JSON 时需按实际结构处理）
