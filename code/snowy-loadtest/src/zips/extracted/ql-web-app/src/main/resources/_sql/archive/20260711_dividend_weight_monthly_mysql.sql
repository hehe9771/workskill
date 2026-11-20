-- 分红权重配置 + 业绩明细 + 月度快照 + 发放批次
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @FINANCE_MODULE = '2067110100000000001';
SET @SUPER_ROLE = '1570687866138206208';

CREATE TABLE IF NOT EXISTS `finance_dividend_weight_config` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `pool_type` varchar(32) NOT NULL COMMENT 'shareholder/cofounder',
    `team_ratio` decimal(8,2) NOT NULL DEFAULT 60.00 COMMENT '团队业绩占比',
    `direct_ratio` decimal(8,2) NOT NULL DEFAULT 40.00 COMMENT '直推业绩占比',
    `enabled` varchar(8) DEFAULT 'Y' COMMENT 'Y/N',
    `remark` varchar(256) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fdwc_pool_type` (`pool_type`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红权重配置';

INSERT INTO `finance_dividend_weight_config`
(`id`, `tenant_id`, `pool_type`, `team_ratio`, `direct_ratio`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067110400000000001', '-1', 'shareholder', 60.00, 40.00, 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_weight_config` WHERE `pool_type` = 'shareholder' AND `delete_flag` = 'NOT_DELETE');

INSERT INTO `finance_dividend_weight_config`
(`id`, `tenant_id`, `pool_type`, `team_ratio`, `direct_ratio`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2067110400000000002', '-1', 'cofounder', 60.00, 40.00, 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_weight_config` WHERE `pool_type` = 'cofounder' AND `delete_flag` = 'NOT_DELETE');

CREATE TABLE IF NOT EXISTS `finance_dividend_perf_detail` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `period_month` varchar(7) NOT NULL COMMENT '统计月 YYYY-MM',
    `pool_type` varchar(32) NOT NULL COMMENT 'shareholder/cofounder',
    `role_id` varchar(20) NOT NULL COMMENT '股东/联创角色ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `perf_type` varchar(32) NOT NULL COMMENT 'order_team/order_direct/biz_team/biz_direct',
    `source_type` varchar(32) NOT NULL COMMENT 'shop_order/biz_role',
    `source_id` varchar(64) NOT NULL COMMENT '订单号/角色ID',
    `amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '业绩金额',
    `stat_time` datetime DEFAULT NULL COMMENT '统计时间(确认收货/角色激活)',
    `remark` varchar(256) DEFAULT NULL,
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fdpd_source_role` (`source_type`, `source_id`, `role_id`, `perf_type`),
    KEY `idx_fdpd_month_pool_role` (`period_month`, `pool_type`, `role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红业绩明细';

CREATE TABLE IF NOT EXISTS `finance_dividend_perf_monthly` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `period_month` varchar(7) NOT NULL COMMENT '统计月',
    `pool_type` varchar(32) NOT NULL COMMENT 'shareholder/cofounder',
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `user_name` varchar(128) DEFAULT NULL COMMENT '用户姓名',
    `team_order_amt` decimal(18,2) DEFAULT 0.00 COMMENT '团队订单业绩',
    `team_biz_amt` decimal(18,2) DEFAULT 0.00 COMMENT '团队招商业绩',
    `direct_order_amt` decimal(18,2) DEFAULT 0.00 COMMENT '直推订单业绩',
    `direct_biz_amt` decimal(18,2) DEFAULT 0.00 COMMENT '直推招商业绩',
    `team_gross` decimal(18,2) DEFAULT 0.00 COMMENT '团队业绩合计',
    `direct_gross` decimal(18,2) DEFAULT 0.00 COMMENT '直推业绩合计',
    `team_weight_score` decimal(18,4) DEFAULT 0.0000 COMMENT '团队加权分',
    `direct_weight_score` decimal(18,4) DEFAULT 0.0000 COMMENT '直推加权分',
    `total_weight_score` decimal(18,4) DEFAULT 0.0000 COMMENT '总加权分',
    `weight_ratio` decimal(18,8) DEFAULT 0.00000000 COMMENT '占比',
    `dividend_amount` decimal(18,2) DEFAULT 0.00 COMMENT '分红金额',
    `batch_id` varchar(20) DEFAULT NULL COMMENT '发放批次ID',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fdpm_month_role` (`period_month`, `pool_type`, `role_id`),
    KEY `idx_fdpm_batch` (`batch_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红月度业绩快照';

CREATE TABLE IF NOT EXISTS `finance_dividend_distribution_batch` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `batch_no` varchar(64) NOT NULL COMMENT '批次号',
    `period_month` varchar(7) NOT NULL COMMENT '业绩统计月',
    `pool_type` varchar(32) NOT NULL COMMENT 'shareholder/cofounder',
    `pool_id` varchar(20) NOT NULL COMMENT '分红池ID',
    `pool_amount` decimal(18,2) DEFAULT 0.00 COMMENT '本次分配池额',
    `total_weight_score` decimal(18,4) DEFAULT 0.0000 COMMENT '全体加权分',
    `role_count` int DEFAULT 0 COMMENT '参与角色数',
    `status` varchar(20) DEFAULT 'pending' COMMENT 'pending/skipped/partial_paid/paid',
    `remark` varchar(512) DEFAULT NULL COMMENT '备注',
    `run_time` datetime DEFAULT NULL COMMENT '生成时间',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fddb_month_pool` (`period_month`, `pool_type`, `delete_flag`),
    UNIQUE KEY `uk_fddb_batch_no` (`batch_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红发放批次';

-- 扩展发放记录
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'period_month');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `period_month` varchar(7) DEFAULT NULL COMMENT ''统计月'' AFTER `pool_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'batch_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `batch_id` varchar(20) DEFAULT NULL COMMENT ''批次ID'' AFTER `period_month`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'team_weight_score');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `team_weight_score` decimal(18,4) DEFAULT NULL COMMENT ''团队加权分'' AFTER `amount`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'direct_weight_score');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `direct_weight_score` decimal(18,4) DEFAULT NULL COMMENT ''直推加权分'' AFTER `team_weight_score`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'weight_ratio');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `weight_ratio` decimal(18,8) DEFAULT NULL COMMENT ''占比'' AFTER `direct_weight_score`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 菜单：分红权重配置
INSERT INTO `SYS_RESOURCE`
SELECT '2067110200000000012', '-1', '0', CONVERT(UNHEX('E58886E789B2E69D83E9878DE9858DE7BDAA') USING utf8mb4), 'financeDividendWeight', 'FinDivWeight', 'MENU', @FINANCE_MODULE, 'MENU', '/finance/dividendWeight', 'finance/dividendWeight/index', 'percentage-outlined', NULL, 'YES', 'YES', 'YES', 37, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067110200000000012');

INSERT INTO `SYS_RELATION`
SELECT '2067110200000000112', '-1', @SUPER_ROLE, '2067110200000000012', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000012","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110200000000112');

INSERT INTO `SYS_RELATION`
SELECT '2067110300000000252', '-1', @SUPER_ROLE, '/finance/dividendWeight/list', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendWeight/list","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000252');

INSERT INTO `SYS_RELATION`
SELECT '2067110300000000253', '-1', @SUPER_ROLE, '/finance/dividendWeight/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendWeight/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000253');

INSERT INTO `SYS_RELATION`
SELECT '2067110300000000254', '-1', @SUPER_ROLE, '/finance/dividendPool/runMonthlyDistribution', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/runMonthlyDistribution","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000254');

INSERT INTO `SYS_RELATION`
SELECT '2067110300000000255', '-1', @SUPER_ROLE, '/finance/dividendPool/confirmDistributionPaid', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/confirmDistributionPaid","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000255');

INSERT INTO `SYS_RELATION`
SELECT '2067110300000000256', '-1', @SUPER_ROLE, '/finance/dividendPool/perfMonthlyPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/dividendPool/perfMonthlyPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110300000000256');
