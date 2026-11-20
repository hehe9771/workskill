-- 仓储中心、配送站单独的桶/件超出库存可下单数量。没有行时用 logistics_unit_order_allowance。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `logistics_unit_order_allowance_site` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `owner_type` varchar(20) NOT NULL COMMENT 'WAREHOUSE 仓储中心 / STATION 配送站',
  `owner_id` bigint NOT NULL COMMENT '仓储中心或配送站ID',
  `barrel_qty` int NOT NULL DEFAULT 0 COMMENT '桶装可超出数量',
  `piece_qty` int NOT NULL DEFAULT 0 COMMENT '件装可超出数量',
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_allowance_site_owner` (`owner_type`, `owner_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='站点桶件超出库存可下单阈值';

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,SORT_CODE,DELETE_FLAG,CREATE_TIME,CREATE_USER,UPDATE_TIME,UPDATE_USER)
SELECT '2068100800000000001','-1','2067120200000000008','站点阈值查询','logisticsThresholdSiteAllowance','logisticsThresholdSiteAllowance','BUTTON',4,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2068100800000000001');
INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,SORT_CODE,DELETE_FLAG,CREATE_TIME,CREATE_USER,UPDATE_TIME,UPDATE_USER)
SELECT '2068100800000000002','-1','2067120200000000008','站点阈值保存','logisticsThresholdSiteSave','logisticsThresholdSiteSave','BUTTON',5,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2068100800000000002');
INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,SORT_CODE,DELETE_FLAG,CREATE_TIME,CREATE_USER,UPDATE_TIME,UPDATE_USER)
SELECT '2068100800000000003','-1','2067120200000000008','站点阈值恢复统一','logisticsThresholdSiteClear','logisticsThresholdSiteClear','BUTTON',6,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2068100800000000003');

-- SYS_RELATION.ID 是 varchar(20)。主键由角色 ID 和权限路径的 SHA2 前 19 位加前缀 s 组成，三条权限互不重复，重跑也不会从 1 再编号。测试库没有 MD5 函数，所以用 SHA2。已插入的行靠 NOT EXISTS 跳过，不改写。
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('s', SUBSTRING(SHA2(CONCAT(r.`OBJECT_ID`, '|/logistics/threshold/siteAllowance'), 256), 1, 19)), '-1', r.`OBJECT_ID`, '/logistics/threshold/siteAllowance', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/logistics/threshold/siteAllowance","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM `SYS_RELATION` r
WHERE r.`TARGET_ID` = '/logistics/threshold/saveBatch'
  AND r.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION` x
      WHERE x.`OBJECT_ID` = r.`OBJECT_ID`
        AND x.`TARGET_ID` = '/logistics/threshold/siteAllowance'
        AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('s', SUBSTRING(SHA2(CONCAT(r.`OBJECT_ID`, '|/logistics/threshold/siteAllowance/save'), 256), 1, 19)), '-1', r.`OBJECT_ID`, '/logistics/threshold/siteAllowance/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/logistics/threshold/siteAllowance/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM `SYS_RELATION` r
WHERE r.`TARGET_ID` = '/logistics/threshold/saveBatch'
  AND r.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION` x
      WHERE x.`OBJECT_ID` = r.`OBJECT_ID`
        AND x.`TARGET_ID` = '/logistics/threshold/siteAllowance/save'
        AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('s', SUBSTRING(SHA2(CONCAT(r.`OBJECT_ID`, '|/logistics/threshold/siteAllowance/clear'), 256), 1, 19)), '-1', r.`OBJECT_ID`, '/logistics/threshold/siteAllowance/clear', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/logistics/threshold/siteAllowance/clear","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM `SYS_RELATION` r
WHERE r.`TARGET_ID` = '/logistics/threshold/saveBatch'
  AND r.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION` x
      WHERE x.`OBJECT_ID` = r.`OBJECT_ID`
        AND x.`TARGET_ID` = '/logistics/threshold/siteAllowance/clear'
        AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2068100800000000001')
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067120200000000008'
  AND JSON_TYPE(JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo')) = 'ARRAY'
  AND JSON_SEARCH(`EXT_JSON`, 'one', '2068100800000000001', NULL, '$.buttonInfo') IS NULL;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2068100800000000002')
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067120200000000008'
  AND JSON_TYPE(JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo')) = 'ARRAY'
  AND JSON_SEARCH(`EXT_JSON`, 'one', '2068100800000000002', NULL, '$.buttonInfo') IS NULL;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2068100800000000003')
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067120200000000008'
  AND JSON_TYPE(JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo')) = 'ARRAY'
  AND JSON_SEARCH(`EXT_JSON`, 'one', '2068100800000000003', NULL, '$.buttonInfo') IS NULL;
