SET NAMES utf8mb4;
USE `ql-cloud-ent`;
SET @CU = '1543837863788879871';

-- C-end payment method switches are controlled per client scene; upsert rows without soft deletion.
CREATE TABLE IF NOT EXISTS `pay_client_method_switch` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户id',
  `pay_method` varchar(32) NOT NULL COMMENT 'PAY_METHOD code',
  `pay_scene` varchar(32) NOT NULL COMMENT 'PAY_SCENE client code',
  `enabled` tinyint NOT NULL DEFAULT 0 COMMENT '1 enabled, 0 disabled',
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_method_scene` (`pay_method`, `pay_scene`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='C-end payment method scene switch';

-- Upsert the scene matrix without soft-deleting existing rows.
-- MySQL 5.7-safe helper: alter only when the column is missing.
DROP PROCEDURE IF EXISTS `ql_add_c_end_pay_switch_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_c_end_pay_switch_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = p_table
          AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT(
            'ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition
        );
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

CALL ql_add_c_end_pay_switch_column_if_missing(
    'shop_order',
    'balance_deduct_amount',
    "decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT 'Balance amount deducted in mixed payment' AFTER `pay_amount`"
);
CALL ql_add_c_end_pay_switch_column_if_missing(
    'shop_order',
    'pay_scene',
    "varchar(32) DEFAULT NULL COMMENT 'Client payment scene' AFTER `balance_deduct_amount`"
);
CALL ql_add_c_end_pay_switch_column_if_missing(
    'shop_order_refund',
    'channel_refund_amount',
    "decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT 'Channel refund amount for this order' AFTER `refund_amount`"
);
CALL ql_add_c_end_pay_switch_column_if_missing(
    'shop_order_refund',
    'balance_refund_amount',
    "decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT 'Balance refund amount for this order' AFTER `channel_refund_amount`"
);

-- Default enabled matrix:
--                 MINI_PROGRAM WECHAT_H5 H5 APP PC AUTH_CODE
-- BALANCE                    1         1  1   1  1         0
-- WECHAT                     1         1  1   1  1         1
-- ALIPAY                     1         1  1   1  1         1
-- Third-party payment methods are upserted dynamically when the matrix loads.
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000101', 'BALANCE', 'MINI_PROGRAM', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'MINI_PROGRAM'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000102', 'BALANCE', 'WECHAT_H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'WECHAT_H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000103', 'BALANCE', 'H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000104', 'BALANCE', 'APP', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'APP'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000105', 'BALANCE', 'PC', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'PC'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000106', 'BALANCE', 'AUTH_CODE', 0, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'BALANCE' AND `pay_scene` = 'AUTH_CODE'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000107', 'WECHAT', 'MINI_PROGRAM', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'MINI_PROGRAM'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000108', 'WECHAT', 'WECHAT_H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'WECHAT_H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000109', 'WECHAT', 'H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000110', 'WECHAT', 'APP', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'APP'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000111', 'WECHAT', 'PC', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'PC'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000112', 'WECHAT', 'AUTH_CODE', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'WECHAT' AND `pay_scene` = 'AUTH_CODE'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000113', 'ALIPAY', 'MINI_PROGRAM', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'MINI_PROGRAM'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000114', 'ALIPAY', 'WECHAT_H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'WECHAT_H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000115', 'ALIPAY', 'H5', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'H5'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000116', 'ALIPAY', 'APP', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'APP'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000117', 'ALIPAY', 'PC', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'PC'
);
INSERT INTO `pay_client_method_switch`
    (`id`, `pay_method`, `pay_scene`, `enabled`, `delete_flag`, `create_time`, `create_user`)
SELECT '2068121300000000118', 'ALIPAY', 'AUTH_CODE', 1, 'NOT_DELETE', NOW(), @CU
WHERE NOT EXISTS (
    SELECT 1 FROM `pay_client_method_switch`
    WHERE `pay_method` = 'ALIPAY' AND `pay_scene` = 'AUTH_CODE'
);

DROP PROCEDURE IF EXISTS `ql_add_c_end_pay_switch_column_if_missing`;
