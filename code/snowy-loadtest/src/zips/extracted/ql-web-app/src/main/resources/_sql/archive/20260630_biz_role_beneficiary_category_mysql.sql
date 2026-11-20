-- 招商角色：关联受益方 + 简化层级（股东/代理/服务商/推广商）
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

CALL ql_add_column_if_missing('biz_role', 'beneficiary_code', "varchar(64) DEFAULT NULL COMMENT '关联受益方编码' AFTER `level_id`");
CALL ql_add_column_if_missing('biz_role', 'role_category', "varchar(32) DEFAULT NULL COMMENT '层级分类 shareholder/agent/provider/promoter' AFTER `beneficiary_code`");

DROP PROCEDURE IF EXISTS `ql_add_index_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_index_if_missing`(
    IN p_table VARCHAR(64),
    IN p_index VARCHAR(64),
    IN p_columns TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND INDEX_NAME = p_index
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD KEY `', p_index, '` (', p_columns, ')');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_index_if_missing('biz_role', 'idx_biz_role_beneficiary', '`beneficiary_code`');
CALL ql_add_index_if_missing('biz_role', 'idx_biz_role_category', '`role_category`');

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DROP PROCEDURE IF EXISTS `ql_add_index_if_missing`;

UPDATE `biz_role` SET `role_category` = 'shareholder'
WHERE `role_category` IS NULL AND (`type_id` = '2067200100000000001' OR `level_id` = '2067200200000000001');

UPDATE `biz_role` SET `role_category` = 'provider'
WHERE `role_category` IS NULL AND `level_id` = '2067200200000000009';

UPDATE `biz_role` SET `role_category` = 'promoter'
WHERE `role_category` IS NULL AND `level_id` = '2067200200000000010';

UPDATE `biz_role` SET `role_category` = 'agent'
WHERE `role_category` IS NULL AND `type_id` = '2067200100000000004';

UPDATE `biz_role` SET `beneficiary_code` = 'shareholder'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'shareholder';

UPDATE `biz_role` SET `beneficiary_code` = 'providerA'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'promoter';

UPDATE `biz_role` SET `beneficiary_code` = 'providerB'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'provider';

UPDATE `biz_role` SET `beneficiary_code` = 'agentDistrict'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'agent' AND `level_id` = '2067200200000000007';

UPDATE `biz_role` SET `beneficiary_code` = 'agentCity'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'agent' AND `level_id` = '2067200200000000006';

UPDATE `biz_role` SET `beneficiary_code` = 'agentProvince'
WHERE `beneficiary_code` IS NULL AND `role_category` = 'agent' AND `level_id` = '2067200200000000005';
