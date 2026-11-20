-- 普通用户佣金账户。1 佣金 = 1 元。已有配置不覆盖。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @db = DATABASE();

SET @has_cash = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_currency_config' AND COLUMN_NAME = 'is_cash'
);
SET @currency_sql = IF(
    @has_cash > 0,
    'INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `is_cash`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`) SELECT ''2068100400000000318'', ''-1'', ''COMMISSION'', ''佣金'', ''¥'', 1.0000, 2, ''N'', ''CASH'', ''Y'', 119, ''ENABLE'', ''NOT_DELETE'', NOW(), @CU, NOW(), @CU FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = ''COMMISSION'' AND `delete_flag` = ''NOT_DELETE'')',
    'INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`) SELECT ''2068100400000000318'', ''-1'', ''COMMISSION'', ''佣金'', ''¥'', 1.0000, 2, ''N'', ''CASH'', 119, ''ENABLE'', ''NOT_DELETE'', NOW(), @CU, NOW(), @CU FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = ''COMMISSION'' AND `delete_flag` = ''NOT_DELETE'')'
);
PREPARE stmt FROM @currency_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
