-- 资金池种子补齐（股东/联创/基金）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `transferred_out_amount`, `transferred_in_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9904', '-1', 'DP-SHAREHOLDER', '股东分红资金池', 'shareholder', '长期', 0.00, 0.00, 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-SHAREHOLDER');

INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `transferred_out_amount`, `transferred_in_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9905', '-1', 'DP-COFOUNDER', '联创分红资金池', 'cofounder', '长期', 0.00, 0.00, 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-COFOUNDER');

INSERT INTO `finance_dividend_pool` (`id`, `tenant_id`, `pool_no`, `pool_name`, `pool_type`, `period_label`, `total_amount`, `distributed_amount`, `transferred_out_amount`, `transferred_in_amount`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '9906', '-1', 'DP-FUND', '基金池', 'fund', '长期', 0.00, 0.00, 0.00, 0.00, 'open', 'NOT_DELETE', NOW(), 'system'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_dividend_pool` WHERE `pool_no` = 'DP-FUND');
