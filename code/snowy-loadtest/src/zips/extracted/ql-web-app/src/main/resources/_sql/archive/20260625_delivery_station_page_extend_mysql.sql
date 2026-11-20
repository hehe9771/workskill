-- ============================================================
-- 配送站列表页字段扩展
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'delivery_station' AND COLUMN_NAME = 'user_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `delivery_station`
    ADD COLUMN `user_id` varchar(20) DEFAULT NULL COMMENT ''站长用户ID'' AFTER `station_name`,
    ADD COLUMN `service_center_name` varchar(256) DEFAULT NULL COMMENT ''所属服务中心'' AFTER `user_id`,
    ADD COLUMN `business_status` varchar(16) DEFAULT ''OPEN'' COMMENT ''营业状态 OPEN/REST'' AFTER `service_center_name`,
    ADD COLUMN `work_nature` varchar(16) DEFAULT NULL COMMENT ''工作性质 FULL_TIME/PART_TIME'' AFTER `business_status`,
    ADD COLUMN `gender` varchar(8) DEFAULT NULL COMMENT ''性别 M/F'' AFTER `work_nature`,
    ADD COLUMN `age` int DEFAULT NULL COMMENT ''年龄'' AFTER `gender`,
    ADD COLUMN `apply_status` varchar(16) DEFAULT ''APPROVED'' COMMENT ''申请状态 PENDING/APPROVED/REJECTED'' AFTER `age`,
    ADD COLUMN `delivery_fee_switch` varchar(8) DEFAULT ''Y'' COMMENT ''配送费开关 Y/N'' AFTER `apply_status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `delivery_station`
SET `user_id` = COALESCE(`user_id`, '30002'),
    `service_center_name` = COALESCE(`service_center_name`, '北京市朝阳区测试技术服务中心'),
    `business_status` = COALESCE(`business_status`, 'OPEN'),
    `work_nature` = COALESCE(`work_nature`, 'FULL_TIME'),
    `gender` = COALESCE(`gender`, 'M'),
    `age` = COALESCE(`age`, 35),
    `apply_status` = COALESCE(`apply_status`, 'APPROVED'),
    `delivery_fee_switch` = COALESCE(`delivery_fee_switch`, 'Y')
WHERE `id` = '2067100300000000001';
