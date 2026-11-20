-- 财务货币配置增加是否现金。已有货币默认否。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_currency_config' AND COLUMN_NAME = 'is_cash'),
    'SELECT 1',
    'ALTER TABLE `finance_currency_config` ADD COLUMN `is_cash` char(1) NOT NULL DEFAULT ''N'' COMMENT ''是否现金 Y/N'' AFTER `category`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
