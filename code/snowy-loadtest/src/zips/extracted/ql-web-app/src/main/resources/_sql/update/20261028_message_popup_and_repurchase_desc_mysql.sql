-- 消息弹窗停止时间；商品复购弹窗说明
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @popup_col = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'ql-cloud-ent' AND TABLE_NAME = 'biz_mall_message' AND COLUMN_NAME = 'popup_expire_time'
);
SET @popup_sql = IF(@popup_col = 0,
    'ALTER TABLE `biz_mall_message` ADD COLUMN `popup_expire_time` datetime NULL COMMENT ''弹窗停止时间，到期后不再弹窗，消息仍保留'' AFTER `expire_time`',
    'SELECT 1');
PREPARE popup_stmt FROM @popup_sql;
EXECUTE popup_stmt;
DEALLOCATE PREPARE popup_stmt;

SET @repurchase_col = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = 'ql-cloud-ent' AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'repurchase_popup_desc'
);
SET @repurchase_sql = IF(@repurchase_col = 0,
    'ALTER TABLE `shop_product` ADD COLUMN `repurchase_popup_desc` varchar(1000) NULL COMMENT ''复购弹窗说明，留空按默认文案'' AFTER `popup_desc`',
    'SELECT 1');
PREPARE repurchase_stmt FROM @repurchase_sql;
EXECUTE repurchase_stmt;
DEALLOCATE PREPARE repurchase_stmt;
