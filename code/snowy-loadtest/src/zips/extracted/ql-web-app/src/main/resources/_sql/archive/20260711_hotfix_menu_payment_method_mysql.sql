-- 热修复：菜单乱码 + biz_role.payment_method 缺失
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 确保过程存在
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

CALL ql_add_column_if_missing('biz_role', 'payment_method', "varchar(32) DEFAULT NULL COMMENT '支付方式 wechat/alipay/cash/balance/bank' AFTER `received_amount`");

UPDATE `SYS_RESOURCE`
SET `TITLE` = CONVERT(UNHEX('E58886E789B2E69D83E9878DE9858DE7BDAA') USING utf8mb4),
    `UPDATE_TIME` = NOW()
WHERE `ID` = '2067110200000000012';
