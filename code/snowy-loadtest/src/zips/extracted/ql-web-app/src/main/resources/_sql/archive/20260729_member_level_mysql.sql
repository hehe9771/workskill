-- 会员等级配置：替代 V1-V5 前端/服务端硬编码
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `member_level` (
    `id` varchar(20) NOT NULL,
    `tenant_id` varchar(20) DEFAULT '-1',
    `level_code` varchar(32) NOT NULL COMMENT '稳定等级编码',
    `level_name` varchar(64) NOT NULL COMMENT '等级名称',
    `level_image` varchar(512) DEFAULT NULL COMMENT '等级图片',
    `level_weight` int NOT NULL COMMENT '等级序号，越大等级越高',
    `investment_performance` decimal(14,2) NOT NULL DEFAULT 0 COMMENT '招商业绩门槛',
    `mall_performance` decimal(14,2) NOT NULL DEFAULT 0 COMMENT '商城业绩门槛',
    `repurchase_amount` decimal(14,2) NOT NULL DEFAULT 0 COMMENT '复购金额门槛',
    `discount_rate` decimal(5,2) NOT NULL DEFAULT 100 COMMENT '折扣百分比，100为不打折',
    `status` varchar(16) NOT NULL DEFAULT 'ENABLE',
    `sort_code` int DEFAULT 0,
    `remark` varchar(512) DEFAULT NULL,
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_level_tenant_code` (`tenant_id`, `level_code`),
    UNIQUE KEY `uk_member_level_tenant_weight` (`tenant_id`, `level_weight`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级配置';

INSERT INTO `member_level`
(`id`,`tenant_id`,`level_code`,`level_name`,`level_weight`,`investment_performance`,`mall_performance`,
 `repurchase_amount`,`discount_rate`,`status`,`sort_code`,`remark`,`delete_flag`,`create_time`,`create_user`)
SELECT '2071290100000000001','-1','V1','V1会员',1,0,0,0,100,'ENABLE',1,'系统兼容初始等级','NOT_DELETE',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_level` WHERE `tenant_id`='-1' AND `level_code`='V1');

INSERT INTO `member_level`
(`id`,`tenant_id`,`level_code`,`level_name`,`level_weight`,`investment_performance`,`mall_performance`,
 `repurchase_amount`,`discount_rate`,`status`,`sort_code`,`remark`,`delete_flag`,`create_time`,`create_user`)
SELECT '2071290100000000002','-1','V2','V2会员',2,999999999999.99,999999999999.99,999999999999.99,100,'ENABLE',2,'请配置达成条件','NOT_DELETE',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_level` WHERE `tenant_id`='-1' AND `level_code`='V2');

INSERT INTO `member_level`
(`id`,`tenant_id`,`level_code`,`level_name`,`level_weight`,`investment_performance`,`mall_performance`,
 `repurchase_amount`,`discount_rate`,`status`,`sort_code`,`remark`,`delete_flag`,`create_time`,`create_user`)
SELECT '2071290100000000003','-1','V3','V3会员',3,999999999999.99,999999999999.99,999999999999.99,100,'ENABLE',3,'请配置达成条件','NOT_DELETE',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_level` WHERE `tenant_id`='-1' AND `level_code`='V3');

INSERT INTO `member_level`
(`id`,`tenant_id`,`level_code`,`level_name`,`level_weight`,`investment_performance`,`mall_performance`,
 `repurchase_amount`,`discount_rate`,`status`,`sort_code`,`remark`,`delete_flag`,`create_time`,`create_user`)
SELECT '2071290100000000004','-1','V4','V4会员',4,999999999999.99,999999999999.99,999999999999.99,100,'ENABLE',4,'请配置达成条件','NOT_DELETE',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_level` WHERE `tenant_id`='-1' AND `level_code`='V4');

INSERT INTO `member_level`
(`id`,`tenant_id`,`level_code`,`level_name`,`level_weight`,`investment_performance`,`mall_performance`,
 `repurchase_amount`,`discount_rate`,`status`,`sort_code`,`remark`,`delete_flag`,`create_time`,`create_user`)
SELECT '2071290100000000005','-1','V5','V5会员',5,999999999999.99,999999999999.99,999999999999.99,100,'ENABLE',5,'请配置达成条件','NOT_DELETE',NOW(),'1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `member_level` WHERE `tenant_id`='-1' AND `level_code`='V5');

DELETE FROM `SYS_RELATION`
WHERE `ID` IN (
  '2071290100000000101','2071290100000000102','2071290100000000103',
  '2071290100000000104','2071290100000000105','2071290100000000106',
  '2071290100000000111','2071290100000000112','2071290100000000113',
  '2071290100000000114','2071290100000000115','2071290100000000116'
);
DELETE FROM `SYS_RESOURCE`
WHERE `ID` IN (
  '2071290100000000201','2071290100000000202','2071290100000000203',
  '2071290100000000204'
);

INSERT INTO `SYS_RESOURCE`
(`ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,`PATH`,`COMPONENT`,
 `ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,`EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,
 `CREATE_USER`,`UPDATE_TIME`,`UPDATE_USER`) VALUES
('2071290100000000201','-1','2067210100000000002','会员等级','memberLevel','MemLevel001','MENU','2063985852143710210','MENU',
 '/member/level','member/level/index','crown-outlined',NULL,'YES','YES','YES',30,NULL,'NOT_DELETE',NOW(),
 '1543837863788879871',NOW(),'1543837863788879871');

INSERT INTO `SYS_RESOURCE`
(`ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,`PATH`,`COMPONENT`,
 `ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,`EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,
 `CREATE_USER`,`UPDATE_TIME`,`UPDATE_USER`) VALUES
('2071290100000000202','-1','2071290100000000201','新增等级','memberLevelAdd',NULL,'BUTTON',NULL,NULL,NULL,NULL,NULL,
 NULL,NULL,NULL,NULL,1,NULL,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'),
('2071290100000000203','-1','2071290100000000201','编辑等级','memberLevelEdit',NULL,'BUTTON',NULL,NULL,NULL,NULL,NULL,
 NULL,NULL,NULL,NULL,2,NULL,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871'),
('2071290100000000204','-1','2071290100000000201','删除等级','memberLevelDelete',NULL,'BUTTON',NULL,NULL,NULL,NULL,NULL,
 NULL,NULL,NULL,NULL,3,NULL,'NOT_DELETE',NOW(),'1543837863788879871',NOW(),'1543837863788879871');

INSERT INTO `SYS_RELATION` VALUES
('2071290100000000101','-1','1570687866138206208','2071290100000000201','SYS_ROLE_HAS_RESOURCE',
 '{"menuId":"2071290100000000201","buttonInfo":["2071290100000000202","2071290100000000203","2071290100000000204"]}'),
('2071290100000000102','-1','1570687866138206208','/member/level/page','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000103','-1','1570687866138206208','/member/level/detail','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000104','-1','1570687866138206208','/member/level/add','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000105','-1','1570687866138206208','/member/level/edit','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000106','-1','1570687866138206208','/member/level/delete','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000111','-1','2073314541589065730','2071290100000000201','SYS_ROLE_HAS_RESOURCE',
 '{"menuId":"2071290100000000201","buttonInfo":["2071290100000000202","2071290100000000203","2071290100000000204"]}'),
('2071290100000000112','-1','2073314541589065730','/member/level/page','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000113','-1','2073314541589065730','/member/level/detail','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000114','-1','2073314541589065730','/member/level/add','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000115','-1','2073314541589065730','/member/level/edit','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2071290100000000116','-1','2073314541589065730','/member/level/delete','SYS_ROLE_HAS_PERMISSION',
 '{"apiUrl":"/member/level/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
