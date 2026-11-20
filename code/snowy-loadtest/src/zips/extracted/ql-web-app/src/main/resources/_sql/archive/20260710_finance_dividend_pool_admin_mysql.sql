-- 财务资金池管理：订单入账记录 + 发放记录展示
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 分红池类型：shareholder 股东 / cofounder 联创
SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_pool' AND COLUMN_NAME = 'pool_type');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_pool` ADD COLUMN `pool_type` varchar(32) DEFAULT ''shareholder'' COMMENT ''池类型 shareholder/cofounder'' AFTER `pool_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'beneficiary_code');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `beneficiary_code` varchar(64) DEFAULT NULL COMMENT ''受益方编码'' AFTER `user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'role_name');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `role_name` varchar(128) DEFAULT NULL COMMENT ''角色名称'' AFTER `beneficiary_code`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'user_name');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `user_name` varchar(128) DEFAULT NULL COMMENT ''用户姓名'' AFTER `role_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'batch_no');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `batch_no` varchar(64) DEFAULT NULL COMMENT ''发放批次号'' AFTER `user_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_dividend_distribution' AND COLUMN_NAME = 'remark');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_dividend_distribution` ADD COLUMN `remark` varchar(256) DEFAULT NULL COMMENT ''备注'' AFTER `batch_no`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `finance_dividend_pool_income` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `pool_type` varchar(32) NOT NULL COMMENT '池类型 shareholder/cofounder',
    `pool_id` varchar(20) DEFAULT NULL COMMENT '关联分红池ID',
    `order_id` varchar(20) DEFAULT NULL COMMENT '订单ID',
    `order_no` varchar(64) NOT NULL COMMENT '订单号',
    `product_name` varchar(200) DEFAULT NULL COMMENT '商品名称',
    `quantity` int DEFAULT 1 COMMENT '购买数量',
    `per_unit_amount` decimal(18,4) DEFAULT 0.0000 COMMENT '每件计提金额',
    `income_amount` decimal(18,2) NOT NULL COMMENT '本单入池金额',
    `beneficiary_count` int DEFAULT 0 COMMENT '参与分配人数',
    `status` varchar(20) DEFAULT 'recorded' COMMENT '状态 recorded',
    `remark` varchar(256) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_fdpi_pool_type` (`pool_type`),
    KEY `idx_fdpi_order_no` (`order_no`),
    KEY `idx_fdpi_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金池订单入账记录';

UPDATE `finance_dividend_pool` SET `pool_type` = 'shareholder' WHERE `pool_type` IS NULL OR `pool_type` = '';

INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9904', '-1', 'DP-SHAREHOLDER', '股东分红资金池', 'shareholder', '长期', 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-SHAREHOLDER');

INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9905', '-1', 'DP-COFOUNDER', '联创分红资金池', 'cofounder', '长期', 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-COFOUNDER');

-- 从既有 biz_earning_record 回填订单入池记录（按订单+类型汇总）
INSERT INTO `finance_dividend_pool_income` (`id`, `tenant_id`, `pool_type`, `order_no`, `income_amount`, `beneficiary_count`, `status`, `remark`, `delete_flag`, `create_time`, `create_user`)
SELECT LEFT(SHA2(CONCAT(t.`source_order_no`, ':', t.`pool_type`), 256), 20),
       '-1', t.`pool_type`, t.`source_order_no`, t.`income_amount`, t.`beneficiary_count`, 'recorded', '历史数据回填', 'NOT_DELETE', t.`create_time`, 'system'
FROM (
    SELECT `source_order_no`,
           CASE WHEN `earn_type` = 'shareholder_dividend' THEN 'shareholder' ELSE 'cofounder' END AS pool_type,
           SUM(`earn_amount`) AS income_amount,
           COUNT(DISTINCT `role_id`) AS beneficiary_count,
           MIN(`create_time`) AS create_time
    FROM `biz_earning_record`
    WHERE `earn_type` IN ('shareholder_dividend', 'cofounder_dividend')
      AND `delete_flag` = 'NOT_DELETE'
    GROUP BY `source_order_no`,
             CASE WHEN `earn_type` = 'shareholder_dividend' THEN 'shareholder' ELSE 'cofounder' END
) t
WHERE NOT EXISTS (
    SELECT 1 FROM `finance_dividend_pool_income` i
    WHERE i.`order_no` = t.`source_order_no` AND i.`pool_type` = t.pool_type AND i.`delete_flag` = 'NOT_DELETE'
);

UPDATE `finance_dividend_pool` p
SET `total_amount` = IFNULL((
    SELECT SUM(i.`income_amount`) FROM `finance_dividend_pool_income` i
    WHERE i.`pool_type` = p.`pool_type` AND i.`delete_flag` = 'NOT_DELETE'
), 0)
WHERE p.`pool_no` IN ('DP-SHAREHOLDER', 'DP-COFOUNDER');

-- 菜单：资金池管理
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067110200000000110';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067110200000000010';

INSERT INTO `SYS_RESOURCE` VALUES
('2067110200000000010', '-1', '0', '资金池管理', 'financeDividendPool', 'FinDivPool', 'MENU', '2067110100000000001', 'MENU', '/finance/dividendPool', 'finance/dividendPool/index', 'fund-outlined', NULL, 'YES', 'YES', 'YES', 38, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110200000000110', '-1', '1570687866138206208', '2067110200000000010', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000010","buttonInfo":[]}');
