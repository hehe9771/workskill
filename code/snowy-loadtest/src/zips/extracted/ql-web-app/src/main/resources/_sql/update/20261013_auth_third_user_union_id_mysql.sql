-- 微信开放平台 unionid 单独成列，便于和历史用户对照。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'auth_third_user' AND COLUMN_NAME = 'UNION_ID'),
    'SELECT 1',
    'ALTER TABLE `auth_third_user` ADD COLUMN `UNION_ID` varchar(64) NULL COMMENT ''微信开放平台unionid'' AFTER `THIRD_ID`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'auth_third_user' AND INDEX_NAME = 'idx_auth_third_user_union_id'),
    'SELECT 1',
    'ALTER TABLE `auth_third_user` ADD INDEX `idx_auth_third_user_union_id` (`UNION_ID`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `auth_third_user`
SET `UNION_ID` = JSON_UNQUOTE(JSON_EXTRACT(`EXT_JSON`, '$.unionid'))
WHERE (`UNION_ID` IS NULL OR `UNION_ID` = '')
  AND `EXT_JSON` IS NOT NULL
  AND JSON_VALID(`EXT_JSON`)
  AND JSON_TYPE(JSON_EXTRACT(`EXT_JSON`, '$.unionid')) = 'STRING';
