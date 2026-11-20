-- 支付方式资产项（POINTS/YUANBAO）+ CNY→BALANCE 货币迁移
-- 设计文档: docs/superpowers/specs/2026-08-12-finance-currency-paymethod-rate-design.md
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260812_finance_currency_paymethod_rate_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @PAY_METHOD_ROOT = (SELECT `ID` FROM `DEV_DICT` WHERE `DICT_VALUE` = 'PAY_METHOD' AND `PARENT_ID` = '0' AND `CATEGORY` = 'BIZ' LIMIT 1);

-- POINTS
INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068121200000000214', '-1', @PAY_METHOD_ROOT, '积分', 'POINTS', 'blue', 'PayMtPt01', 'BIZ', 115,
       '{"group":"asset","rollup":"internal","provider":null,"pluginCode":null,"payPlatformCodes":["POINTS"],"financeCountable":false,"enabled":true,"legacyAliases":["POINT","POINTS"]}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE @PAY_METHOD_ROOT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = @PAY_METHOD_ROOT AND `DICT_VALUE` = 'POINTS');

-- YUANBAO
INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068121200000000215', '-1', @PAY_METHOD_ROOT, '青元宝', 'YUANBAO', 'gold', 'PayMtYb01', 'BIZ', 116,
       '{"group":"asset","rollup":"internal","provider":null,"pluginCode":null,"payPlatformCodes":["YUANBAO"],"financeCountable":false,"enabled":true,"legacyAliases":["YUANBAO"]}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE @PAY_METHOD_ROOT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = @PAY_METHOD_ROOT AND `DICT_VALUE` = 'YUANBAO');

-- 配置：仅有 CNY → 改为 BALANCE
UPDATE `finance_currency_config`
SET `currency_code` = 'BALANCE',
    `currency_name` = '余额',
    `conversion_rate` = IFNULL(NULLIF(`conversion_rate`, 0), 1.0000),
    `update_time` = NOW()
WHERE `currency_code` = 'CNY'
  AND `delete_flag` = 'NOT_DELETE'
  AND NOT EXISTS (
      SELECT 1 FROM (SELECT 1 FROM `finance_currency_config` c2
                     WHERE c2.`currency_code` = 'BALANCE' AND c2.`delete_flag` = 'NOT_DELETE' LIMIT 1) t
  );

-- 配置：CNY 与 BALANCE 并存 → 软删 CNY
UPDATE `finance_currency_config`
SET `delete_flag` = 'DELETED', `update_time` = NOW()
WHERE `currency_code` = 'CNY' AND `delete_flag` = 'NOT_DELETE'
  AND EXISTS (
      SELECT 1 FROM (SELECT 1 FROM `finance_currency_config` c2
                     WHERE c2.`currency_code` = 'BALANCE' AND c2.`delete_flag` = 'NOT_DELETE' LIMIT 1) t
  );

-- 账户：无 BALANCE 同行 → 改码
UPDATE `finance_user_currency_account` a
SET a.`currency_code` = 'BALANCE', a.`update_time` = NOW()
WHERE a.`currency_code` = 'CNY' AND a.`delete_flag` = 'NOT_DELETE'
  AND NOT EXISTS (
      SELECT 1 FROM (SELECT 1 FROM `finance_user_currency_account` b
                     WHERE b.`user_id` = a.`user_id` AND b.`currency_code` = 'BALANCE'
                       AND b.`delete_flag` = 'NOT_DELETE' LIMIT 1) t
  );

-- 账户：同用户已有 BALANCE → 合并余额后软删 CNY
UPDATE `finance_user_currency_account` b
INNER JOIN `finance_user_currency_account` c
  ON c.`user_id` = b.`user_id` AND c.`currency_code` = 'CNY' AND c.`delete_flag` = 'NOT_DELETE'
SET b.`balance` = IFNULL(b.`balance`, 0) + IFNULL(c.`balance`, 0),
    b.`update_time` = NOW()
WHERE b.`currency_code` = 'BALANCE' AND b.`delete_flag` = 'NOT_DELETE';

UPDATE `finance_user_currency_account`
SET `delete_flag` = 'DELETED', `update_time` = NOW()
WHERE `currency_code` = 'CNY' AND `delete_flag` = 'NOT_DELETE';

-- 流水改码
UPDATE `finance_currency_trade_flow`
SET `currency_code` = 'BALANCE'
WHERE `currency_code` = 'CNY';

-- 若仍无 BALANCE 配置则插入
INSERT INTO `finance_currency_config`
(`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`,
 `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`,
 `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2068121200000000301', '-1', 'BALANCE', '余额', '¥', 1.0000, 2, 'N', 'CASH', 0, 'ENABLE', 'NOT_DELETE',
       NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = 'BALANCE' AND `delete_flag` = 'NOT_DELETE'
);
