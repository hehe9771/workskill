-- 财务统计表：持久化驾驶舱、趋势、收支、对账和风控等聚合结果
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260803_finance_stats_mysql.sql

CREATE TABLE IF NOT EXISTS `finance_stats` (
    `id` varchar(64) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `stat_key` varchar(128) NOT NULL COMMENT '统计键',
    `stat_payload` longtext COMMENT 'JSON统计结果',
    `expire_time` datetime DEFAULT NULL COMMENT '失效时间',
    `remark` varchar(255) DEFAULT NULL COMMENT '备注',
    `DELETE_FLAG` varchar(255) DEFAULT NULL COMMENT '删除标志',
    `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
    `CREATE_USER` varchar(20) DEFAULT NULL COMMENT '创建人',
    `UPDATE_TIME` datetime DEFAULT NULL COMMENT '更新时间',
    `UPDATE_USER` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_finance_stats_tenant_key` (`tenant_id`, `stat_key`),
    KEY `idx_finance_stats_expire_time` (`expire_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='财务汇总统计';
