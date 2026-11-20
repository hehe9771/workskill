-- 后台创建勾选身份开通权益
SET NAMES utf8mb4;

ALTER TABLE `biz_role`
  ADD COLUMN `benefit_binding_ids` varchar(500) DEFAULT NULL COMMENT '后台创建勾选ROLE_OPEN绑定id逗号分隔；空串=明确不发；NULL=未记录' AFTER `package_order_id`,
  ADD COLUMN `benefit_snapshot` text COMMENT '开通权益快照JSON' AFTER `benefit_binding_ids`;

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292900000000031' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/biz/benefitBinding/roleOpenOptions' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/biz/benefitBinding/roleOpenOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
    UNION ALL
    SELECT '2067292900000000032', '-1', '1570687866138206209',
           '/biz/benefitBinding/roleOpenOptions', 'SYS_ROLE_HAS_PERMISSION',
           '{"apiUrl":"/biz/benefitBinding/roleOpenOptions","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);
