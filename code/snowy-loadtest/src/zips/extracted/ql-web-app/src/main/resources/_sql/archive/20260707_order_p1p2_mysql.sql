-- 订单 P1/P2：操作日志表 + 新 API 权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_order_log` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `order_id` varchar(20) NOT NULL COMMENT '订单ID',
  `action_type` varchar(50) NOT NULL COMMENT '操作类型',
  `action_desc` varchar(255) DEFAULT NULL COMMENT '操作描述',
  `before_status` varchar(50) DEFAULT NULL COMMENT '变更前状态',
  `after_status` varchar(50) DEFAULT NULL COMMENT '变更后状态',
  `operator_id` varchar(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(100) DEFAULT NULL COMMENT '操作人名称',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `delete_flag` varchar(20) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_order_log_order_id` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单操作日志';

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067070700000000031', '-1', '1570687866138206208', '/order/manage/exportByFilter', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/exportByFilter","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000032', '-1', '1570687866138206208', '/order/manage/batchCancel', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/batchCancel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000033', '-1', '1570687866138206208', '/order/manage/logList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/logList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000034', '-1', '1570687866138206208', '/order/refund/batchReject', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/refund/batchReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000035', '-1', '1570687866138206208', '/order/manage/deliveryInfo', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/order/manage/deliveryInfo","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
