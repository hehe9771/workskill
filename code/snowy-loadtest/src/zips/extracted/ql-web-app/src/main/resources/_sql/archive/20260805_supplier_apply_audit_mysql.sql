-- ============================================================
-- 供应商入驻申请与后台审核：supplier 表扩展 + 审核按钮/API 权限
-- 日期：2026-08-05
-- mysql --host=127.0.0.1 --port=3306 --user=root --password=123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260805_supplier_apply_audit_mysql.sql
-- ============================================================
SET NAMES utf8mb4;

SET @CU = '1543837863788879871';

-- -------------------- supplier 表：审核态字段（幂等） --------------------
SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'audit_status'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `supplier` ADD COLUMN `audit_status` varchar(20) NOT NULL DEFAULT ''APPROVED'' COMMENT ''PENDING/APPROVED/REJECTED'' AFTER `status`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'audit_remark'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `supplier` ADD COLUMN `audit_remark` varchar(500) NULL COMMENT ''驳回原因'' AFTER `audit_status`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'apply_user_id'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `supplier` ADD COLUMN `apply_user_id` varchar(20) NULL COMMENT ''C端申请人'' AFTER `audit_remark`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'apply_source'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `supplier` ADD COLUMN `apply_source` varchar(20) NULL COMMENT ''CLIENT/ADMIN'' AFTER `apply_user_id`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'apply_time'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `supplier` ADD COLUMN `apply_time` datetime NULL COMMENT ''最近申请时间'' AFTER `apply_source`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- -------------------- 索引（幂等） --------------------
SET @idx_exists := (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND INDEX_NAME = 'idx_supplier_apply_user'
);
SET @idx_ddl := IF(@idx_exists = 0,
    'CREATE INDEX `idx_supplier_apply_user` ON `supplier` (`apply_user_id`)',
    'SELECT 1');
PREPARE idx_stmt FROM @idx_ddl;
EXECUTE idx_stmt;
DEALLOCATE PREPARE idx_stmt;

SET @idx_exists := (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND INDEX_NAME = 'idx_supplier_audit_status'
);
SET @idx_ddl := IF(@idx_exists = 0,
    'CREATE INDEX `idx_supplier_audit_status` ON `supplier` (`audit_status`)',
    'SELECT 1');
PREPARE idx_stmt FROM @idx_ddl;
EXECUTE idx_stmt;
DEALLOCATE PREPARE idx_stmt;

-- -------------------- 按钮：父菜单供应商列表 ID=2067140100000000002，模块=2067140100000000001 --------------------
INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067160100000000013', '-1', '2067140100000000002', '审核', NULL, 'supplierSupplierAudit', 'BUTTON', '2067140100000000001', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, 13, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067160100000000013');

-- -------------------- API 权限：superAdmin=1570687866138206208, bizAdmin=1570687866138206209 --------------------
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067130600000000312' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/supplier/supplier/audit' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/supplier/supplier/audit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067130600000000', LPAD(312 + ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` = '/supplier/supplier/audit'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );

-- -------------------- 角色按钮授权：追加审核按钮到供应商列表 menu buttonInfo（幂等，MySQL 8 JSON） --------------------
SET @MENU_LIST = '2067140100000000002';
SET @BTN_AUDIT = '2067160100000000013';
SET @SUPER_ROLE = '1570687866138206208';
SET @BIZ_ROLE = '1570687866138206209';

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', @BTN_AUDIT)
WHERE BINARY `OBJECT_ID` = @SUPER_ROLE
  AND BINARY `TARGET_ID` = @MENU_LIST
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND JSON_SEARCH(`EXT_JSON`, 'one', @BTN_AUDIT, NULL, '$.buttonInfo') IS NULL;

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', @BTN_AUDIT)
WHERE BINARY `OBJECT_ID` = @BIZ_ROLE
  AND BINARY `TARGET_ID` = @MENU_LIST
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND JSON_SEARCH(`EXT_JSON`, 'one', @BTN_AUDIT, NULL, '$.buttonInfo') IS NULL;
