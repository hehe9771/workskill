-- 服务商个人申请身份证国徽面，与人像面分开保存。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'apply_id_card_back_image'),
    'SELECT 1',
    'ALTER TABLE `biz_role` ADD COLUMN `apply_id_card_back_image` varchar(512) NULL COMMENT ''身份证国徽面URL'' AFTER `apply_id_card_image`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
