-- 分红池历史入账回填（兼容禁用 MD5 的生产环境：用 SHA2 生成稳定 ID）
-- 补跑 20260710_finance_dividend_pool_admin_mysql.sql 中失败的回填段
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 确保资金池种子存在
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

-- 菜单兜底（若上次已插入则幂等）
DELETE FROM `SYS_RELATION` WHERE `ID` = '2067110200000000110';
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2067110200000000010';

INSERT INTO `SYS_RESOURCE` VALUES
('2067110200000000010', '-1', '0', '资金池管理', 'financeDividendPool', 'FinDivPool', 'MENU', '2067110100000000001', 'MENU', '/finance/dividendPool', 'finance/dividendPool/index', 'fund-outlined', NULL, 'YES', 'YES', 'YES', 38, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2067110200000000110', '-1', '1570687866138206208', '2067110200000000010', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067110200000000010","buttonInfo":[]}');
