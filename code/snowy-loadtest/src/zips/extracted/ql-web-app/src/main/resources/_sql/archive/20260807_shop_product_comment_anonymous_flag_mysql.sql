-- ============================================================
-- 商品评论表补齐匿名字段（C 端订单详情评价状态依赖）
-- 根因：实体 ShopProductComment.anonymousFlag 已存在，生产库缺列导致
--       /order/client/detail 查 shop_product_comment 报 Unknown column
-- 日期：2026-08-07
-- 目标库：ql-cloud-ent
-- ============================================================
SET NAMES utf8mb4;

SET @db := DATABASE();

SET @need_add := (
    SELECT COUNT(*) = 0
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db
      AND TABLE_NAME = 'shop_product_comment'
      AND COLUMN_NAME = 'anonymous_flag'
);

SET @sql := IF(
    @need_add,
    'ALTER TABLE `shop_product_comment` ADD COLUMN `anonymous_flag` VARCHAR(5) NULL DEFAULT ''N'' COMMENT ''匿名评价：Y/N'' AFTER `is_virtual`',
    'SELECT ''skip: anonymous_flag already exists'' AS info'
);

PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
