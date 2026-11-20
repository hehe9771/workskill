-- 已绑定的支付宝、微信、银行卡变更先落审核单，通过前继续使用原账户。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `finance_payee_change` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT 'C端用户ID',
  `payee_type` varchar(32) NOT NULL COMMENT 'bank/alipay/wechat',
  `payee_id` varchar(64) NOT NULL COMMENT '收款账户ID',
  `old_account_name` varchar(64) DEFAULT NULL COMMENT '原户名',
  `old_account_no` varchar(64) DEFAULT NULL COMMENT '原账号',
  `old_bank_name` varchar(64) DEFAULT NULL COMMENT '原开户银行',
  `account_name` varchar(64) DEFAULT NULL COMMENT '新户名',
  `account_no` varchar(64) DEFAULT NULL COMMENT '新账号',
  `bank_name` varchar(64) DEFAULT NULL COMMENT '新开户银行',
  `branch_name` varchar(128) DEFAULT NULL COMMENT '新开户支行',
  `status` varchar(32) NOT NULL COMMENT 'PENDING/APPROVED/REJECTED',
  `reject_reason` varchar(255) DEFAULT NULL COMMENT '驳回原因',
  `audit_user` varchar(64) DEFAULT NULL COMMENT '审核人',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_finance_payee_change_user` (`user_id`, `payee_id`, `status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='收款账户变更审核';
