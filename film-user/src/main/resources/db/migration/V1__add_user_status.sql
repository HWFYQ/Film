-- 添加用户状态字段（如果不存在）
-- 状态值: 0=异常, 1=在线, 2=离线, 3=注销

ALTER TABLE users ADD COLUMN user_status INT DEFAULT 1 AFTER avatar;

-- 更新现有用户状态（确保现有数据有默认值）
UPDATE users SET user_status = 1 WHERE user_status IS NULL;

