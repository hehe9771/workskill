SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `finance_fund_pool_day_stat` (
    `id` varchar(20) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `stat_date` date NOT NULL COMMENT '统计日',
    `pool_type` varchar(32) NOT NULL COMMENT '池类型',
    `flow_type` varchar(16) NOT NULL COMMENT 'INCOME/EXPENSE',
    `category` varchar(64) NOT NULL COMMENT '分类名',
    `amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '当日合计',
    `txn_count` int NOT NULL DEFAULT 0 COMMENT '笔数',
    `delete_flag` varchar(10) NOT NULL DEFAULT 'NOT_DELETE' COMMENT '删除标志',
    `create_time` datetime DEFAULT NULL COMMENT '创建时间',
    `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
    `update_time` datetime DEFAULT NULL COMMENT '更新时间',
    `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_pool_day_cat` (`stat_date`, `pool_type`, `flow_type`, `category`),
    KEY `idx_stat_pool` (`stat_date`, `pool_type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资金池分类日汇总';
