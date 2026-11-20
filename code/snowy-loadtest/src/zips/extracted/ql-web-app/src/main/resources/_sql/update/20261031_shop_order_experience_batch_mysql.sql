-- 体验单拆分为独立订单：每张订单绑定一个体验序号，同一次结算的订单共用一个批次号。
-- experience_seq 为空表示不是按单拆分的体验订单。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'experience_seq'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `experience_seq` int NULL COMMENT ''本单占用的体验序号，空表示非体验拆分单'' AFTER `pay_scene`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'experience_batch_no'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `experience_batch_no` varchar(64) NULL COMMENT ''体验批次号，一次结算拆出的多张订单共用'' AFTER `experience_seq`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 批次号查整批订单，合并支付回调和售后都走这条索引
SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_experience_batch'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_experience_batch` (`experience_batch_no`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
