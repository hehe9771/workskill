-- 资金池日汇总表补 tenant_id（多租户拦截器需要；已有列可跳过）
-- ALTER 前请确认：SHOW COLUMNS FROM finance_fund_pool_day_stat LIKE 'tenant_id';
SET NAMES utf8mb4;

ALTER TABLE `finance_fund_pool_day_stat`
    ADD COLUMN `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID' AFTER `id`;
