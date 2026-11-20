-- ============================================================
-- 首单签到规则槽位增加抵扣券比例（与补贴比例一样按体验次数配置）
-- 日期：2026-08-21
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260821_first_sign_rule_voucher_ratio_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @col_exists := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_product_first_sign_rule'
      AND COLUMN_NAME = 'voucher_ratio'
);
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_product_first_sign_rule` ADD COLUMN `voucher_ratio` int DEFAULT NULL COMMENT ''抵扣券比例%'' AFTER `subsidy_ratio`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `shop_product_first_sign_rule` r
INNER JOIN `shop_product` p ON p.`id` = r.`product_id`
SET r.`voucher_ratio` = p.`voucher_ratio`
WHERE r.`voucher_ratio` IS NULL
  AND IFNULL(r.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE';
