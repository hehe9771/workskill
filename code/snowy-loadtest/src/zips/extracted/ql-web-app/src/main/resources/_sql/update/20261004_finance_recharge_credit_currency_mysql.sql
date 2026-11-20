-- 充值金补进支付方式字典，并写入货币配置。1 充值金 = 1 元。已有行不覆盖。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @db = DATABASE();
SET @PAY_METHOD_ROOT = (SELECT `ID` FROM `DEV_DICT` WHERE `DICT_VALUE` = 'PAY_METHOD' AND `PARENT_ID` = '0' AND `CATEGORY` = 'BIZ' LIMIT 1);

INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068100400000000218', '-1', @PAY_METHOD_ROOT, '充值金', 'RECHARGE_CREDIT', 'orange', 'PayMtRch01', 'BIZ', 118,
       '{"group":"asset","rollup":"internal","provider":null,"pluginCode":null,"payPlatformCodes":["RECHARGE_CREDIT"],"financeCountable":false,"enabled":true,"legacyAliases":["RECHARGE_CREDIT"]}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE @PAY_METHOD_ROOT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = @PAY_METHOD_ROOT AND `DICT_VALUE` = 'RECHARGE_CREDIT');

SET @has_cash = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_currency_config' AND COLUMN_NAME = 'is_cash'
);
SET @currency_sql = IF(
    @has_cash > 0,
    'INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `is_cash`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`) SELECT ''2068100400000000304'', ''-1'', ''RECHARGE_CREDIT'', ''充值金'', ''¥'', 1.0000, 2, ''N'', ''CASH'', ''Y'', 118, ''ENABLE'', ''NOT_DELETE'', NOW(), @CU, NOW(), @CU FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = ''RECHARGE_CREDIT'' AND `delete_flag` = ''NOT_DELETE'')',
    'INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`) SELECT ''2068100400000000304'', ''-1'', ''RECHARGE_CREDIT'', ''充值金'', ''¥'', 1.0000, 2, ''N'', ''CASH'', 118, ''ENABLE'', ''NOT_DELETE'', NOW(), @CU, NOW(), @CU FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = ''RECHARGE_CREDIT'' AND `delete_flag` = ''NOT_DELETE'')'
);
PREPARE stmt FROM @currency_sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
