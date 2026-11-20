-- ============================================================
-- 财务原型剩余功能闭环：规则配置、黑名单字段、接口权限
-- ============================================================
SET NAMES utf8mb4;

-- 佣金冷静期到期时间：确认收货时按规则计算，财务任务到期入账。
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'settle_at');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `settle_at` datetime DEFAULT NULL COMMENT ''计划入账时间'' AFTER `next_retry_time`, ADD INDEX `idx_alloc_due` (`settle_status`, `settle_at`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order_alloc_detail' AND COLUMN_NAME = 'revenue_type');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `shop_order_alloc_detail` ADD COLUMN `revenue_type` varchar(32) DEFAULT ''SHOP_ORDER'' COMMENT ''收益类型'' AFTER `role_code`, ADD INDEX `idx_alloc_revenue_type` (`revenue_type`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `shop_order_alloc_detail`
SET `revenue_type` = CASE
    WHEN `role_code` = 'DELIVERY_STATION' THEN 'DELIVERY_ORDER'
    WHEN `role_code` = 'WAREHOUSE' THEN 'DELIVERY_FEE'
    WHEN `role_code` IN ('DIRECT_REFERRER','DIRECT_ALLIANCE','DIRECT_SERVICE_PROVIDER','BIND_SERVICE_PROVIDER','REFERRER_FIXED','PARENT_SERVICE_PROVIDER') THEN 'PROMOTION_COMMISSION'
    ELSE 'SHOP_ORDER' END
WHERE `revenue_type` IS NULL OR `revenue_type` = '' OR `revenue_type` = 'SHOP_ORDER';

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_earning_record' AND COLUMN_NAME = 'settle_at');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `biz_earning_record` ADD COLUMN `settle_at` datetime DEFAULT NULL COMMENT ''计划入账时间'' AFTER `status`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_earning_record' AND COLUMN_NAME = 'settled_at');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `biz_earning_record` ADD COLUMN `settled_at` datetime DEFAULT NULL COMMENT ''实际入账时间'' AFTER `settle_at`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_earning_record' AND COLUMN_NAME = 'cancel_reason');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `biz_earning_record` ADD COLUMN `cancel_reason` varchar(500) DEFAULT NULL COMMENT ''撤销原因'' AFTER `settled_at`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
SET @idx_exists = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_earning_record' AND INDEX_NAME = 'idx_earning_due');
SET @sql = IF(@idx_exists = 0, 'ALTER TABLE `biz_earning_record` ADD INDEX `idx_earning_due` (`earn_type`,`status`,`settle_at`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
UPDATE `biz_earning_record` SET `settle_at` = DATE_ADD(COALESCE(`create_time`, NOW()), INTERVAL 5 DAY)
WHERE `earn_type` = 'biz_order' AND `status` = 'pending' AND `settle_at` IS NULL AND `role_id` IS NOT NULL;
UPDATE `biz_earning_record` SET `settled_at` = COALESCE(`update_time`, `create_time`, NOW())
WHERE `status` = 'settled' AND `settled_at` IS NULL;
SET @idx_exists = (SELECT COUNT(*) FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'biz_earning_record' AND INDEX_NAME = 'uk_earning_source_role_type');
SET @sql = IF(@idx_exists = 0, 'ALTER TABLE `biz_earning_record` ADD UNIQUE INDEX `uk_earning_source_role_type` (`source_order_no`,`role_id`,`earn_type`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'client_ip');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `client_ip` varchar(64) DEFAULT NULL COMMENT ''客户端IP'' AFTER `client_request_id`, ADD COLUMN `device_id` varchar(128) DEFAULT NULL COMMENT ''设备标识'' AFTER `client_ip`, ADD INDEX `idx_transfer_ip_time` (`client_ip`,`create_time`), ADD INDEX `idx_transfer_device_time` (`device_id`,`create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'client_ip');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `client_ip` varchar(64) DEFAULT NULL COMMENT ''客户端IP'' AFTER `user_id`, ADD COLUMN `device_id` varchar(128) DEFAULT NULL COMMENT ''设备标识'' AFTER `client_ip`, ADD COLUMN `risk_flag` char(1) DEFAULT ''N'' COMMENT ''是否触发风控'' AFTER `device_id`, ADD COLUMN `risk_reason` varchar(500) DEFAULT NULL COMMENT ''风控原因'' AFTER `risk_flag`, ADD INDEX `idx_cash_ip_time` (`client_ip`,`create_time`), ADD INDEX `idx_cash_device_time` (`device_id`,`create_time`)', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 兼容迁移前已经确认收货、但仍处于待结算状态的佣金明细；条件未达成的尾款不进入冷静期。
UPDATE `shop_order_alloc_detail` d
INNER JOIN `shop_order` o ON o.`id` = d.`order_id`
SET d.`settle_at` = DATE_ADD(COALESCE(o.`receipt_time`, d.`update_time`, d.`create_time`), INTERVAL 7 DAY),
    d.`remark` = '确认收货后7天自动结算'
WHERE d.`settle_status` = 'PENDING'
  AND d.`settle_at` IS NULL
  AND o.`order_status` = '40'
  AND (d.`remark` IS NULL OR d.`remark` NOT LIKE '%条件未达成-待发放%');

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'reason_category');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `reason_category` varchar(32) DEFAULT NULL COMMENT ''原因分类'' AFTER `can_points_exchange`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'reason');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `reason` varchar(500) DEFAULT NULL COMMENT ''添加原因'' AFTER `reason_category`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'duration');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `duration` varchar(64) DEFAULT NULL COMMENT ''期限'' AFTER `reason`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_user_blacklist' AND COLUMN_NAME = 'operator_name');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE `member_user_blacklist` ADD COLUMN `operator_name` varchar(100) DEFAULT NULL COMMENT ''操作人'' AFTER `duration`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000601', '-1', 'FINANCE_REVENUE_RULE',
'{"shopOrderDays":7,"deliveryOrderDays":3,"businessOrderDays":5,"promotionCommissionDays":7,"deliveryFeeDays":1}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_REVENUE_RULE' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000602', '-1', 'FINANCE_TRANSFER_LIMIT',
'{"singleLimit":50000,"dailyLimit":200000,"monthlyLimit":2000000}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_TRANSFER_LIMIT' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000603', '-1', 'FINANCE_RECONCILIATION_RULE',
'{"runTime":"23:59","warningThreshold":0.01,"notificationMode":"ABNORMAL"}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_RECONCILIATION_RULE' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));

INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000604', '-1', 'FINANCE_REPORT_PUSH',
'{"pushConfigs":[{"name":"财务日报","recipients":"财务总监、财务专员A","enabled":true},{"name":"财务周报","recipients":"财务总监","enabled":true},{"name":"财务月报","recipients":"财务总监、CEO","enabled":true}]}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_REPORT_PUSH' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));

DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067110900000000601' AND '2067110900000000608';
INSERT INTO `SYS_RELATION` VALUES
('2067110900000000601', '-1', '1570687866138206208', '/finance/revenue/rules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000602', '-1', '1570687866138206208', '/finance/revenue/rules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/revenue/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000603', '-1', '1570687866138206208', '/finance/transfer/rules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/transfer/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000604', '-1', '1570687866138206208', '/finance/transfer/rules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/transfer/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000605', '-1', '1570687866138206208', '/finance/reconciliation/rules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/rules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000606', '-1', '1570687866138206208', '/finance/reconciliation/rules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/reconciliation/rules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000607', '-1', '1570687866138206208', '/finance/report/pushRules', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/report/pushRules","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110900000000608', '-1', '1570687866138206208', '/finance/report/pushRules/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/report/pushRules/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
