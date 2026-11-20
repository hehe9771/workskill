-- 会员黑名单：禁用登录、提现、转赠开关（幂等）
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'disabled');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `disabled` char(1) DEFAULT ''N'' COMMENT ''是否禁用登录 Y/N'' AFTER `can_points_exchange`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'can_withdraw');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `can_withdraw` char(1) DEFAULT ''N'' COMMENT ''是否能提现 Y/N'' AFTER `disabled`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'can_transfer');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `can_transfer` char(1) DEFAULT ''N'' COMMENT ''是否能转赠 Y/N'' AFTER `can_withdraw`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
