-- ============================================================
-- 佣金补扣：表 + 充值页按钮 + 欠款菜单/核销 + 权限
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @SUPER = '1570687866138206208';

CREATE TABLE IF NOT EXISTS `finance_commission_adjust` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT '-1',
  `user_id` varchar(20) NOT NULL,
  `role_id` varchar(20) NOT NULL,
  `role_code` varchar(64) DEFAULT NULL,
  `direction` varchar(16) NOT NULL COMMENT 'ADD/DEDUCT',
  `amount` decimal(12,2) NOT NULL,
  `order_id` varchar(20) DEFAULT NULL,
  `order_no` varchar(64) DEFAULT NULL,
  `alloc_detail_id` varchar(20) DEFAULT NULL,
  `role_amount` decimal(12,2) NOT NULL DEFAULT 0.00,
  `balance_amount` decimal(12,2) NOT NULL DEFAULT 0.00,
  `debt_amount` decimal(12,2) NOT NULL DEFAULT 0.00,
  `debt_id` varchar(20) DEFAULT NULL,
  `remark` varchar(500) NOT NULL,
  `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_fca_user` (`user_id`),
  KEY `idx_fca_order_no` (`order_no`),
  KEY `idx_fca_create` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='佣金补扣操作单';

-- 欠款菜单（已存在则跳过）
INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`,`UPDATE_TIME`,`UPDATE_USER`
)
SELECT '2068170000000000201','-1','2067110100000000001','欠款','financeDebt','FinDebt','MENU','2067110100000000001','MENU','/finance/debt','finance/debt/index','warning-outlined',NULL,'YES','YES','YES',85,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2068170000000000201');

-- 按钮：挂充值菜单 + 欠款核销
DELETE FROM `SYS_RESOURCE` WHERE `ID` IN (
  '2068170000000000101','2068170000000000102','2068170000000000103','2068170000000000104',
  '2068170000000000202');
INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`,`UPDATE_TIME`,`UPDATE_USER`
) VALUES
('2068170000000000101','-1','2067110100000000003','补佣金','financeCommissionAdjustAdd','financeCommissionAdjustAdd','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,3,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU),
('2068170000000000102','-1','2067110100000000003','扣佣金','financeCommissionAdjustDeduct','financeCommissionAdjustDeduct','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,4,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU),
('2068170000000000103','-1','2067110100000000003','佣金调整分页','financeCommissionAdjustPage','financeCommissionAdjustPage','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,5,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU),
('2068170000000000104','-1','2067110100000000003','佣金调整详情','financeCommissionAdjustDetail','financeCommissionAdjustDetail','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,6,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU),
('2068170000000000202','-1','2068170000000000201','核销欠款','financeDebtWriteOff','financeDebtWriteOff','BUTTON',NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,NULL,1,NULL,'NOT_DELETE',NOW(),@CU,NOW(),@CU);

-- API 权限（超管）；positional 对齐 20260801_finance_risk_recon_debt_mysql.sql
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2068170000000000301' AND '2068170000000000308';
INSERT INTO `SYS_RELATION` VALUES
('2068170000000000301','-1',@SUPER,'/finance/commissionAdjust/add','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/commissionAdjust/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068170000000000302','-1',@SUPER,'/finance/commissionAdjust/deduct','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/commissionAdjust/deduct","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068170000000000303','-1',@SUPER,'/finance/commissionAdjust/page','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/commissionAdjust/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068170000000000304','-1',@SUPER,'/finance/commissionAdjust/detail','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/commissionAdjust/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068170000000000305','-1',@SUPER,'/finance/commissionAdjust/roles','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/commissionAdjust/roles","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2068170000000000306','-1',@SUPER,'/finance/debt/writeOff','SYS_ROLE_HAS_PERMISSION','{"apiUrl":"/finance/debt/writeOff","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 欠款菜单授权给超管（已存在则跳过）
INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT '2068170000000000311','-1',@SUPER,'2068170000000000201','SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068170000000000201","buttonInfo":["2068170000000000202"]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID`=@SUPER AND `TARGET_ID`='2068170000000000201' AND `CATEGORY`='SYS_ROLE_HAS_RESOURCE'
);

-- 回填充值菜单 buttonInfo（保留已有按钮，追加补/扣佣金）
UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2067110100000000003","buttonInfo":["2067110500000000201","2068151500000000161","2068170000000000101","2068170000000000102","2068170000000000103","2068170000000000104"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE','SYS_USER_HAS_RESOURCE') AND `TARGET_ID` = '2067110100000000003';

-- 回填欠款菜单 buttonInfo
UPDATE `SYS_RELATION` SET `EXT_JSON` = '{"menuId":"2068170000000000201","buttonInfo":["2068170000000000202"]}'
WHERE `CATEGORY` IN ('SYS_ROLE_HAS_RESOURCE','SYS_USER_HAS_RESOURCE') AND `TARGET_ID` = '2068170000000000201';
