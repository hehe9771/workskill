-- 后台人工加减权益
SET NAMES utf8mb4;
SET @CU = '1543837863788879871' COLLATE utf8mb4_general_ci;
SET @SUPER = '1570687866138206208' COLLATE utf8mb4_general_ci;
SET @BIZ = '1570687866138206209' COLLATE utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `finance_benefit_adjust` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `user_id` varchar(20) NOT NULL,
  `role_id` varchar(20) NOT NULL,
  `role_code` varchar(64) DEFAULT NULL,
  `benefit_type` varchar(32) NOT NULL,
  `quota_kind` varchar(16) DEFAULT NULL COMMENT 'PROMOTER/STATION',
  `item_id` varchar(20) DEFAULT NULL,
  `item_name` varchar(200) DEFAULT NULL,
  `binding_id` varchar(20) DEFAULT NULL,
  `direction` varchar(16) NOT NULL COMMENT 'ADD/DEDUCT',
  `qty` int NOT NULL,
  `qty_before` int NOT NULL,
  `qty_after` int NOT NULL,
  `amount` decimal(12,2) DEFAULT NULL,
  `pay_method` varchar(16) DEFAULT NULL COMMENT 'WECHAT/ALIPAY/CASH/BANK/OFFLINE',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_fba_user` (`user_id`),
  KEY `idx_fba_role` (`role_id`),
  KEY `idx_fba_create` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='权益调整单';

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`,`UPDATE_TIME`,`UPDATE_USER`
)
SELECT * FROM (
  SELECT '2068220000000000101' AS ID,'-1' AS TENANT_ID,'2067110100000000003' AS PARENT_ID,'增加权益' AS TITLE,'financeBenefitAdjustAdd' AS NAME,'financeBenefitAdjustAdd' AS CODE,'BUTTON' AS CATEGORY,NULL AS MODULE,NULL AS MENU_TYPE,NULL AS PATH,NULL AS COMPONENT,NULL AS ICON,NULL AS COLOR,NULL AS VISIBLE,NULL AS DISPLAY_LAYOUT,NULL AS KEEP_LIVE,11 AS SORT_CODE,NULL AS EXT_JSON,'NOT_DELETE' AS DELETE_FLAG,NOW() AS CREATE_TIME,@CU AS CREATE_USER,NOW() AS UPDATE_TIME,@CU AS UPDATE_USER
  UNION ALL SELECT '2068220000000000102','-1','2067110100000000003','减少权益','financeBenefitAdjustDeduct','financeBenefitAdjustDeduct','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,12,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU
  UNION ALL SELECT '2068220000000000103','-1','2067110100000000003','权益调整分页','financeBenefitAdjustPage','financeBenefitAdjustPage','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,13,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU
  UNION ALL SELECT '2068220000000000104','-1','2067110100000000003','权益调整详情','financeBenefitAdjustDetail','financeBenefitAdjustDetail','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,14,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU
) AS src
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` r WHERE r.`ID` = src.ID COLLATE utf8mb4_general_ci);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT * FROM (
  SELECT '2068220000000000301' AS id, '-1' AS tenant, @SUPER AS role_id, '/finance/benefitAdjust/add' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
         '{"apiUrl":"/finance/benefitAdjust/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
  UNION ALL SELECT '2068220000000000302','-1',@SUPER,'/finance/benefitAdjust/deduct','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/deduct","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000303','-1',@SUPER,'/finance/benefitAdjust/page','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000304','-1',@SUPER,'/finance/benefitAdjust/detail','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000305','-1',@SUPER,'/finance/benefitAdjust/roles','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/roles","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000306','-1',@SUPER,'/finance/benefitAdjust/options','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/options","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000311','-1',@BIZ,'/finance/benefitAdjust/add','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000312','-1',@BIZ,'/finance/benefitAdjust/deduct','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/deduct","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000313','-1',@BIZ,'/finance/benefitAdjust/page','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000314','-1',@BIZ,'/finance/benefitAdjust/detail','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000315','-1',@BIZ,'/finance/benefitAdjust/roles','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/roles","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
  UNION ALL SELECT '2068220000000000316','-1',@BIZ,'/finance/benefitAdjust/options','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/benefitAdjust/options","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION` r
  WHERE r.`OBJECT_ID` = src.role_id COLLATE utf8mb4_general_ci
    AND r.`TARGET_ID` = src.api COLLATE utf8mb4_general_ci
    AND r.`CATEGORY` = src.cat COLLATE utf8mb4_general_ci
);

-- 充值菜单 buttonInfo 按 id 追加，不覆盖已有按钮
UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(
    CAST(`EXT_JSON` AS JSON),
    '$.buttonInfo',
    JSON_ARRAY_APPEND(
        COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()),
        '$',
        '2068220000000000101'
    )
)
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067110100000000003'
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2068220000000000101"', '$.buttonInfo'), 0) = 0;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(
    CAST(`EXT_JSON` AS JSON),
    '$.buttonInfo',
    JSON_ARRAY_APPEND(
        COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()),
        '$',
        '2068220000000000102'
    )
)
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067110100000000003'
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2068220000000000102"', '$.buttonInfo'), 0) = 0;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(
    CAST(`EXT_JSON` AS JSON),
    '$.buttonInfo',
    JSON_ARRAY_APPEND(
        COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()),
        '$',
        '2068220000000000103'
    )
)
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067110100000000003'
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2068220000000000103"', '$.buttonInfo'), 0) = 0;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_SET(
    CAST(`EXT_JSON` AS JSON),
    '$.buttonInfo',
    JSON_ARRAY_APPEND(
        COALESCE(JSON_EXTRACT(CAST(`EXT_JSON` AS JSON), '$.buttonInfo'), JSON_ARRAY()),
        '$',
        '2068220000000000104'
    )
)
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067110100000000003'
  AND IFNULL(JSON_CONTAINS(CAST(`EXT_JSON` AS JSON), '"2068220000000000104"', '$.buttonInfo'), 0) = 0;
