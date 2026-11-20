-- 会员余额转账 + 菜单权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `member_balance_transfer` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `transfer_no` varchar(64) NOT NULL COMMENT '转账单号',
  `from_user_id` varchar(20) NOT NULL COMMENT '转出用户ID',
  `to_user_id` varchar(20) NOT NULL COMMENT '转入用户ID',
  `amount` decimal(12,2) NOT NULL COMMENT '转账金额',
  `from_before_balance` decimal(12,2) DEFAULT NULL COMMENT '转出前余额',
  `from_after_balance` decimal(12,2) DEFAULT NULL COMMENT '转出后余额',
  `to_before_balance` decimal(12,2) DEFAULT NULL COMMENT '转入前余额',
  `to_after_balance` decimal(12,2) DEFAULT NULL COMMENT '转入后余额',
  `status` varchar(32) NOT NULL DEFAULT 'SUCCESS' COMMENT 'SUCCESS/RISK_REJECTED',
  `risk_flag` varchar(8) NOT NULL DEFAULT 'N' COMMENT '是否触发风控 Y/N',
  `risk_reason` varchar(256) DEFAULT NULL COMMENT '风控原因',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_member_balance_transfer_no` (`transfer_no`),
  KEY `idx_member_balance_transfer_from` (`from_user_id`, `create_time`),
  KEY `idx_member_balance_transfer_to` (`to_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员余额转账记录';

INSERT IGNORE INTO `SYS_RESOURCE` VALUES
('2067080800000000001', '-1', '0', '余额转账', 'memberBalanceTransfer', 'MemBalTr001', 'MENU', '2067210100000000002', 'MENU', '/member/balanceTransfer', 'member/balanceTransfer/index', 'swap-outlined', NULL, 'YES', 'YES', 'YES', 45, NULL, 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871');

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067080800000000011', '-1', '1570687866138206208', '2067080800000000001', 'SYS_ROLE_HAS_RESOURCE', '{"menuId":"2067080800000000001","buttonInfo":[]}'),
('2067080800000000012', '-1', '1570687866138206208', '/member/balanceTransfer/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/balanceTransfer/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080800000000013', '-1', '1570687866138206208', '/member/balanceTransfer/transfer', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/balanceTransfer/transfer","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080800000000014', '-1', '1570687866138206208', '/member/client/balanceTransfer/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/client/balanceTransfer/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067080800000000015', '-1', '1570687866138206208', '/member/client/balanceTransfer/transfer', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/member/client/balanceTransfer/transfer","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
