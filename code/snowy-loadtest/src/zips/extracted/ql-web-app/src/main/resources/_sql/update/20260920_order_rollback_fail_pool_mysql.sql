-- 回退发货：delivery 撤销列 + 强制取消失败池列 + 回退按钮
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_delivery';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_delivery` ADD COLUMN `revoked` char(1) NOT NULL DEFAULT ''N'' COMMENT ''已撤销 Y/N''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'revoked'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_delivery` ADD COLUMN `revoke_time` datetime DEFAULT NULL COMMENT ''撤销时间''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'revoke_time'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_delivery` ADD COLUMN `revoke_reason` varchar(500) DEFAULT NULL COMMENT ''撤销原因''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'revoke_reason'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @tbl = 'shop_order_refund';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `last_fail_step` varchar(32) DEFAULT NULL COMMENT ''失败步骤 LOTTERY/CHANNEL/CREDIT''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'last_fail_step'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `last_fail_reason` varchar(500) DEFAULT NULL COMMENT ''失败原因''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'last_fail_reason'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `last_fail_time` datetime DEFAULT NULL COMMENT ''失败时间''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'last_fail_time'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `credit_refunded` char(1) NOT NULL DEFAULT ''N'' COMMENT ''入账已成功''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'credit_refunded'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';
SET @ORDER_MANAGE_MENU = '2067080100000000002';
SET @BTN = '2069202000000001801';
SET @API = '/order/manage/rollbackShip';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @BTN, '-1', @ORDER_MANAGE_MENU, '回退发货', 'orderManageRollbackShip', @API,
       'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 9, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE`
    WHERE `PARENT_ID` = @ORDER_MANAGE_MENU AND `CODE` = @API AND `DELETE_FLAG` = 'NOT_DELETE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2069202000000001811', '-1', @SUPER_ROLE, @API, 'SYS_ROLE_HAS_PERMISSION',
       JSON_OBJECT('apiUrl', @API, 'scopeCategory', 'SCOPE_ALL', 'scopeDefineOrgIdList', JSON_ARRAY())
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @API AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_OBJECT(
    'menuId', @ORDER_MANAGE_MENU,
    'buttonInfo', (
        SELECT IFNULL(JSON_ARRAYAGG(b.`ID`), JSON_ARRAY())
        FROM `SYS_RESOURCE` b
        WHERE b.`PARENT_ID` = @ORDER_MANAGE_MENU
          AND b.`CATEGORY` = 'BUTTON'
          AND b.`DELETE_FLAG` = 'NOT_DELETE'
    )
)
WHERE `OBJECT_ID` = @SUPER_ROLE
  AND `TARGET_ID` = @ORDER_MANAGE_MENU
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE';
