-- F7: shopconfig region/printer/message + menus
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

CREATE TABLE IF NOT EXISTS `shop_config_region` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `parent_id` varchar(20) NOT NULL DEFAULT '0',
    `region_name` varchar(64) NOT NULL,
    `region_level` int NOT NULL DEFAULT 1,
    `sort_code` int DEFAULT 0,
    `status` varchar(16) DEFAULT 'SHOW',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_shop_config_region_parent` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_config_printer` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `printer_name` varchar(64) NOT NULL,
    `printer_sn` varchar(64) DEFAULT NULL,
    `printer_type` varchar(32) DEFAULT 'FEIE',
    `status` varchar(16) DEFAULT 'ENABLE',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_config_message` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT NULL,
    `message_name` varchar(64) NOT NULL,
    `message_code` varchar(64) NOT NULL,
    `message_type` varchar(32) DEFAULT 'SMS',
    `template_content` varchar(1024) DEFAULT NULL,
    `status` varchar(16) DEFAULT 'ENABLE',
    `sort_code` int DEFAULT 0,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_shop_config_message_code` (`message_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `shop_config_region` (`id`, `tenant_id`, `parent_id`, `region_name`, `region_level`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '1', '-1', '0', '广东省', 1, 1, 'SHOW', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `shop_config_region` WHERE `id` = '1');

INSERT INTO `shop_config_region` (`id`, `tenant_id`, `parent_id`, `region_name`, `region_level`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2', '-1', '1', '深圳市', 2, 1, 'SHOW', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `shop_config_region` WHERE `id` = '2');

INSERT INTO `shop_config_region` (`id`, `tenant_id`, `parent_id`, `region_name`, `region_level`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '3', '-1', '2', '南山区', 3, 1, 'SHOW', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `shop_config_region` WHERE `id` = '3');

DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067120200000000104', '2067120200000000105', '2067120200000000106');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067120200000000005', '2067120200000000006', '2067120200000000007');

INSERT INTO `SYS_RESOURCE` VALUES ('2067120200000000005', '-1', '0', '省市区', 'shopConfigRegion', 'CfgRegion01', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/region', 'shopconfig/region/index', 'global-outlined', NULL, 'YES', 'YES', 'YES', 40, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067120200000000006', '-1', '0', '小票机', 'shopConfigPrinter', 'CfgPrinter01', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/printer', 'shopconfig/printer/index', 'printer-outlined', NULL, 'YES', 'YES', 'YES', 50, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067120200000000007', '-1', '0', '消息模板', 'shopConfigMessage', 'CfgMessage01', 'MENU', '2067120100000000001', 'MENU', '/shopconfig/message', 'shopconfig/message/index', 'mail-outlined', NULL, 'YES', 'YES', 'YES', 60, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067120200000000104', '-1', '1570687866138206208', '2067120200000000005', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000005","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067120200000000105', '-1', '1570687866138206208', '2067120200000000006', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000006","buttonInfo":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2067120200000000106', '-1', '1570687866138206208', '2067120200000000007', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067120200000000007","buttonInfo":[]}');
