-- P1-P4 角色门户：通知、分红池、承运商角色绑定
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `role_portal_notification` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `title` varchar(200) NOT NULL COMMENT '标题',
    `content` text COMMENT '内容',
    `notify_type` varchar(50) DEFAULT 'system' COMMENT '类型 system/activity/order',
    `target_scope` varchar(20) DEFAULT 'role' COMMENT '范围 role/user/all',
    `target_role_id` varchar(20) DEFAULT NULL COMMENT '目标角色ID',
    `target_user_id` varchar(20) DEFAULT NULL COMMENT '目标用户ID',
    `target_beneficiary_code` varchar(50) DEFAULT NULL COMMENT '目标受益方编码',
    `read_flag` char(1) DEFAULT 'N' COMMENT '已读 Y/N',
    `publish_time` datetime DEFAULT NULL COMMENT '发布时间',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_rpn_role` (`target_role_id`),
    KEY `idx_rpn_user` (`target_user_id`),
    KEY `idx_rpn_beneficiary` (`target_beneficiary_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色门户通知';

CREATE TABLE IF NOT EXISTS `finance_dividend_pool` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `pool_no` varchar(64) NOT NULL COMMENT '分红池编号',
    `pool_name` varchar(200) NOT NULL COMMENT '分红池名称',
    `period_label` varchar(50) DEFAULT NULL COMMENT '周期标签',
    `total_amount` decimal(18,2) DEFAULT 0.00 COMMENT '池总额',
    `distributed_amount` decimal(18,2) DEFAULT 0.00 COMMENT '已分配',
    `status` varchar(20) DEFAULT 'open' COMMENT '状态 open/closed',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_fdp_pool_no` (`pool_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='股东分红池';

CREATE TABLE IF NOT EXISTS `finance_dividend_distribution` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `pool_id` varchar(20) NOT NULL COMMENT '分红池ID',
    `role_id` varchar(20) NOT NULL COMMENT '角色ID',
    `user_id` varchar(20) DEFAULT NULL COMMENT '用户ID',
    `amount` decimal(18,2) DEFAULT 0.00 COMMENT '分红金额',
    `status` varchar(20) DEFAULT 'pending' COMMENT 'pending/paid',
    `pay_time` datetime DEFAULT NULL COMMENT '发放时间',
    `delete_flag` varchar(20) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    KEY `idx_fdd_pool` (`pool_id`),
    KEY `idx_fdd_role` (`role_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='股东分红明细';

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_carrier' AND COLUMN_NAME = 'role_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_carrier` ADD COLUMN `role_id` varchar(20) DEFAULT NULL COMMENT ''绑定角色ID'' AFTER `carrier_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col = (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'logistics_warehouse' AND COLUMN_NAME = 'role_id');
SET @sql = IF(@col = 0, 'ALTER TABLE `logistics_warehouse` ADD COLUMN `role_id` varchar(20) DEFAULT NULL COMMENT ''绑定角色ID'' AFTER `warehouse_name`', 'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
