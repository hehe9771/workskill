-- P0 热点表复合索引（幂等）
-- 设计：docs/superpowers/specs/2026-07-21-db-p0-optimization-design.md

-- shop_order
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_user_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_user_ctime` (`user_id`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_user_status_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_user_status_ctime` (`user_id`, `order_status`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_status_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_status_ctime` (`order_status`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_pay_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_pay_ctime` (`pay_status`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_pay_trade_no');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_pay_trade_no` (`pay_trade_no`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- shop_order_product
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_product' AND INDEX_NAME = 'idx_order_product_pid_oid');
SET @sql = IF(@idx = 0, 'ALTER TABLE `shop_order_product` ADD INDEX `idx_order_product_pid_oid` (`product_id`, `order_id`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- member_balance_log
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_log' AND INDEX_NAME = 'idx_mbl_user_scene_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_user_scene_ctime` (`user_id`, `scene`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_log' AND INDEX_NAME = 'idx_mbl_scene_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `member_balance_log` ADD INDEX `idx_mbl_scene_ctime` (`scene`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- CLIENT_USER
-- 判断放宽到同义索引：idx_client_user_create_time 由后续迁移建出，列同为 (CREATE_TIME)，
-- 只按索引名判断会在 200 万行的表上重复建一个等价索引。
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CLIENT_USER' AND INDEX_NAME IN ('idx_client_user_ctime', 'idx_client_user_create_time'));
SET @sql = IF(@idx = 0, 'ALTER TABLE `CLIENT_USER` ADD INDEX `idx_client_user_ctime` (`CREATE_TIME`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'CLIENT_USER' AND INDEX_NAME = 'idx_client_user_phone');
SET @sql = IF(@idx = 0, 'ALTER TABLE `CLIENT_USER` ADD INDEX `idx_client_user_phone` (`PHONE`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- finance_role_flow
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_role_flow' AND INDEX_NAME = 'idx_frf_role_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `finance_role_flow` ADD INDEX `idx_frf_role_ctime` (`role_id`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_role_flow' AND INDEX_NAME = 'idx_frf_role_scene_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `finance_role_flow` ADD INDEX `idx_frf_role_scene_ctime` (`role_id`, `scene`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- supplier_capital_log
SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'supplier_capital_log' AND INDEX_NAME = 'idx_scl_supplier_type_ctime');
SET @sql = IF(@idx = 0, 'ALTER TABLE `supplier_capital_log` ADD INDEX `idx_scl_supplier_type_ctime` (`supplier_id`, `flow_type`, `create_time`), ALGORITHM=INPLACE, LOCK=NONE', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

