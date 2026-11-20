-- 3.0 资金回写 2.0。message_id 即 2.0 messageId，插入后不变。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `ql_legacy_fund_push` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL COMMENT '租户',
  `user_id` bigint NOT NULL COMMENT '3.0 用户',
  `legacy_user_id` int DEFAULT NULL COMMENT '2.0 用户号',
  `peer_user_id` bigint DEFAULT NULL COMMENT '转账对方 3.0 用户',
  `message_id` varchar(64) NOT NULL COMMENT '2.0 messageId，与队列消息号相同',
  `api_code` varchar(40) NOT NULL COMMENT '2.0 接口编码',
  `biz_key` varchar(64) NOT NULL COMMENT '3.0 业务单号',
  `request_no` varchar(64) NOT NULL COMMENT '2.0 幂等号',
  `seq_no` int NOT NULL COMMENT '该用户资金回写序号',
  `status` varchar(16) NOT NULL COMMENT 'QUEUED/SENDING/RETRY/SUCCESS/PAUSED/HELD',
  `attempt_count` int NOT NULL DEFAULT 0 COMMENT '已发起 HTTP 次数',
  `request_body` mediumtext NOT NULL COMMENT '3.0 业务原文',
  `business_record_id` varchar(64) DEFAULT NULL COMMENT '2.0 主记录 ID',
  `last_err_code` int DEFAULT NULL COMMENT '最近 errCode',
  `last_error` varchar(500) DEFAULT NULL COMMENT '最近错误',
  `queued_time` datetime DEFAULT NULL COMMENT '入队时间',
  `success_time` datetime DEFAULT NULL COMMENT '2.0 成功时间',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_legacy_fund_push_request` (`tenant_id`, `request_no`),
  UNIQUE KEY `uk_legacy_fund_push_message` (`tenant_id`, `message_id`),
  UNIQUE KEY `uk_legacy_fund_push_seq` (`tenant_id`, `user_id`, `seq_no`),
  KEY `idx_legacy_fund_push_user_status` (`tenant_id`, `user_id`, `status`, `seq_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资金回写推送主记录';

CREATE TABLE IF NOT EXISTS `ql_legacy_fund_push_attempt` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL COMMENT '租户',
  `push_id` bigint NOT NULL COMMENT '推送主记录',
  `user_id` bigint NOT NULL COMMENT '3.0 用户',
  `message_id` varchar(64) NOT NULL COMMENT '2.0 messageId',
  `request_no` varchar(64) NOT NULL COMMENT '2.0 幂等号',
  `attempt_no` int NOT NULL COMMENT '第几次调用',
  `result` varchar(16) NOT NULL COMMENT 'SUCCESS/IDEMPOTENT/FAIL/REJECT',
  `http_status` int DEFAULT NULL,
  `err_code` int DEFAULT NULL,
  `request_body` mediumtext COMMENT '实际发给 2.0 的请求',
  `response_body` mediumtext,
  `duration_ms` int DEFAULT NULL,
  `error_msg` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_legacy_fund_attempt_push` (`push_id`, `attempt_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资金回写每次 HTTP 调用';

CREATE TABLE IF NOT EXISTS `ql_legacy_fund_error` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL COMMENT '租户',
  `push_id` bigint DEFAULT NULL,
  `attempt_id` bigint DEFAULT NULL,
  `user_id` bigint NOT NULL,
  `message_id` varchar(64) DEFAULT NULL COMMENT '无推送主记录时为空',
  `request_no` varchar(64) DEFAULT NULL,
  `api_code` varchar(40) NOT NULL,
  `err_code` int DEFAULT NULL,
  `action` varchar(16) NOT NULL COMMENT 'RETRY/PAUSE/HOLD',
  `error_msg` varchar(500) NOT NULL,
  `request_body` mediumtext,
  `response_body` mediumtext,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_legacy_fund_error_user` (`tenant_id`, `user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资金回写错误日志';

CREATE TABLE IF NOT EXISTS `ql_legacy_fund_user_gate` (
  `id` bigint NOT NULL,
  `tenant_id` varchar(20) NOT NULL,
  `user_id` bigint NOT NULL,
  `status` varchar(16) NOT NULL COMMENT 'RUN/PAUSED',
  `next_seq` int NOT NULL DEFAULT 1,
  `paused_push_id` bigint DEFAULT NULL,
  `paused_err_code` int DEFAULT NULL,
  `paused_reason` varchar(500) DEFAULT NULL,
  `paused_time` datetime DEFAULT NULL,
  `resume_user` varchar(64) DEFAULT NULL,
  `resume_time` datetime DEFAULT NULL,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(64) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_legacy_fund_gate_user` (`tenant_id`, `user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='资金回写用户停写';

-- 财务模块下两个菜单。超管重新登录后可见。
SET @CU = '1543837863788879871';
SET @FINANCE_MODULE = '2067110100000000001';
SET @SUPER_ROLE = '1570687866138206208';
SET @PUSH_MENU = '2068181800000000901';
SET @ERROR_MENU = '2068181800000000902';
SET @RESUME_BUTTON = '2068181800000000903';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @PUSH_MENU, '-1', '0', '资金回写', 'legacyFundPush', 'legacyFundPush', 'MENU',
       @FINANCE_MODULE, 'MENU', '/finance/legacyFundPush', 'finance/legacyFundPush/index', 'swap-outlined',
       'YES', 'YES', 'YES', 56,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @PUSH_MENU);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @ERROR_MENU, '-1', '0', '回写错误', 'legacyFundError', 'legacyFundError', 'MENU',
       @FINANCE_MODULE, 'MENU', '/finance/legacyFundError', 'finance/legacyFundError/index', 'warning-outlined',
       'YES', 'YES', 'YES', 57,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @ERROR_MENU);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MENU_TYPE`, `SORT_CODE`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @RESUME_BUTTON, '-1', @ERROR_MENU, '恢复', 'legacyFundGateResume', 'legacyFundGateResume', 'BUTTON',
       'BUTTON', 1,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @RESUME_BUTTON);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000911', '-1', @SUPER_ROLE, @PUSH_MENU, 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068181800000000901","buttonInfo":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @PUSH_MENU AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000912', '-1', @SUPER_ROLE, @ERROR_MENU, 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2068181800000000902","buttonInfo":["2068181800000000903"]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @ERROR_MENU AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000921', '-1', @SUPER_ROLE, '/finance/legacyFundPush/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/legacyFundPush/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/legacyFundPush/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000922', '-1', @SUPER_ROLE, '/finance/legacyFundPush/attemptPage', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/legacyFundPush/attemptPage","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/legacyFundPush/attemptPage' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000923', '-1', @SUPER_ROLE, '/finance/legacyFundError/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/legacyFundError/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/legacyFundError/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2068181800000000924', '-1', @SUPER_ROLE, '/finance/legacyFundGate/resume', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/finance/legacyFundGate/resume","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION`
    WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = '/finance/legacyFundGate/resume' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
);
