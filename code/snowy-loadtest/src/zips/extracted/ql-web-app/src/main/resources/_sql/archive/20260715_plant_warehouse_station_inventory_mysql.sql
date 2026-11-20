-- ============================================================
-- 水厂 / 仓储 / 配送站库存能力补齐
-- 日期：2026-07-15
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db := DATABASE();
SET @admin_user := '1543837863788879871';
SET @super_role := '1570687866138206208';
SET @logistics_module := '2067121500000000001';

-- -------------------- 1) 水厂生产批次 --------------------
CREATE TABLE IF NOT EXISTS `logistics_plant_production_batch` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `plan_id` varchar(20) NOT NULL COMMENT '采购计划ID',
  `plan_no` varchar(64) DEFAULT NULL COMMENT '采购计划单号',
  `plant_id` varchar(20) NOT NULL COMMENT '水厂ID',
  `plant_name` varchar(100) DEFAULT NULL COMMENT '水厂名称',
  `product_id` varchar(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(200) DEFAULT NULL COMMENT '商品名称',
  `batch_no` varchar(64) NOT NULL COMMENT '批次号',
  `quantity` int NOT NULL COMMENT '入库数量',
  `produce_time` datetime NOT NULL COMMENT '生产时间',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_plant_product` (`plant_id`, `product_id`),
  KEY `idx_plan` (`plan_id`),
  UNIQUE KEY `uk_plant_batch_delete` (`plant_id`, `batch_no`, `delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水厂生产批次';

-- -------------------- 2) 水厂库存流水 --------------------
CREATE TABLE IF NOT EXISTS `logistics_plant_stock_ledger` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `plant_id` varchar(20) NOT NULL COMMENT '水厂ID',
  `product_id` varchar(20) NOT NULL COMMENT '商品ID',
  `product_name` varchar(200) DEFAULT NULL COMMENT '商品名称',
  `change_qty` int NOT NULL COMMENT '变动数量，入库/回滚为正，扣减为负',
  `balance_after` int NOT NULL COMMENT '变动后余额',
  `biz_type` varchar(40) NOT NULL COMMENT 'PRODUCE_IN/PO_DEDUCT/PO_ROLLBACK',
  `biz_id` varchar(64) NOT NULL COMMENT '批次ID或采购订单ID',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_plant_product_time` (`plant_id`, `product_id`, `create_time`),
  KEY `idx_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='水厂库存流水';

-- -------------------- 3) 水厂库存唯一约束 --------------------
SET @sql := (
  SELECT IF(
    EXISTS(
      SELECT 1 FROM information_schema.STATISTICS
      WHERE TABLE_SCHEMA = @db
        AND TABLE_NAME = 'logistics_plant_inventory'
        AND INDEX_NAME = 'uk_plant_product_delete'
    ),
    'SELECT 1',
    'ALTER TABLE `logistics_plant_inventory` ADD UNIQUE KEY `uk_plant_product_delete` (`plant_id`, `product_id`, `delete_flag`)'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 4) 菜单与按钮 --------------------
INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067150100000000001', '-1', '0', '水厂库存', 'logisticsPlantInventory', 'LogisticsPlantInventory', 'MENU', @logistics_module,
  'MENU', '/logistics/plantInventory', 'logistics/plantInventory/index', 'database-outlined', NULL, 'YES', 'YES',
  'YES', 12, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067150100000000001');

INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067150100000000011', '-1', '2067150100000000001', '水厂库存分页', NULL, 'logisticsPlantInventoryPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user),
('2067150100000000012', '-1', '2067150100000000001', '生产批次入库', NULL, 'logisticsPlantInventoryProduceBatch', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user),
('2067150100000000013', '-1', '2067150100000000001', '生产批次列表', NULL, 'logisticsPlantInventoryBatchPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user),
('2067150100000000014', '-1', '2067150100000000001', '水厂库存流水', NULL, 'logisticsPlantInventoryLedgerPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user),
('2067150100000000015', '-1', '2067120200000004', '水厂库存入口', NULL, 'logisticsPlantInventoryPage', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user),
('2067150100000000016', '-1', '2067120200000001', '水厂拒绝', NULL, 'logisticsPurchaseOrderPlantReject', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 9, NULL, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user);

-- 修正上方兼容旧脚本可能使用的 19 位父级ID格式
UPDATE `SYS_RESOURCE` SET `PARENT_ID` = '2067120200000000004' WHERE `ID` = '2067150100000000015';
UPDATE `SYS_RESOURCE` SET `PARENT_ID` = '2067120200000000001' WHERE `ID` = '2067150100000000016';

-- -------------------- 5) 超管菜单/按钮授权 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067150100000000101', '-1', @super_role, '2067150100000000001', 'SYS_ROLE_HAS_RESOURCE',
  '{"menuId":"2067150100000000001","buttonInfo":["2067150100000000011","2067150100000000012","2067150100000000013","2067150100000000014"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067150100000000101');

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2067120200000000004","buttonInfo":["2067120500000000001","2067120500000000002","2067120500000000003","2067120500000000004","2067120500000000005","2067150100000000015"]}'
WHERE `ID` = '2067120400000000012';

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2067120200000000001","buttonInfo":["2067120300000000001","2067120300000000002","2067120300000000003","2067120300000000004","2067120300000000005","2067120300000000006","2067120520000000001","2067120520000000002","2067120540000000001","2067120540000000002","2067120540000000003","2067120540000000004","2067120540000000005","2067120540000000006","2067120540000000007","2067120540000000008","2067150100000000016"]}'
WHERE `ID` = '2067120400000000002';

-- -------------------- 6) API 权限 --------------------
INSERT IGNORE INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067150100000000201', '-1', '1570687866138206208', '/logistics/plantInventory/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/plantInventory/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000202', '-1', '1570687866138206208', '/logistics/plantInventory/ledgerPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/plantInventory/ledgerPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000203', '-1', '1570687866138206208', '/logistics/plantInventory/batchPage', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/plantInventory/batchPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000204', '-1', '1570687866138206208', '/logistics/plantInventory/produceBatch', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/plantInventory/produceBatch","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000205', '-1', '1570687866138206208', '/logistics/purchaseOrder/plantReject', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/purchaseOrder/plantReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000206', '-1', '1570687866138206208', '/delivery/cloudStockLedger/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/cloudStockLedger/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067150100000000207', '-1', '1570687866138206208', '/delivery/replenish/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/delivery/replenish/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
