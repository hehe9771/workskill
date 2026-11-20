-- ============================================================
-- 云仓库存配送方式：字典 CLOUD_STOCK + shop_order 仓储快照 + 发货权限
-- 日期：2026-08-08
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

-- 1) 字典 CLOUD_STOCK
SET @DM_PARENT = (SELECT ID FROM (
  SELECT ID FROM DEV_DICT WHERE DICT_VALUE = 'DELIVERY_MODE' AND PARENT_ID = '0' LIMIT 1
) t);
INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`)
SELECT '2068080800000000601', '-1', @DM_PARENT, '云仓库存', 'CLOUD_STOCK', 'default', 'cloudStockMode', 'BIZ', 40, 'NOT_DELETE', NOW()
FROM DUAL WHERE @DM_PARENT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM DEV_DICT WHERE PARENT_ID = @DM_PARENT AND DICT_VALUE = 'CLOUD_STOCK');

-- 2) shop_order.warehouse_id / warehouse_name
DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_column_if_missing('shop_order', 'warehouse_id',
    "varchar(20) NULL COMMENT '云仓目标仓储中心ID' AFTER `station_name`");
CALL ql_add_column_if_missing('shop_order', 'warehouse_name',
    "varchar(100) NULL COMMENT '云仓目标仓储中心名称' AFTER `warehouse_id`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

-- 3) 超管权限 shipToCloudWarehouse
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068080800000000701', '-1', '1570687866138206208', '/order/manage/shipToCloudWarehouse',
       'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/order/manage/shipToCloudWarehouse","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID`='1570687866138206208'
    AND `TARGET_ID`='/order/manage/shipToCloudWarehouse'
    AND `CATEGORY`='SYS_ROLE_HAS_PERMISSION'
);
