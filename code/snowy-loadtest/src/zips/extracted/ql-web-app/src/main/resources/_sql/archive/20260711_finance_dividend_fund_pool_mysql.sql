-- 基金池 + 月度划拨（仅从当月股东/联创入池额度划拨）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @SUPER_ROLE = '1570687866138206208';

-- 池表：划出/划入累计
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_pool' AND COLUMN_NAME = 'transferred_out_amount');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_pool` ADD COLUMN `transferred_out_amount` decimal(18,2) DEFAULT 0.00 COMMENT ''划出至基金池累计'' AFTER `distributed_amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_pool' AND COLUMN_NAME = 'transferred_in_amount');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_pool` ADD COLUMN `transferred_in_amount` decimal(18,2) DEFAULT 0.00 COMMENT ''从其他池划入累计(基金池)'' AFTER `transferred_out_amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 划拨流水
CREATE TABLE IF NOT EXISTS `finance_dividend_pool_transfer` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `transfer_no` varchar(64) NOT NULL COMMENT '划拨单号',
    `period_month` varchar(7) NOT NULL COMMENT '所属月份 YYYY-MM',
    `from_pool_type` varchar(32) NOT NULL COMMENT '源池类型 shareholder/cofounder',
    `from_pool_id` varchar(20) NOT NULL COMMENT '源池ID',
    `to_pool_type` varchar(32) NOT NULL DEFAULT 'fund' COMMENT '目标池类型',
    `to_pool_id` varchar(20) NOT NULL COMMENT '目标池ID',
    `amount` decimal(18,2) NOT NULL COMMENT '划拨金额',
    `status` varchar(20) DEFAULT 'success' COMMENT '状态 success',
    `remark` varchar(256) DEFAULT NULL COMMENT '备注',
    `operator_id` varchar(20) DEFAULT NULL COMMENT '操作人ID',
    `operator_name` varchar(128) DEFAULT NULL COMMENT '操作人姓名',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fdpt_transfer_no` (`transfer_no`),
    KEY `idx_fdpt_period` (`period_month`),
    KEY `idx_fdpt_from_type` (`from_pool_type`),
    KEY `idx_fdpt_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红池划拨至基金池记录';

-- 初始化基金池
INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `transferred_out_amount`, `transferred_in_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9906', '-1', 'DP-FUND', '基金池', 'fund', '长期', 0.00, 0.00, 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-FUND');

-- API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067110300000000241', '2067110300000000242');
INSERT INTO `SYS_RELATION` VALUES
('2067110300000000241', '-1', @SUPER_ROLE, '/finance/dividendPool/transfer', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/transfer","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067110300000000242', '-1', @SUPER_ROLE, '/finance/dividendPool/transferPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/transferPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
