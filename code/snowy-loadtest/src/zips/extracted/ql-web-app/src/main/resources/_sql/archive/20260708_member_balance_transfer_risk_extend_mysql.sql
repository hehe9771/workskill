-- 会员余额转账：风控编码、统计接口权限、单笔上限配置
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `member_balance_transfer`
  ADD COLUMN `risk_code` varchar(16) DEFAULT NULL COMMENT '风控类型 R1-R5' AFTER `risk_flag`;

UPDATE `member_balance_transfer`
SET `risk_code` = 'R3'
WHERE `risk_flag` = 'Y' AND (`risk_code` IS NULL OR `risk_code` = '');

INSERT IGNORE INTO `DEV_CONFIG` VALUES
('2067080800000000101', '-1', 'MEMBER_BALANCE_TRANSFER_MAX_AMOUNT', '50000', 'MEMBER', '会员余额单笔转账上限（元）', 200, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067080800000000021', '-1', '1570687866138206208', '/member/balanceTransfer/summary', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/balanceTransfer/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
