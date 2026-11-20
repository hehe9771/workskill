USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `member_sign_in_user_draw` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `user_id` bigint NOT NULL COMMENT '会员用户ID',
    `user_name` varchar(64) DEFAULT NULL COMMENT '昵称快照',
    `one_click_override` varchar(16) DEFAULT NULL COMMENT 'ALLOW/DENY，空=跟随身份',
    `auto_draw_time` varchar(5) DEFAULT NULL COMMENT 'HH:mm，空=不开自动抽',
    `last_auto_draw_date` date DEFAULT NULL COMMENT '最近自动抽自然日',
    `delete_flag` varchar(32) DEFAULT NULL,
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='签到一键覆盖与自动抽名单';
