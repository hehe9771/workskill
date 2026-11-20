-- 仓储采购短流程：自提/配送，待收货；补货申请可驳回
-- 日期：2026-10-14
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

CALL ql_add_column_if_missing('logistics_purchase_order', 'fulfill_mode',
    "varchar(16) NULL COMMENT 'DELIVERY配送/PICKUP自提'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'pickup_station_id',
    "bigint NULL COMMENT '自提配送站ID'");
CALL ql_add_column_if_missing('logistics_purchase_order', 'pickup_station_name',
    "varchar(128) NULL COMMENT '自提配送站名称'");
CALL ql_add_column_if_missing('logistics_purchase_order_item', 'base_barrel_qty',
    "decimal(18,4) NULL COMMENT '一件折合标准桶'");
CALL ql_add_column_if_missing('logistics_purchase_order_item', 'barrel_qty',
    "decimal(18,4) NULL COMMENT '本行标准桶数'");
CALL ql_add_column_if_missing('logistics_station_replenish', 'reject_reason',
    "varchar(255) NULL COMMENT '驳回原因'");
CALL ql_add_column_if_missing('logistics_station_replenish', 'reject_time',
    "datetime NULL COMMENT '驳回时间'");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
