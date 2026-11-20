-- 资金池入账流水查询权限，挂到已有资金池列表权限的角色。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2068101201', LPAD(ROW_NUMBER() OVER (ORDER BY src.`OBJECT_ID`), 9, '0')), '-1', src.`OBJECT_ID`,
       '/finance/dividendPool/incomeLedgerPage', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/dividendPool/incomeLedgerPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM (
    SELECT DISTINCT r.`OBJECT_ID`
    FROM `SYS_RELATION` r
    WHERE r.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
      AND r.`TARGET_ID` IN ('/finance/dividendPool/poolPage', '/finance/dividendPool/incomePage')
) src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` x
    WHERE x.`OBJECT_ID` = src.`OBJECT_ID`
      AND x.`TARGET_ID` = '/finance/dividendPool/incomeLedgerPage'
      AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
