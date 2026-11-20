-- 配送超时预警分钟数：盟主配送单待配送/配送中超过该时长即提示超时。全公司共用，放在阈值配置同一行。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'logistics_unit_order_allowance';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `logistics_unit_order_allowance` ADD COLUMN `delivery_timeout_minutes` int NOT NULL DEFAULT 30 COMMENT ''配送超时预警分钟数'' AFTER `station_piece_qty`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'delivery_timeout_minutes'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO SYS_RESOURCE (ID,TENANT_ID,PARENT_ID,TITLE,NAME,CODE,CATEGORY,SORT_CODE,DELETE_FLAG,CREATE_TIME,CREATE_USER,UPDATE_TIME,UPDATE_USER)
SELECT '2068101200000000001','-1','2067120200000000008','配送超时保存','logisticsThresholdDeliveryTimeoutSave','logisticsThresholdDeliveryTimeoutSave','BUTTON',7,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID='2068101200000000001');

-- 已有「阈值保存」权限的角色同时获得配送超时保存权限。主键规则同 20261008_logistics_unit_order_allowance_site_mysql.sql。
-- 同一角色可能有多条 saveBatch 权限行，先按角色去重，否则同一条 INSERT 内主键重复。
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('s', SUBSTRING(SHA2(CONCAT(r.`OBJECT_ID`, '|/logistics/threshold/deliveryTimeout/save'), 256), 1, 19)), '-1', r.`OBJECT_ID`, '/logistics/threshold/deliveryTimeout/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/logistics/threshold/deliveryTimeout/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM (
    SELECT DISTINCT `OBJECT_ID` FROM `SYS_RELATION`
    WHERE `TARGET_ID` = '/logistics/threshold/saveBatch'
      AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
) r
WHERE NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION` x
      WHERE x.`OBJECT_ID` = r.`OBJECT_ID`
        AND x.`TARGET_ID` = '/logistics/threshold/deliveryTimeout/save'
        AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2068101200000000001')
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE', 'SYS_USER_HAS_RESOURCE')
  AND `TARGET_ID` = '2067120200000000008'
  AND JSON_TYPE(JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo')) = 'ARRAY'
  AND JSON_SEARCH(`EXT_JSON`, 'one', '2068101200000000001', NULL, '$.buttonInfo') IS NULL;
