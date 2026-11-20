-- 商品 P1/P2：审核日志表 + 新 API 权限
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_product_audit_log` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
  `product_id` varchar(20) NOT NULL COMMENT '商品ID',
  `action_type` varchar(32) NOT NULL COMMENT '操作类型',
  `action_desc` varchar(500) DEFAULT NULL COMMENT '操作描述',
  `before_status` varchar(32) DEFAULT NULL COMMENT '变更前状态',
  `after_status` varchar(32) DEFAULT NULL COMMENT '变更后状态',
  `operator_id` varchar(20) DEFAULT NULL COMMENT '操作人ID',
  `operator_name` varchar(128) DEFAULT NULL COMMENT '操作人名称',
  `remark` varchar(1000) DEFAULT NULL COMMENT '备注',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建用户',
  `update_time` datetime DEFAULT NULL COMMENT '修改时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '修改用户',
  PRIMARY KEY (`id`),
  KEY `idx_product_id` (`product_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品操作/审核日志';

INSERT IGNORE INTO `SYS_RELATION` VALUES
('2067070700000000011', '-1', '1570687866138206208', '/shop/product/batchUpdateStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/batchUpdateStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000012', '-1', '1570687866138206208', '/shop/product/batchUpdateMeta', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/batchUpdateMeta","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000013', '-1', '1570687866138206208', '/shop/product/batchSupplierAuditReject', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/batchSupplierAuditReject","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000014', '-1', '1570687866138206208', '/shop/product/copy', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/copy","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000015', '-1', '1570687866138206208', '/shop/product/exportByFilter', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/exportByFilter","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000016', '-1', '1570687866138206208', '/shop/product/auditLogList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/product/auditLogList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
