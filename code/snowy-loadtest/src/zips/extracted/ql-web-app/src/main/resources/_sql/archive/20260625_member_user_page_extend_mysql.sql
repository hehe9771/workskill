-- ============================================================
-- 会员列表页：扩展 member_user_ext 字段
-- ============================================================

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'merge_user_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_ext` ADD COLUMN `merge_user_id` varchar(20) DEFAULT NULL COMMENT ''合并用户ID'' AFTER `grade_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'remark');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_ext` ADD COLUMN `remark` varchar(500) DEFAULT NULL COMMENT ''备注'' AFTER `merge_user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'special_identity');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_ext` ADD COLUMN `special_identity` varchar(32) DEFAULT NULL COMMENT ''会员特殊身份'' AFTER `remark`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_ext' AND COLUMN_NAME = 'identity_tag');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_ext` ADD COLUMN `identity_tag` varchar(32) DEFAULT NULL COMMENT ''身份标签'' AFTER `special_identity`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
