-- Phase4: 秒杀限购（user_id + 索引，幂等）
SET @db = DATABASE();
SET @col_exists := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_seckill_order' AND COLUMN_NAME = 'user_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `marketing_seckill_order` ADD COLUMN `user_id` varchar(20) DEFAULT NULL COMMENT ''买家用户ID'' AFTER `order_id`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx1 := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_seckill_order' AND INDEX_NAME = 'idx_seckill_order_user_activity');
SET @sql2 = IF(@idx1 = 0,
    'ALTER TABLE `marketing_seckill_order` ADD KEY `idx_seckill_order_user_activity` (`user_id`, `activity_id`, `stock_restored`)',
    'SELECT 1');
PREPARE stmt2 FROM @sql2;
EXECUTE stmt2;
DEALLOCATE PREPARE stmt2;

SET @idx2 := (SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'marketing_seckill_order' AND INDEX_NAME = 'idx_seckill_order_user_product');
SET @sql3 = IF(@idx2 = 0,
    'ALTER TABLE `marketing_seckill_order` ADD KEY `idx_seckill_order_user_product` (`user_id`, `seckill_product_id`, `stock_restored`)',
    'SELECT 1');
PREPARE stmt3 FROM @sql3;
EXECUTE stmt3;
DEALLOCATE PREPARE stmt3;
