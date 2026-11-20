-- 商品购买弹窗背景图
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db := DATABASE();
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='shop_product' AND COLUMN_NAME='popup_bg_image'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `popup_bg_image` varchar(500) NULL COMMENT ''购买弹窗背景图'' AFTER `main_image`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
