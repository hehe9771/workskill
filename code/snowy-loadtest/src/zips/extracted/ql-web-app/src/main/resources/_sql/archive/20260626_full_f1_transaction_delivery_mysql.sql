-- ============================================================
-- 完整版 F1：订单支付字段 + 配送物流公司 + 模块菜单
-- 字符集 utf8mb4，请使用 --default-character-set=utf8mb4 执行
-- ============================================================

-- 订单扩展：支付商户单号（关联 Pay 插件 outTradeNo）
-- 若列已存在请跳过本句
ALTER TABLE `shop_order`
    ADD COLUMN `pay_trade_no` varchar(64) DEFAULT NULL COMMENT '支付商户单号' AFTER `order_no`;

-- -------------------- 配送：物流公司 --------------------
CREATE TABLE IF NOT EXISTS `delivery_express` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
    `express_name` varchar(128) NOT NULL COMMENT '物流公司名称',
    `express_code` varchar(64) DEFAULT NULL COMMENT '快递100编码',
    `wx_code` varchar(64) DEFAULT NULL COMMENT '微信小程序编码',
    `sort_code` int DEFAULT 0 COMMENT '排序',
    `status` varchar(16) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='物流公司';

INSERT INTO `delivery_express` (`id`, `tenant_id`, `express_name`, `express_code`, `wx_code`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100100000000001', '-1', '顺丰速运', 'shunfeng', 'SF', 1, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_express` WHERE `id` = '2067100100000000001');

INSERT INTO `delivery_express` (`id`, `tenant_id`, `express_name`, `express_code`, `wx_code`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067100100000000002', '-1', '圆通速递', 'yuantong', 'YTO', 2, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `delivery_express` WHERE `id` = '2067100100000000002');

-- -------------------- 菜单：配送 206710 --------------------
DELETE FROM `SYS_RELATION` WHERE `ID` IN ('2067100100000000101');
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN ('2067100100000000001','2067100100000000002');

INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000001', '-1', NULL, '配送', 'deliveryModule', 'deliveryModule', 'MODULE', NULL, NULL, NULL, NULL, 'car-outlined', '#1677FF', NULL, NULL, NULL, 38, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');
INSERT INTO `SYS_RESOURCE` VALUES ('2067100100000000002', '-1', '0', '物流公司', 'deliveryExpress', 'DlvExpress', 'MENU', '2067100100000000001', 'MENU', '/delivery/express', 'delivery/express/index', 'send-outlined', NULL, 'YES', 'YES', 'YES', 10, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES ('2067100100000000101', '-1', '1570687866138206208', '2067100100000000002', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067100100000000002","buttonInfo":[]}');
