-- 阶段代付单独的允许代抽。与整单代付的 proxy_pay_lottery 分开。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'stage_pay_lottery'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `stage_pay_lottery` varchar(1) NULL DEFAULT ''N'' COMMENT ''阶段代付允许代抽Y/N'' AFTER `allow_stage_pay`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
