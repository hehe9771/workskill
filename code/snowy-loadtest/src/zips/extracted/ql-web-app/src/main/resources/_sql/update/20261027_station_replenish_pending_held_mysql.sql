-- 配送站补货：发货只扣待补，确认收货后才入可售库存。pending_held 记下发货时是否扣过待补。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'logistics_station_replenish';
SET @add_pending_held = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_station_replenish` ADD COLUMN `pending_held` char(1) DEFAULT ''N'' COMMENT ''发货已扣配送站待补数量，确认收货前不加可售库存'' AFTER `status`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'pending_held'
);
PREPARE stmt FROM @add_pending_held; EXECUTE stmt; DEALLOCATE PREPARE stmt;
