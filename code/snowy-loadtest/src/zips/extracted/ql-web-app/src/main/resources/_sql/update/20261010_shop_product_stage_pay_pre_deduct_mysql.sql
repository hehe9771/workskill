-- 阶段付与代付分开；阶梯代付比例和支付方式；体验单前置抵扣账户。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_stage_pay'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_stage_pay` varchar(1) NULL DEFAULT ''N'' COMMENT ''允许阶段付Y/N'' AFTER `proxy_pay_roles`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'stage1_ratio'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `stage1_ratio` int NULL COMMENT ''第一阶段代付比例%'' AFTER `allow_stage_pay`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'stage1_pay_methods'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `stage1_pay_methods` varchar(255) NULL COMMENT ''第一阶段允许的支付方式，逗号分隔'' AFTER `stage1_ratio`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'stage2_ratio'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `stage2_ratio` int NULL COMMENT ''第二阶段代付比例%'' AFTER `stage1_pay_methods`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'stage2_pay_methods'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `stage2_pay_methods` varchar(255) NULL COMMENT ''第二阶段允许的支付方式，逗号分隔'' AFTER `stage2_ratio`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'pre_deduct_accounts'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `pre_deduct_accounts` varchar(128) NULL COMMENT ''前置抵扣账户，逗号分隔：SUBSIDY/VOUCHER/COUPON'' AFTER `first_cash_pay_ratio`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
