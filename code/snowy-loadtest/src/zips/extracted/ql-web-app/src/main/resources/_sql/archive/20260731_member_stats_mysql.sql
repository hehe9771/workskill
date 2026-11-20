-- 会员统计表：预聚合指标，避免百万级 CLIENT_USER 反复 COUNT
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260731_member_stats_mysql.sql

CREATE TABLE IF NOT EXISTS `member_stats` (
    `id` varchar(64) NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT '-1' COMMENT '租户ID',
    `stat_key` varchar(64) NOT NULL COMMENT '指标键，如 REGISTERED_USER_COUNT',
    `stat_value` bigint NOT NULL DEFAULT 0 COMMENT '指标值',
    `remark` varchar(255) DEFAULT NULL COMMENT '备注',
    `DELETE_FLAG` varchar(255) DEFAULT NULL COMMENT '删除标志',
    `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
    `CREATE_USER` varchar(20) DEFAULT NULL COMMENT '创建人',
    `UPDATE_TIME` datetime DEFAULT NULL COMMENT '更新时间',
    `UPDATE_USER` varchar(20) DEFAULT NULL COMMENT '更新人',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_member_stats_tenant_key` (`tenant_id`, `stat_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员统计指标';

-- 初始化：当前未删除注册用户总数
INSERT INTO `member_stats` (
    `id`, `tenant_id`, `stat_key`, `stat_value`, `remark`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT
    '2087310100000000001',
    '-1',
    'REGISTERED_USER_COUNT',
    (SELECT COUNT(*) FROM `CLIENT_USER` WHERE `DELETE_FLAG` = 'NOT_DELETE'),
    '当前注册用户总数',
    'NOT_DELETE',
    NOW(),
    'SYSTEM',
    NOW(),
    'SYSTEM'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `member_stats`
    WHERE `tenant_id` = '-1' AND `stat_key` = 'REGISTERED_USER_COUNT'
);

-- 若行已存在则按真实 COUNT 校准一次
UPDATE `member_stats`
SET `stat_value` = (SELECT COUNT(*) FROM `CLIENT_USER` WHERE `DELETE_FLAG` = 'NOT_DELETE'),
    `UPDATE_TIME` = NOW()
WHERE `tenant_id` = '-1' AND `stat_key` = 'REGISTERED_USER_COUNT';
