-- 2025-05-20 添加午休时间字段
ALTER TABLE users ADD COLUMN rest_start_time TIME;
ALTER TABLE users ADD COLUMN rest_end_time TIME;

-- 可选：设置默认值（例如 12:00 到 13:00）
UPDATE users SET rest_start_time = '12:00:00', rest_end_time = '13:00:00' WHERE rest_start_time IS NULL;
