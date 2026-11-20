-- 支付方式收款汇总 API 权限
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260812_pay_method_receipt_summary_permission_mysql.sql

USE `ql-cloud-ent`;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068121200000000301', '-1', '1570687866138206208', '/finance/payMethod/receiptSummary', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/payMethod/receiptSummary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = '1570687866138206208'
      AND `TARGET_ID` = '/finance/payMethod/receiptSummary'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
