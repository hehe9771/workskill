-- 商品表新增: 是否参与分佣 Y/N
-- 日期: 2026-07-04
-- 说明: 允许商品选择不参与分佣，不参与时跳过分配规则校验和佣金计算
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db = DATABASE();

-- 1. shop_product 新增 participate_commission
SELECT COUNT(*) INTO @c FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'participate_commission';
SET @sql = IF(@c = 0,
  "ALTER TABLE `shop_product` ADD COLUMN `participate_commission` varchar(8) DEFAULT 'Y' COMMENT '是否参与分佣 Y/N' AFTER `default_alloc_rule_id`",
  'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SELECT '[OK] 20260704_shop_product_participate_commission_mysql.sql executed' AS result;
