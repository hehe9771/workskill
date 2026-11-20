-- ============================================================
-- 商品中心 ↔ 供应商模块线上热修复
-- 日期：2026-07-03
-- 根因：shop_product 缺 add_source 等列、supplier 缺扩展列、supplier_admin 缺表
-- 可重复执行
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @SUPER_ROLE = '1570687866138206208';
SET @BIZ_ROLE = '1570687866138206209';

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

-- -------------------- 1. shop_product 供应商审核字段 --------------------
CALL ql_add_column_if_missing('shop_product', 'add_source', "varchar(16) DEFAULT 'PLATFORM' COMMENT 'PLATFORM/SUPPLIER' AFTER `supplier_id`");
CALL ql_add_column_if_missing('shop_product', 'audit_remark', "varchar(512) DEFAULT NULL COMMENT '审核备注' AFTER `add_source`");
CALL ql_add_column_if_missing('shop_product', 'audit_time', "datetime DEFAULT NULL COMMENT '审核时间' AFTER `audit_remark`");
CALL ql_add_column_if_missing('shop_product', 'audit_user', "varchar(20) DEFAULT NULL COMMENT '审核人' AFTER `audit_time`");

UPDATE `shop_product` SET `add_source` = 'PLATFORM' WHERE `add_source` IS NULL;

-- -------------------- 2. supplier 列表扩展字段 --------------------
CALL ql_add_column_if_missing('supplier', 'supplier_type', "varchar(32) DEFAULT NULL COMMENT '供应商类型' AFTER `contact_phone`");
CALL ql_add_column_if_missing('supplier', 'province', "varchar(64) DEFAULT NULL COMMENT '省' AFTER `supplier_type`");
CALL ql_add_column_if_missing('supplier', 'city', "varchar(64) DEFAULT NULL COMMENT '市' AFTER `province`");
CALL ql_add_column_if_missing('supplier', 'area', "varchar(64) DEFAULT NULL COMMENT '区' AFTER `city`");
CALL ql_add_column_if_missing('supplier', 'address', "varchar(512) DEFAULT NULL COMMENT '详细地址' AFTER `area`");
CALL ql_add_column_if_missing('supplier', 'qualification_images', "varchar(2000) DEFAULT NULL COMMENT '资质图片' AFTER `address`");

-- -------------------- 3. supplier_admin 表 --------------------
CREATE TABLE IF NOT EXISTS `supplier_admin` (
    `id`              varchar(20)  NOT NULL COMMENT '主键',
    `tenant_id`       varchar(20)  DEFAULT NULL COMMENT '租户ID',
    `supplier_id`     varchar(20)  NOT NULL COMMENT '所属供应商ID',
    `account`         varchar(64)  NOT NULL COMMENT '登录账号',
    `password`        varchar(128) NOT NULL COMMENT 'SM3密码哈希',
    `name`            varchar(64)  DEFAULT NULL COMMENT '姓名',
    `phone`           varchar(32)  DEFAULT NULL COMMENT '手机号',
    `avatar`          varchar(512) DEFAULT NULL COMMENT '头像',
    `role_code`       varchar(32)  DEFAULT 'SUPPLIER_ADMIN' COMMENT 'SUPPLIER_ADMIN/SUPPLIER_STAFF',
    `menu_codes`      varchar(512) DEFAULT 'dashboard,product,order,finance,setting' COMMENT '菜单权限码',
    `status`          varchar(16)  DEFAULT 'ENABLE' COMMENT 'ENABLE/DISABLE',
    `last_login_time` datetime     DEFAULT NULL COMMENT '最后登录时间',
    `delete_flag`     varchar(32)  DEFAULT 'NOT_DELETE',
    `create_time`     datetime     DEFAULT NULL,
    `create_user`     varchar(20)  DEFAULT NULL,
    `update_time`     datetime     DEFAULT NULL,
    `update_user`     varchar(20)  DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_supplier_admin_account` (`tenant_id`, `account`),
    KEY `idx_supplier_admin_supplier` (`supplier_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商管理员';

-- -------------------- 4. 商品审核 API（业务管理员补权） --------------------
INSERT INTO `SYS_RELATION`
SELECT '2067180300000000001', '-1', @BIZ_ROLE, '/shop/product/supplierAuditPass', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/product/supplierAuditPass","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE BINARY `OBJECT_ID` = @BIZ_ROLE AND BINARY `TARGET_ID` = '/shop/product/supplierAuditPass' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION`
SELECT '2067180300000000002', '-1', @BIZ_ROLE, '/shop/product/supplierAuditReject', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/product/supplierAuditReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE BINARY `OBJECT_ID` = @BIZ_ROLE AND BINARY `TARGET_ID` = '/shop/product/supplierAuditReject' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION`
SELECT '2067180300000000003', '-1', @BIZ_ROLE, '/supplier/supplier/selector', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/supplier/selector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE BINARY `OBJECT_ID` = @BIZ_ROLE AND BINARY `TARGET_ID` = '/supplier/supplier/selector' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION`
SELECT '2067180300000000004', '-1', @SUPER_ROLE, '/supplier/supplier/selector', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/supplier/selector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE BINARY `OBJECT_ID` = @SUPER_ROLE AND BINARY `TARGET_ID` = '/supplier/supplier/selector' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

-- 商品审核菜单授权业务管理员
INSERT INTO `SYS_RELATION`
SELECT '2067180300000000005', '-1', @BIZ_ROLE, '2067170100000000001', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2067170100000000001","buttonInfo":["2067170100000000002","2067170100000000003"]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE `OBJECT_ID` = @BIZ_ROLE AND `TARGET_ID` = '2067170100000000001' AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
