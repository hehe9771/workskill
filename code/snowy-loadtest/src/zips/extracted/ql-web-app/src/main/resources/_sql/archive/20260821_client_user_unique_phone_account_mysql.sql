-- ============================================================
-- 管理端「同支付账户」查询：pay_order.PAY_ACCOUNT 普通索引
-- 日期：2026-08-21
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260821_client_user_unique_phone_account_mysql.sql
--
-- 本脚本不清洗 client_user 历史重复账号/手机号，也不加 PHONE/ACCOUNT 唯一约束。
-- C 端注册手机号+短信验证码由应用层校验（/auth/c/register）。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'pay_order'
      AND INDEX_NAME = 'idx_pay_order_pay_account'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `pay_order` ADD INDEX `idx_pay_order_pay_account` (`PAY_ACCOUNT`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
