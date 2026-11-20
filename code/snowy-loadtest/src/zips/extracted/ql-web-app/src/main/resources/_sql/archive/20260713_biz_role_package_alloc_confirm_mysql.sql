-- 业务套餐补录 + 分佣确认 + 云仓仅仓储中心
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 1) 业务表扩展
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'package_amount');
SET @sql = IF(@col = 0, 'ALTER TABLE `biz_role` ADD COLUMN `package_amount` decimal(12,2) DEFAULT NULL COMMENT ''身份套餐金额（商城购买或后台补录）'' AFTER `received_amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'alloc_confirmed');
SET @sql = IF(@col = 0, 'ALTER TABLE `biz_role` ADD COLUMN `alloc_confirmed` varchar(8) DEFAULT ''N'' COMMENT ''是否已确认分佣 Y/N'' AFTER `status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_role' AND COLUMN_NAME = 'alloc_confirm_time');
SET @sql = IF(@col = 0, 'ALTER TABLE `biz_role` ADD COLUMN `alloc_confirm_time` datetime DEFAULT NULL COMMENT ''确认分佣时间'' AFTER `alloc_confirmed`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 2) 云仓仅仓储配送类型开启，代理/商城推广关闭（真正能否配置再按仓储中心层级校验）
UPDATE `biz_role_type` SET `in_cloud_warehouse` = 'NO' WHERE `id` IN ('2067200100000000004', '2067200100000000006');
UPDATE `biz_role_type` SET `in_cloud_warehouse` = 'YES' WHERE `id` = '2067200100000000007';

-- 3) 已有分佣流水的业务标记为已确认
UPDATE `biz_role` r
SET r.alloc_confirmed = 'Y',
    r.alloc_confirm_time = IFNULL(r.alloc_confirm_time, NOW())
WHERE EXISTS (
    SELECT 1 FROM `biz_earning_record` e
    WHERE e.earn_type = 'biz_order'
      AND (e.source_order_no = r.order_no OR e.source_order_no = CONCAT('BIZ-ALLOC-', r.id))
);
