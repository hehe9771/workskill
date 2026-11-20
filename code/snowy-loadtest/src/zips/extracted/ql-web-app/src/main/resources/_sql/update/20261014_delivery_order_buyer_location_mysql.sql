-- 配送单记下下单人用户编码和收货坐标，并给订单详情增加修改配送地址权限。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'delivery_local_order';
SET @add_buyer = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_local_order` ADD COLUMN `buyer_cid` int DEFAULT NULL COMMENT ''下单人用户编码'' AFTER `user_id`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'buyer_cid'
);
PREPARE stmt FROM @add_buyer; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_lat = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_local_order` ADD COLUMN `latitude` decimal(10,7) DEFAULT NULL COMMENT ''收货纬度'' AFTER `delivery_address`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'latitude'
);
PREPARE stmt FROM @add_lat; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_lng = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `delivery_local_order` ADD COLUMN `longitude` decimal(10,7) DEFAULT NULL COMMENT ''收货经度'' AFTER `latitude`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'longitude'
);
PREPARE stmt FROM @add_lng; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO SYS_RESOURCE (ID, TENANT_ID, PARENT_ID, TITLE, NAME, CODE, CATEGORY, SORT_CODE, DELETE_FLAG, CREATE_TIME, CREATE_USER, UPDATE_TIME, UPDATE_USER)
SELECT '2068101400000000001', '-1', '2067080100000000002', '修改配送地址', 'orderManageEditDeliveryAddress',
       '/order/manage/editDeliveryAddress', 'BUTTON', 80, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM SYS_RESOURCE WHERE ID = '2068101400000000001');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('s', SUBSTRING(SHA2(CONCAT(r.`OBJECT_ID`, '|/order/manage/editDeliveryAddress'), 256), 1, 19)),
       '-1', r.`OBJECT_ID`, '/order/manage/editDeliveryAddress', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/order/manage/editDeliveryAddress","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM `SYS_RELATION` r
WHERE r.`TARGET_ID` = '/order/manage/detail'
  AND r.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION` x
      WHERE x.`OBJECT_ID` = r.`OBJECT_ID`
        AND x.`TARGET_ID` = '/order/manage/editDeliveryAddress'
        AND x.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2068101400000000001')
WHERE `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND `TARGET_ID` = '2067080100000000002'
  AND `EXT_JSON` IS NOT NULL
  AND JSON_CONTAINS(IFNULL(JSON_EXTRACT(`EXT_JSON`, '$.buttonInfo'), JSON_ARRAY()), '"2068101400000000001"') = 0;
