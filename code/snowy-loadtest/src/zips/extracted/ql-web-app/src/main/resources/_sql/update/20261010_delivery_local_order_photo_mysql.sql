-- 盟主完成配送时可附一张送达照片，非必填。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'delivery_local_order';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_local_order` ADD COLUMN `delivery_photo_url` varchar(500) DEFAULT NULL COMMENT ''送达照片'' AFTER `remark`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'delivery_photo_url'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;
