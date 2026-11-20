-- ============================================================
-- 角色门户 P0：分角色资金账户 + 流水 + 关联字段扩展
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `finance_role_account` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `role_id` varchar(20) NOT NULL COMMENT '招商角色ID biz_role.id',
    `beneficiary_code` varchar(64) DEFAULT NULL COMMENT '受益方编码',
    `role_category` varchar(32) DEFAULT NULL COMMENT '层级分类 shareholder/agent/provider/promoter',
    `balance` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '可用余额',
    `frozen_balance` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '冻结余额',
    `total_earned` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '累计收入',
    `status` varchar(16) NOT NULL DEFAULT 'NORMAL' COMMENT 'NORMAL/FROZEN',
    `last_trade_time` datetime DEFAULT NULL COMMENT '最后交易时间',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_role_account_role` (`role_id`),
    KEY `idx_finance_role_account_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色资金账户';

CREATE TABLE IF NOT EXISTS `finance_role_flow` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `user_id` varchar(20) NOT NULL COMMENT '用户ID',
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `account_id` varchar(20) NOT NULL COMMENT '账户ID',
    `scene` varchar(32) NOT NULL COMMENT '场景 SETTLE/WITHDRAW/TRANSFER_OUT/TRANSFER_IN/ADJUST',
    `amount` decimal(12,2) NOT NULL COMMENT '变动金额(正入负出)',
    `before_balance` decimal(12,2) NOT NULL COMMENT '变动前余额',
    `after_balance` decimal(12,2) NOT NULL COMMENT '变动后余额',
    `biz_type` varchar(32) DEFAULT NULL COMMENT '业务类型',
    `biz_id` varchar(64) DEFAULT NULL COMMENT '业务ID',
    `remark` varchar(500) DEFAULT NULL COMMENT '备注',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    KEY `idx_finance_role_flow_role` (`role_id`),
    KEY `idx_finance_role_flow_user` (`user_id`),
    KEY `idx_finance_role_flow_biz` (`biz_type`, `biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色资金流水';

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'finance_user_cash' AND COLUMN_NAME = 'role_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `finance_user_cash` ADD COLUMN `role_id` varchar(20) DEFAULT NULL COMMENT ''角色ID'' AFTER `user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'from_role_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `from_role_id` varchar(20) DEFAULT NULL COMMENT ''转出角色ID'' AFTER `from_user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'member_balance_transfer' AND COLUMN_NAME = 'to_role_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `member_balance_transfer` ADD COLUMN `to_role_id` varchar(20) DEFAULT NULL COMMENT ''转入角色ID'' AFTER `to_user_id`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 为已激活角色初始化账户（幂等，账户ID与角色ID一致）
INSERT INTO `finance_role_account` (`id`, `tenant_id`, `user_id`, `role_id`, `beneficiary_code`, `role_category`, `balance`, `frozen_balance`, `total_earned`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT
    r.`id`,
    '-1',
    r.`user_id`,
    r.`id`,
    r.`beneficiary_code`,
    r.`role_category`,
    0.00,
    0.00,
    0.00,
    'NORMAL',
    'NOT_DELETE',
    NOW(),
    r.`user_id`,
    NOW(),
    r.`user_id`
FROM `biz_role` r
WHERE r.`delete_flag` = 'NOT_DELETE'
  AND r.`status` IN ('active', 'pending_payment')
  AND r.`user_id` IS NOT NULL AND r.`user_id` <> ''
  AND NOT EXISTS (SELECT 1 FROM `finance_role_account` a WHERE a.`role_id` = r.`id` AND a.`delete_flag` = 'NOT_DELETE');
