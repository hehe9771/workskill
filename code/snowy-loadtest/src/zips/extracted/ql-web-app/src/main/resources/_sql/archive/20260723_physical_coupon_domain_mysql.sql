-- ============================================================
-- Batch G Task G3: 实物券域表 + 管理端菜单
-- Spec §7.1 权益套餐 / 实物券全链路
-- 日期：2026-07-23
--
-- 待抽红包额度划转映射（文档）：
--   来源：领取人 member_first_order_sign 中 ACTIVE 包的
--         remain = total_balance_amount - granted_balance
--   去向：核销方 BizRole → finance_role_account.balance
--         scene=PHYSICAL_COUPON_REDEEM_RP，bizType=PHYSICAL_COUPON_REDEEM
--   扣减：将 granted_balance 提到 total_balance_amount（额度已划走，不可再签）
--         若余额与代金券均已抽完则 status=TRANSFERRED
--
-- 拓客名额赠送：本域并行，不改动 RolePortal 权益名额接口。
--
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_physical_coupon_template` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `coupon_name` varchar(100) NOT NULL COMMENT '券种名称',
  `unit` varchar(20) DEFAULT '盒' COMMENT '面额单位',
  `product_id` varchar(20) DEFAULT NULL COMMENT '绑定套餐商品ID',
  `issue_qty` int DEFAULT 0 COMMENT '支付成功发放数量N',
  `status` varchar(20) DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pct_product` (`product_id`),
  KEY `idx_pct_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实物券模板';

CREATE TABLE IF NOT EXISTS `shop_physical_coupon_holding` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `user_id` varchar(20) NOT NULL COMMENT '持有人',
  `template_id` varchar(20) NOT NULL COMMENT '券模板ID',
  `quantity` int NOT NULL DEFAULT 0 COMMENT '持仓数量',
  `issuer_user_id` varchar(20) DEFAULT NULL COMMENT '原始发行人(代付人优先/买家)',
  `source_order_id` varchar(20) DEFAULT NULL COMMENT '来源订单',
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_pch_user_tpl_issuer` (`user_id`, `template_id`, `issuer_user_id`),
  KEY `idx_pch_template` (`template_id`),
  KEY `idx_pch_issuer` (`issuer_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户实物券持仓';

CREATE TABLE IF NOT EXISTS `shop_physical_coupon_transfer` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `from_user_id` varchar(20) NOT NULL COMMENT '转出人',
  `to_user_id` varchar(20) NOT NULL COMMENT '转入人',
  `template_id` varchar(20) NOT NULL COMMENT '券模板ID',
  `quantity` int NOT NULL COMMENT '转赠数量',
  `issuer_user_id` varchar(20) DEFAULT NULL COMMENT '原始发行人快照',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pctf_from` (`from_user_id`),
  KEY `idx_pctf_to` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实物券转赠流水';

CREATE TABLE IF NOT EXISTS `shop_physical_coupon_redeem` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `holder_user_id` varchar(20) NOT NULL COMMENT '领取/持券人',
  `redeemer_user_id` varchar(20) NOT NULL COMMENT '核销人(盟主/服务商)',
  `redeemer_role_id` varchar(20) DEFAULT NULL COMMENT '核销方角色账户对应 roleId',
  `template_id` varchar(20) NOT NULL COMMENT '券模板ID',
  `quantity` int NOT NULL COMMENT '核销数量',
  `issuer_user_id` varchar(20) DEFAULT NULL COMMENT '原始发行人',
  `offline_delivered` varchar(1) DEFAULT 'Y' COMMENT '线下交付标记 Y/N',
  `red_packet_transferred` varchar(1) DEFAULT 'N' COMMENT '是否划转待抽红包 Y/N',
  `red_packet_amount` decimal(12,2) DEFAULT 0.00 COMMENT '划转待抽红包额度',
  `downline_of_issuer` varchar(1) DEFAULT NULL COMMENT '领取人是否发行人下线 Y/N',
  `status` varchar(20) DEFAULT 'DONE' COMMENT 'DONE/CANCELLED',
  `remark` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_pcr_holder` (`holder_user_id`),
  KEY `idx_pcr_redeemer` (`redeemer_user_id`),
  KEY `idx_pcr_role` (`redeemer_role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='实物券核销单';

-- 管理端菜单（字面量 ID，避免 user-var 与 SYS_RESOURCE 校对冲突）
SET @CU = '1543837863788879871';
SET @MALL_MODULE = '2063985852143710210';
SET @SUPER_ROLE = '1570687866138206208';

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
                            `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
                            `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067232300000000100', '-1', '2065821373184937986', '实物券', 'shopPhysicalCoupon', 'shopPhysicalCouponMenu', 'MENU', @MALL_MODULE, 'MENU',
       '/shop/physicalcoupon', 'shop/physicalcoupon/index', 'gift-outlined', NULL, 'YES', 'YES', 'YES', 35, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067232300000000100');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
                            `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
                            `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067232300000000101', '-1', '2067232300000000100', '新增', NULL, 'shopPhysicalCouponAdd', 'BUTTON', NULL, NULL,
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, 1, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067232300000000101');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
                            `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
                            `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067232300000000102', '-1', '2067232300000000100', '编辑', NULL, 'shopPhysicalCouponEdit', 'BUTTON', NULL, NULL,
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, 2, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067232300000000102');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
                            `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
                            `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067232300000000103', '-1', '2067232300000000100', '删除', NULL, 'shopPhysicalCouponDelete', 'BUTTON', NULL, NULL,
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, 3, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067232300000000103');

INSERT INTO `SYS_RESOURCE` (`ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`, `MODULE`, `MENU_TYPE`,
                            `PATH`, `COMPONENT`, `ICON`, `COLOR`, `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
                            `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2067232300000000104', '-1', '2067232300000000100', '核销单', NULL, 'shopPhysicalCouponRedeemPage', 'BUTTON', NULL, NULL,
       NULL, NULL, NULL, NULL, NULL, NULL, NULL, 4, NULL, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067232300000000104');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000200', '-1', @SUPER_ROLE, '2067232300000000100', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2067232300000000100","buttonInfo":["2067232300000000101","2067232300000000102","2067232300000000103","2067232300000000104"]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000200');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000210', '-1', @SUPER_ROLE, '/shop/physicalcoupon/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000210');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000211', '-1', @SUPER_ROLE, '/shop/physicalcoupon/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000211');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000212', '-1', @SUPER_ROLE, '/shop/physicalcoupon/edit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000212');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000213', '-1', @SUPER_ROLE, '/shop/physicalcoupon/delete', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000213');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000214', '-1', @SUPER_ROLE, '/shop/physicalcoupon/detail', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000214');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000215', '-1', @SUPER_ROLE, '/shop/physicalcoupon/holding/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/holding/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000215');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067232300000000216', '-1', @SUPER_ROLE, '/shop/physicalcoupon/redeem/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/physicalcoupon/redeem/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067232300000000216');
