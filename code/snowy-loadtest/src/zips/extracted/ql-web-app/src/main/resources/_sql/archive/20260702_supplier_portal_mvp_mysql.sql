-- 供应商独立门户 MVP：supplier_admin 表 + 测试账号
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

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
    `menu_codes`      varchar(512) DEFAULT 'dashboard,product,order,finance,setting' COMMENT '菜单权限码,逗号分隔',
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

SET @CU = '1543837863788879871';
SET @PWD = '207cf410532f92a47dee245ce9b11ff71f578ebd763eb3bbea44ebd043d018fb';

INSERT INTO `supplier_admin` (
    `id`, `tenant_id`, `supplier_id`, `account`, `password`, `name`, `phone`,
    `role_code`, `menu_codes`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`
)
SELECT
    '2067150100000000001', '-1', '2067140100000000001', 'supplier_demo', @PWD,
    '演示供应商管理员', '13800138088', 'SUPPLIER_ADMIN',
    'dashboard,product,order,finance,setting', 'ENABLE', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `supplier_admin` WHERE `account` = 'supplier_demo' AND `delete_flag` = 'NOT_DELETE');

-- 门户登录/鉴权 API 权限（平台超管角色，供网关直连 biz-app 测试；门户本身走 SUPPLIER Token）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067150100000000002', '-1', '1570687866138206208', '/supplier/portal/auth/login', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/auth/login","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/auth/login' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067150100000000003', '-1', '1570687866138206208', '/supplier/portal/auth/userInfo', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/auth/userInfo","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/auth/userInfo' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067150100000000004', '-1', '1570687866138206208', '/supplier/portal/dashboard/summary', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/dashboard/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/dashboard/summary' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
