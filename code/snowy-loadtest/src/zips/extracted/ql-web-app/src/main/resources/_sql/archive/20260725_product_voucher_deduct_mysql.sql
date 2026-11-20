-- 商品：是否允许抵扣券抵扣 + 最大抵扣比例
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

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

CALL ql_add_column_if_missing('shop_product', 'allow_voucher_deduct',
    "varchar(1) DEFAULT 'N' COMMENT '是否允许抵扣券抵扣Y/N' AFTER `health_consume`");
CALL ql_add_column_if_missing('shop_product', 'max_voucher_deduct_ratio',
    "int DEFAULT NULL COMMENT '最大抵扣比例%(1-100)，allow_voucher_deduct=Y时有效' AFTER `allow_voucher_deduct`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
