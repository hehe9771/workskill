-- ============================================================
-- 长沙快递订单推送淼达（爱家）：shop_order / shop_product_sku 字段 + 推送日志表
-- 日期：2026-09-27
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

CALL ql_add_column_if_missing('shop_order', 'miaoda_order_no',
    "varchar(64) NULL COMMENT '爱家单号'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_order_id',
    "varchar(64) NULL COMMENT '爱家单ID'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_push_status',
    "varchar(8) NULL COMMENT '1成功 2失败'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_push_time',
    "datetime NULL COMMENT '最近推送时间'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_last_error',
    "varchar(500) NULL COMMENT '最近失败原因'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_remote_status',
    "varchar(16) NULL COMMENT '对方状态 1/2/3/4 或 ND/ID/YF/AR/YC'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_sign_type',
    "varchar(8) NULL COMMENT '签收类型'");
CALL ql_add_column_if_missing('shop_order', 'miaoda_sign_images',
    "varchar(2000) NULL COMMENT '签收图片，逗号分隔'");

CALL ql_add_column_if_missing('shop_product_sku', 'miaoda_item_code',
    "varchar(64) NULL COMMENT '爱家商品编码'");
CALL ql_add_column_if_missing('shop_product_sku', 'miaoda_sku_barcode',
    "varchar(64) NULL COMMENT '爱家SKU条码'");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

CREATE TABLE IF NOT EXISTS `shop_order_miaoda_log` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `order_id` bigint NOT NULL COMMENT '订单ID',
    `action` varchar(16) NOT NULL COMMENT 'PUSH/CANCEL/QUERY/CALLBACK',
    `request_body` mediumtext COMMENT '请求体',
    `response_body` mediumtext COMMENT '响应体',
    `success_flag` varchar(1) DEFAULT NULL COMMENT 'Y/N',
    `error_message` varchar(500) DEFAULT NULL COMMENT '错误信息',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_miaoda_log_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单淼达推送日志';
