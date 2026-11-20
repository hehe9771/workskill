-- F2: freight template + rules + label placeholder
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

SET @col_exists = (SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'freight_template_id');
SET @sql = IF(@col_exists = 0,
    'ALTER TABLE `shop_product` ADD COLUMN `freight_template_id` varchar(20) DEFAULT NULL AFTER `delivery_mode`',
    'SELECT 1');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `delivery_freight_template` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `template_name` varchar(128) NOT NULL,
    `charge_method` varchar(16) DEFAULT 'PIECE',
    `free_flag` varchar(8) NOT NULL,
    `sort_code` int DEFAULT 0,
    `status` varchar(16) DEFAULT 'ENABLE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `delivery_freight_rule` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `template_id` varchar(20) NOT NULL,
    `region` varchar(512) DEFAULT NULL,
    `first_qty` decimal(10,2) DEFAULT 1.00,
    `first_fee` decimal(10,2) DEFAULT 0.00,
    `additional_qty` decimal(10,2) DEFAULT 1.00,
    `additional_fee` decimal(10,2) DEFAULT 0.00,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_template_id` (`template_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `delivery_label_setting` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `setting_name` varchar(128) NOT NULL,
    `express_id` varchar(20) DEFAULT NULL,
    `partner_id` varchar(128) DEFAULT NULL,
    `partner_key` varchar(256) DEFAULT NULL,
    `net` varchar(128) DEFAULT NULL,
    `status` varchar(16) DEFAULT 'DISABLE',
    `remark` varchar(512) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `delivery_freight_template` (`id`, `tenant_id`, `template_name`, `charge_method`, `free_flag`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100200000000001', '-1', '全国包邮', 'PIECE', 'YES', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_freight_template` WHERE `id` = '2067100200000000001');

INSERT INTO `delivery_freight_template` (`id`, `tenant_id`, `template_name`, `charge_method`, `free_flag`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100200000000002', '-1', '华南按件计费', 'PIECE', 'NO', 2, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_freight_template` WHERE `id` = '2067100200000000002');

INSERT INTO `delivery_freight_rule` (`id`, `tenant_id`, `template_id`, `region`, `first_qty`, `first_fee`, `additional_qty`, `additional_fee`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100200000000011', '-1', '2067100200000000002', '广东省,深圳市', 1.00, 10.00, 1.00, 5.00, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_freight_rule` WHERE `id` = '2067100200000000011');

INSERT INTO `delivery_freight_rule` (`id`, `tenant_id`, `template_id`, `region`, `first_qty`, `first_fee`, `additional_qty`, `additional_fee`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100200000000012', '-1', '2067100200000000002', NULL, 1.00, 15.00, 1.00, 8.00, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_freight_rule` WHERE `id` = '2067100200000000012');

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067100100000000102', '2067100100000000103');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067100100000000003', '2067100100000000004');

INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000003', '-1', '0', '运费模板', 'deliveryFreight', 'DlvFreight', 'MENU', '2067100100000000001', 'MENU', '/delivery/freight', 'delivery/freight/index', 'account-book-outlined', NULL, 'YES', 'YES', 'YES', 20, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000004', '-1', '0', '电子面单', 'deliveryLabel', 'DlvLabel', 'MENU', '2067100100000000001', 'MENU', '/delivery/label', 'delivery/label/index', 'file-text-outlined', NULL, 'YES', 'YES', 'YES', 30, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067100100000000102', '-1', '1570687866138206208', '2067100100000000003', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067100100000000003","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067100100000000103', '-1', '1570687866138206208', '2067100100000000004', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067100100000000004","buttonInfo":[]}');
