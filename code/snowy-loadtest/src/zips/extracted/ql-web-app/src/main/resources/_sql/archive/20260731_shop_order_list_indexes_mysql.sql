-- 订单管理列表：默认按 create_time 区间 + 倒序，补齐时间维索引
-- 同时补齐此前 P0 热索引（若已存在则跳过）
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260731_shop_order_list_indexes_mysql.sql

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_ctime');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_ctime` (`create_time`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_user_ctime');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_user_ctime` (`user_id`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_status_ctime');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_status_ctime` (`order_status`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_pay_ctime');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_pay_ctime` (`pay_status`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_local_order' AND INDEX_NAME = 'idx_dlo_order_ctime');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `delivery_local_order` ADD INDEX `idx_dlo_order_ctime` (`order_id`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE',
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
