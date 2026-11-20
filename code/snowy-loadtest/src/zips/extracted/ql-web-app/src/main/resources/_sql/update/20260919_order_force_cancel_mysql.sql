-- 强制取消：售后单扩展字段 + 订单管理按钮
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @tbl = 'shop_order_refund';
SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `source` varchar(32) DEFAULT NULL COMMENT ''来源 FORCE_CANCEL''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'source'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `refund_target_user_id` bigint DEFAULT NULL COMMENT ''退款对象用户''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'refund_target_user_id'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `refund_method` varchar(32) DEFAULT NULL COMMENT ''ORIGINAL/REFUND_GOLD/HOLD''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'refund_method'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `internal_remark` varchar(500) DEFAULT NULL COMMENT ''内部备注''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'internal_remark'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `lottery_holder_user_id` bigint DEFAULT NULL COMMENT ''持奖人快照''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'lottery_holder_user_id'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `lottery_clawed` char(1) NOT NULL DEFAULT ''N'' COMMENT ''中奖已追回''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'lottery_clawed'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_col = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `shop_order_refund` ADD COLUMN `channel_refunded` char(1) NOT NULL DEFAULT ''N'' COMMENT ''通道已原路退''',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = @tbl AND COLUMN_NAME = 'channel_refunded'
);
PREPARE stmt FROM @add_col; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @CU = '1543837863788879871';
SET @SUPER_ROLE = '1570687866138206208';
SET @ORDER_MANAGE_MENU = '2067080100000000002';
SET @BTN = '2069191000000001701';
SET @API = '/order/manage/forceCancel';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
    `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @BTN, '-1', @ORDER_MANAGE_MENU, '强制取消', 'orderManageForceCancel', @API,
       'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 8, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RESOURCE`
    WHERE `PARENT_ID` = @ORDER_MANAGE_MENU AND `CODE` = @API AND `DELETE_FLAG` = 'NOT_DELETE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2069191000000001711', '-1', @SUPER_ROLE, @API, 'SYS_ROLE_HAS_PERMISSION',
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
