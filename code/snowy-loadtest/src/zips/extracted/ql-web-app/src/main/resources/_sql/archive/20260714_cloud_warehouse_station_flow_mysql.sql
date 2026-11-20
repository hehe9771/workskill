-- ============================================================
-- 云仓 · 配送站 · 仓储库存闭环 — P0 基础表结构 + 菜单
-- 日期：2026-07-14
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db := DATABASE();
SET @admin_user := '1543837863788879871';
SET @super_role := '1570687866138206208';
SET @delivery_module := '2067100100000000001';
SET @logistics_module := '2067121500000000001';

-- -------------------- 1) 配送站绑定仓储中心 --------------------
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'delivery_station' AND COLUMN_NAME = 'warehouse_id'),
    'SELECT 1',
    'ALTER TABLE `delivery_station` ADD COLUMN `warehouse_id` varchar(20) DEFAULT NULL COMMENT ''绑定仓储中心ID(logistics_warehouse.id)'' AFTER `user_id`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'delivery_station' AND COLUMN_NAME = 'warehouse_name'),
    'SELECT 1',
    'ALTER TABLE `delivery_station` ADD COLUMN `warehouse_name` varchar(100) DEFAULT NULL COMMENT ''绑定仓储中心名称'' AFTER `warehouse_id`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 2) 商品是否参与云仓 --------------------
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'allow_cloud_stock'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `allow_cloud_stock` char(1) DEFAULT ''N'' COMMENT ''参与云仓体系 Y/N'' AFTER `STATUS`'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- -------------------- 3) 统一流水 --------------------
CREATE TABLE IF NOT EXISTS `cloud_stock_ledger` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `biz_type` varchar(40) NOT NULL COMMENT 'DELIVERY_COMPLETE/REPLENISH_PASS/CLOUD_TO_LOCAL/PURCHASE_IN/REVERT',
  `biz_id` varchar(64) NOT NULL COMMENT '业务单号/幂等键',
  `order_id` varchar(20) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `product_name` varchar(200) DEFAULT NULL,
  `station_id` varchar(20) DEFAULT NULL,
  `warehouse_id` varchar(20) DEFAULT NULL,
  `station_stock_delta` int DEFAULT 0,
  `pending_replenish_delta` int DEFAULT 0,
  `apply_qty_delta` int DEFAULT 0,
  `warehouse_local_delta` int DEFAULT 0,
  `warehouse_cloud_delta` int DEFAULT 0,
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_biz_product` (`biz_type`,`biz_id`,`product_id`,`delete_flag`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='云仓体系库存流水';

-- -------------------- 4) 配送站补货申请 --------------------
CREATE TABLE IF NOT EXISTS `delivery_replenish_apply` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `apply_no` varchar(40) NOT NULL,
  `station_id` varchar(20) NOT NULL,
  `station_name` varchar(100) DEFAULT NULL,
  `warehouse_id` varchar(20) NOT NULL,
  `warehouse_name` varchar(100) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `product_name` varchar(200) DEFAULT NULL,
  `apply_qty` int NOT NULL,
  `status` varchar(20) NOT NULL COMMENT 'PENDING/APPROVED/REJECTED',
  `reject_reason` varchar(500) DEFAULT NULL,
  `audit_time` datetime DEFAULT NULL,
  `audit_user` varchar(20) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_station_status` (`station_id`,`status`),
  KEY `idx_warehouse_status` (`warehouse_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='配送站补货申请';

-- -------------------- 5) 云仓转本地仓 --------------------
CREATE TABLE IF NOT EXISTS `warehouse_cloud_transfer` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `transfer_no` varchar(40) NOT NULL,
  `warehouse_id` varchar(20) NOT NULL,
  `warehouse_name` varchar(100) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `product_name` varchar(200) DEFAULT NULL,
  `qty` int NOT NULL,
  `status` varchar(20) NOT NULL COMMENT 'DONE/CANCELLED',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓储云仓转本地仓';

-- -------------------- 6) 仓储采购补货申请 --------------------
CREATE TABLE IF NOT EXISTS `warehouse_purchase_apply` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `apply_no` varchar(40) NOT NULL,
  `warehouse_id` varchar(20) NOT NULL,
  `warehouse_name` varchar(100) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `product_name` varchar(200) DEFAULT NULL,
  `apply_qty` int NOT NULL,
  `inbound_target` varchar(20) NOT NULL DEFAULT 'CLOUD' COMMENT 'CLOUD/LOCAL',
  `status` varchar(20) NOT NULL COMMENT 'PENDING/APPROVED/REJECTED',
  `reject_reason` varchar(500) DEFAULT NULL,
  `audit_time` datetime DEFAULT NULL,
  `audit_user` varchar(20) DEFAULT NULL,
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(255) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_wh_status` (`warehouse_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='仓储采购补货申请';

-- -------------------- 7) 菜单（2067140110 段，避开供应商 206714010000000000x） --------------------
-- 配送模块
INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000001', '-1', '0', '补货申请', 'deliveryReplenish', 'DlvReplenish', 'MENU', @delivery_module,
  'MENU', '/delivery/replenish', 'delivery/replenish/index', 'plus-circle-outlined', NULL, 'YES', 'YES',
  'YES', 55, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000001');

INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000002', '-1', '0', '补货审核', 'deliveryReplenishAudit', 'DlvReplenishAudit', 'MENU', @delivery_module,
  'MENU', '/delivery/replenishAudit', 'delivery/replenish/audit', 'audit-outlined', NULL, 'YES', 'YES',
  'YES', 56, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000002');

INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000003', '-1', '0', '库存流水', 'deliveryCloudStockLedger', 'DlvCloudLedger', 'MENU', @delivery_module,
  'MENU', '/delivery/cloudStockLedger', 'delivery/cloudStockLedger/index', 'unordered-list-outlined', NULL, 'YES', 'YES',
  'YES', 57, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000003');

-- 物流配送模块
INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000004', '-1', '0', '云仓转本地', 'logisticsCloudTransfer', 'LogisticsCloudXfer', 'MENU', @logistics_module,
  'MENU', '/logistics/cloudTransfer', 'logistics/cloudTransfer/index', 'swap-outlined', NULL, 'YES', 'YES',
  'YES', 9, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000004');

INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000005', '-1', '0', '采购申请', 'logisticsPurchaseApply', 'LogisticsPurApply', 'MENU', @logistics_module,
  'MENU', '/logistics/purchaseApply', 'logistics/purchaseApply/index', 'file-add-outlined', NULL, 'YES', 'YES',
  'YES', 10, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000005');

INSERT INTO `SYS_RESOURCE` (
  `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`,
  `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`,
  `KEEP_LIVE`, `SORT_CODE`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067140110000000006', '-1', '0', '采购审核', 'logisticsPurchaseApplyAudit', 'LogisticsPurApplyAudit', 'MENU', @logistics_module,
  'MENU', '/logistics/purchaseApplyAudit', 'logistics/purchaseApply/audit', 'check-circle-outlined', NULL, 'YES', 'YES',
  'YES', 11, 'NOT_DELETE', NOW(), @admin_user, NOW(), @admin_user
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067140110000000006');

-- -------------------- 8) 超管菜单授权 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000001', '-1', @super_role, '2067140110000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000001","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000001');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000002', '-1', @super_role, '2067140110000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000002","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000002');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000003', '-1', @super_role, '2067140110000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000003","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000003');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000004', '-1', @super_role, '2067140110000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000004","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000004');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000005', '-1', @super_role, '2067140110000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000005","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000005');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110010000006', '-1', @super_role, '2067140110000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067140110000000006","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110010000006');

-- -------------------- 9) API 权限（后续 Controller 路径对齐） --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000001', '-1', @super_role, '/delivery/replenish/page', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000001');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000002', '-1', @super_role, '/delivery/replenish/add', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000002');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000003', '-1', @super_role, '/delivery/replenish/detail', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000003');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000004', '-1', @super_role, '/delivery/replenish/auditPage', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/auditPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000004');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000005', '-1', @super_role, '/delivery/replenish/approve', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/approve","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000005');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000006', '-1', @super_role, '/delivery/replenish/reject', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/replenish/reject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000006');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000007', '-1', @super_role, '/delivery/cloudStockLedger/page', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/cloudStockLedger/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000007');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000008', '-1', @super_role, '/delivery/cloudStockLedger/detail', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/delivery/cloudStockLedger/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000008');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000009', '-1', @super_role, '/logistics/cloudTransfer/page', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/cloudTransfer/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000009');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000010', '-1', @super_role, '/logistics/cloudTransfer/add', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/cloudTransfer/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000010');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000011', '-1', @super_role, '/logistics/cloudTransfer/detail', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/cloudTransfer/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000011');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000012', '-1', @super_role, '/logistics/purchaseApply/page', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000012');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000013', '-1', @super_role, '/logistics/purchaseApply/add', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000013');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000014', '-1', @super_role, '/logistics/purchaseApply/detail', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000014');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000015', '-1', @super_role, '/logistics/purchaseApply/auditPage', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/auditPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000015');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000016', '-1', @super_role, '/logistics/purchaseApply/approve', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/approve","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000016');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067140110020000017', '-1', @super_role, '/logistics/purchaseApply/reject', 'SYS_ROLE_HAS_PERMISSION',
  '{"apiUrl":"/logistics/purchaseApply/reject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067140110020000017');
