-- ============================================================
-- 商品代付/代抽拆分：allow_proxy_pay + 订单代抽快照
-- 日期：2026-08-17
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260817_product_proxy_pay_lottery_split_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_proxy_pay'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_proxy_pay` varchar(1) NOT NULL DEFAULT ''N'' COMMENT ''允许代付Y/N'' AFTER `gift_station_quota`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `shop_product`
SET `allow_proxy_pay` = IF(
    CONCAT(',', UPPER(REPLACE(IFNULL(`banned_pay_methods`, ''), ' ', '')), ',') LIKE '%,PROXY_PAY,%',
    'N',
    'Y'
);

UPDATE `shop_product`
SET `banned_pay_methods` = NULLIF(TRIM(BOTH ',' FROM REPLACE(
    CONCAT(',', UPPER(REPLACE(IFNULL(`banned_pay_methods`, ''), ' ', '')), ','),
    ',PROXY_PAY,',
    ','
)), '')
WHERE CONCAT(',', UPPER(REPLACE(IFNULL(`banned_pay_methods`, ''), ' ', '')), ',') LIKE '%,PROXY_PAY,%';

UPDATE `shop_product`
SET `proxy_pay_lottery` = 'N'
WHERE `allow_proxy_pay` <> 'Y' AND UPPER(IFNULL(`proxy_pay_lottery`, 'N')) = 'Y';

ALTER TABLE `shop_product` MODIFY COLUMN `proxy_pay_lottery` varchar(1) NULL DEFAULT 'N' COMMENT '允许代抽Y/N';

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'proxy_pay_lottery'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `proxy_pay_lottery` varchar(1) NULL DEFAULT ''N'' COMMENT ''本单是否代抽快照Y/N'' AFTER `proxy_pay_token`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx = (SELECT COUNT(*) FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_proxy_payer_id');
SET @sql = IF(@idx = 0,
  'ALTER TABLE `shop_order` ADD INDEX `idx_shop_order_proxy_payer_id` (`proxy_payer_id`)',
  'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `shop_order` o
SET o.`proxy_pay_lottery` = 'Y'
WHERE o.`proxy_payer_id` IS NOT NULL
  AND o.`proxy_payer_id` <> ''
  AND EXISTS (
    SELECT 1 FROM `shop_order_product` op
    INNER JOIN `shop_product` p ON p.`id` = op.`product_id`
    WHERE op.`order_id` = o.`id`
      AND UPPER(IFNULL(p.`proxy_pay_lottery`, 'N')) = 'Y'
  );

UPDATE `shop_order`
SET `proxy_pay_lottery` = 'N'
WHERE `proxy_pay_lottery` IS NULL;
