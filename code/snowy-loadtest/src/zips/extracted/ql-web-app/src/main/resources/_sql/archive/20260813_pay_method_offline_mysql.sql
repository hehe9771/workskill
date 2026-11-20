-- PAY_METHOD 增加「线下」，供财务用户充值单选
-- mysql ... ql-cloud-ent < 20260813_pay_method_offline_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @PAY_METHOD_ROOT = (SELECT `ID` FROM `DEV_DICT` WHERE `DICT_VALUE` = 'PAY_METHOD' AND `PARENT_ID` = '0' AND `CATEGORY` = 'BIZ' LIMIT 1);

INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068131300000000216', '-1', @PAY_METHOD_ROOT, '线下', 'OFFLINE', 'default', 'PayMtOf01', 'BIZ', 140,
       '{"group":"offline","rollup":"offline","provider":null,"pluginCode":null,"payPlatformCodes":[],"financeCountable":true,"enabled":true,"legacyAliases":["offline","OFFLINE"]}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE @PAY_METHOD_ROOT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = @PAY_METHOD_ROOT AND `DICT_VALUE` = 'OFFLINE');
