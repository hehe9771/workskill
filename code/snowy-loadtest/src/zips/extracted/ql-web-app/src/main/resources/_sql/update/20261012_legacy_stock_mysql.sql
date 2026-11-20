-- ============================================================
-- 历史库存：表结构、采购限额规则、权限按钮
-- 日期：2026-10-12
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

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

CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_stock_qty',
    "int NULL COMMENT '历史结余，快照后不变'");
CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_write_off_qty',
    "int NULL COMMENT '历史累计总核销'");
CALL ql_add_column_if_missing('delivery_station_product_stock', 'legacy_snapshot_time',
    "datetime NULL COMMENT '历史库存快照时间'");
CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_qty',
    "int NULL COMMENT '还可使用的历史结余'");
CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_locked_qty',
    "int NOT NULL DEFAULT 0 COMMENT '历史结余锁定'");
CALL ql_add_column_if_missing('logistics_warehouse_inventory', 'legacy_snapshot_time',
    "datetime NULL COMMENT '历史库存快照时间'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'legacy_stock_apply',
    "char(1) NOT NULL DEFAULT 'N' COMMENT 'Y历史库存申请'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'legacy_lock_state',
    "varchar(16) NOT NULL DEFAULT 'NONE' COMMENT 'NONE/LOCKED/RELEASED/CONSUMED'");
CALL ql_add_column_if_missing('logistics_purchase_order_item', 'legacy_locked_qty',
    "int NOT NULL DEFAULT 0 COMMENT '尚未消耗也未返还的锁定量'");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

CREATE TABLE IF NOT EXISTS `logistics_legacy_replenish_rule` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `cutover_time` datetime DEFAULT NULL COMMENT '切换时间',
  `min_barrel` int NOT NULL DEFAULT 500 COMMENT '每批最低桶数',
  `max_barrel` int DEFAULT NULL COMMENT '每批最高桶数，空则禁止历史补货',
  `delete_flag` varchar(16) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 历史补货规则按钮（挂在配置采购商品菜单下）
INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067101200000000801', '-1', '2067121600000000007', '历史补货规则详情', NULL, 'logisticsLegacyReplenishRuleDetail', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067101200000000802', '-1', '2067121600000000007', '历史补货规则保存', NULL, 'logisticsLegacyReplenishRuleSave', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 5, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'),
('2067101200000000803', '-1', '2067121600000000007', '历史补货规则快照', NULL, 'logisticsLegacyReplenishRuleSnapshot', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 6, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067101200000000811', '-1', '1570687866138206208', '/logistics/legacyReplenishRule/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/legacyReplenishRule/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067101200000000812', '-1', '1570687866138206208', '/logistics/legacyReplenishRule/save', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/legacyReplenishRule/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067101200000000813', '-1', '1570687866138206208', '/logistics/legacyReplenishRule/snapshot', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/logistics/legacyReplenishRule/snapshot","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
