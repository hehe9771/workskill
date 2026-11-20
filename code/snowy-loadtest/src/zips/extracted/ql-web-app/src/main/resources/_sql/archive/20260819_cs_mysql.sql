USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @CU = '1543837863788879871' COLLATE utf8mb4_general_ci;
SET @MALL = '2063985852143710210' COLLATE utf8mb4_general_ci;
SET @SUPER = '1570687866138206208' COLLATE utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `cs_agent` (
  `id` varchar(20) NOT NULL,
  `user_id` varchar(20) NOT NULL COMMENT 'sys_user.id',
  `welcome_text` varchar(500) DEFAULT NULL,
  `online` varchar(10) NOT NULL DEFAULT 'N',
  `max_session` int NOT NULL DEFAULT 50,
  `status` varchar(20) NOT NULL DEFAULT 'ENABLE',
  `avatar` varchar(500) DEFAULT NULL,
  `nickname` varchar(100) DEFAULT NULL,
  `delete_flag` varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_cs_agent_user` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_session` (
  `id` varchar(20) NOT NULL,
  `user_id` varchar(20) NOT NULL,
  `agent_id` varchar(20) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'queued',
  `channel` varchar(10) DEFAULT NULL,
  `last_msg_preview` varchar(255) DEFAULT NULL,
  `last_msg_type` int DEFAULT NULL,
  `last_msg_time` datetime DEFAULT NULL,
  `user_unread` int NOT NULL DEFAULT 0,
  `agent_unread` int NOT NULL DEFAULT 0,
  `user_online` varchar(10) NOT NULL DEFAULT 'N',
  `delete_flag` varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_cs_session_user_status` (`user_id`,`status`),
  KEY `idx_cs_session_agent` (`agent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_message` (
  `id` varchar(20) NOT NULL,
  `session_id` varchar(20) NOT NULL,
  `from_role` varchar(20) NOT NULL,
  `from_id` varchar(20) DEFAULT NULL,
  `msg_type` int NOT NULL,
  `content` text,
  `biz_id` varchar(20) DEFAULT NULL,
  `read_flag` varchar(10) NOT NULL DEFAULT 'N',
  `delete_flag` varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_cs_message_session` (`session_id`,`id`),
  KEY `idx_cs_message_dedupe` (`session_id`,`msg_type`,`biz_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_feedback` (
  `id` varchar(20) NOT NULL,
  `user_id` varchar(20) DEFAULT NULL,
  `content` varchar(1000) NOT NULL,
  `contact` varchar(100) DEFAULT NULL,
  `status` varchar(20) NOT NULL DEFAULT 'PENDING',
  `delete_flag` varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS `cs_config` (
  `id` varchar(20) NOT NULL,
  `work_start` varchar(8) NOT NULL DEFAULT '08:00',
  `work_end` varchar(8) NOT NULL DEFAULT '21:00',
  `default_welcome` varchar(500) DEFAULT NULL,
  `offline_hint` varchar(500) DEFAULT NULL,
  `delete_flag` varchar(20) NOT NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

INSERT INTO `cs_config` (
  `id`,`work_start`,`work_end`,`default_welcome`,`offline_hint`,
  `delete_flag`,`create_time`,`create_user`
)
SELECT '2068191900000000001','08:00','21:00','您好，有什么可以帮您','当前客服不在线，请留言',
  'NOT_DELETE',NOW(),@CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `cs_config` WHERE `id` = '2068191900000000001');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000100','-1','0','客服','mallCsCatalog','MallCsCat','MENU',@MALL,'CATALOG',
  '/mall/cs',NULL,'customer-service-outlined',NULL,'YES','YES','YES',55,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000100');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000101','-1','2068191900000000100','客服管理','csAgent','CsAgent','MENU',@MALL,'MENU',
  '/cs/agent','cs/agent/index',NULL,NULL,'YES','YES','YES',1,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000101');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000102','-1','2068191900000000100','离线留言','csFeedback','CsFeedback','MENU',@MALL,'MENU',
  '/cs/feedback','cs/feedback/index',NULL,NULL,'YES','YES','YES',2,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000102');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000103','-1','2068191900000000100','客服设置','csConfig','CsConfig','MENU',@MALL,'MENU',
  '/cs/config','cs/config/index',NULL,NULL,'YES','YES','YES',3,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000103');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000104','-1','2068191900000000100','聊天记录','csRecord','CsRecord','MENU',@MALL,'MENU',
  '/cs/record','cs/record/index',NULL,NULL,'YES','YES','YES',4,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000104');

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`ICON`,`COLOR`,`VISIBLE`,`DISPLAY_LAYOUT`,`KEEP_LIVE`,`SORT_CODE`,
  `EXT_JSON`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT '2068191900000000105','-1','2068191900000000100','工作台','csWorkbench','CsWorkbench','MENU',@MALL,'MENU',
  '/cs/workbench','cs/workbench/index',NULL,NULL,'NO','YES','NO',5,
  NULL,'NOT_DELETE',NOW(),@CU
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID`='2068191900000000105');

-- 按钮：权限码 = URL
INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`VISIBLE`,`SORT_CODE`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT v.id,'-1',v.parent_id,v.title,v.name,v.code,'BUTTON',@MALL,'BUTTON',
  v.path,NULL,'YES',v.sort_code,'NOT_DELETE',NOW(),@CU
FROM (
  SELECT '2068191900000000201' id,'2068191900000000101' parent_id,'分页' title,'csAgentPage' name,'CsAgentPage' code,'/shop/cs/agent/page' path,1 sort_code
  UNION ALL SELECT '2068191900000000202','2068191900000000101','新增','csAgentAdd','CsAgentAdd','/shop/cs/agent/add',2
  UNION ALL SELECT '2068191900000000203','2068191900000000101','编辑','csAgentEdit','CsAgentEdit','/shop/cs/agent/edit',3
  UNION ALL SELECT '2068191900000000204','2068191900000000101','删除','csAgentDelete','CsAgentDelete','/shop/cs/agent/delete',4
  UNION ALL SELECT '2068191900000000205','2068191900000000101','启停','csAgentSetStatus','CsAgentSetStatus','/shop/cs/agent/setStatus',5
  UNION ALL SELECT '2068191900000000211','2068191900000000103','详情','csConfigDetail','CsConfigDetail','/shop/cs/config/detail',1
  UNION ALL SELECT '2068191900000000212','2068191900000000103','保存','csConfigEdit','CsConfigEdit','/shop/cs/config/edit',2
  UNION ALL SELECT '2068191900000000221','2068191900000000102','分页','csFeedbackPage','CsFeedbackPage','/shop/cs/feedback/page',1
  UNION ALL SELECT '2068191900000000222','2068191900000000102','处理','csFeedbackEdit','CsFeedbackEdit','/shop/cs/feedback/edit',2
  UNION ALL SELECT '2068191900000000231','2068191900000000104','分页','csRecordPage','CsRecordPage','/shop/cs/record/page',1
  UNION ALL SELECT '2068191900000000232','2068191900000000104','消息','csRecordMessagePage','CsRecordMessagePage','/shop/cs/record/message/page',2
  UNION ALL SELECT '2068191900000000241','2068191900000000105','上线','csWorkbenchOnline','CsWorkbenchOnline','/shop/cs/workbench/online',1
  UNION ALL SELECT '2068191900000000242','2068191900000000105','会话分页','csWorkbenchSessionPage','CsWorkbenchSessionPage','/shop/cs/workbench/session/page',2
  UNION ALL SELECT '2068191900000000243','2068191900000000105','消息分页','csWorkbenchMessagePage','CsWorkbenchMessagePage','/shop/cs/workbench/message/page',3
  UNION ALL SELECT '2068191900000000244','2068191900000000105','发送','csWorkbenchMessageSend','CsWorkbenchMessageSend','/shop/cs/workbench/message/send',4
  UNION ALL SELECT '2068191900000000245','2068191900000000105','已读','csWorkbenchSessionRead','CsWorkbenchSessionRead','/shop/cs/workbench/session/read',5
  UNION ALL SELECT '2068191900000000246','2068191900000000105','上传','csWorkbenchUpload','CsWorkbenchUpload','/shop/cs/workbench/upload',6
  UNION ALL SELECT '2068191900000000247','2068191900000000105','用户资料','csWorkbenchUserDetail','CsWorkbenchUserDetail','/shop/cs/workbench/user/detail',7
  UNION ALL SELECT '2068191900000000248','2068191900000000105','选品','csWorkbenchProductPage','CsWorkbenchProductPage','/shop/cs/workbench/product/page',8
  UNION ALL SELECT '2068191900000000249','2068191900000000105','选订单','csWorkbenchOrderPage','CsWorkbenchOrderPage','/shop/cs/workbench/order/page',9
  UNION ALL SELECT '2068191900000000250','2068191900000000105','结束会话','csWorkbenchSessionClose','CsWorkbenchSessionClose','/shop/cs/workbench/session/close',10
) v
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = v.id COLLATE utf8mb4_general_ci);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT CONCAT('20681919000000003', LPAD(seq,2,'0')),'-1',@SUPER,rid,'SYS_ROLE_HAS_RESOURCE',
  CONCAT('{"menuId":"',rid,'","buttonInfo":[]}')
FROM (
  SELECT '2068191900000000100' rid, 1 seq UNION ALL
  SELECT '2068191900000000101', 2 UNION ALL
  SELECT '2068191900000000102', 3 UNION ALL
  SELECT '2068191900000000103', 4 UNION ALL
  SELECT '2068191900000000104', 5 UNION ALL
  SELECT '2068191900000000105', 6
) t
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
    AND `TARGET_ID` = t.rid COLLATE utf8mb4_general_ci
    AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE' COLLATE utf8mb4_general_ci
);

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2068191900000000105","buttonInfo":["2068191900000000241","2068191900000000242","2068191900000000243","2068191900000000244","2068191900000000245","2068191900000000246","2068191900000000247","2068191900000000248","2068191900000000249","2068191900000000250"]}'
WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
  AND `TARGET_ID` = '2068191900000000105' COLLATE utf8mb4_general_ci
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE' COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT v.id,'-1',@SUPER,v.path,'SYS_ROLE_HAS_PERMISSION',
  CONCAT('{"apiUrl":"',v.path,'","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}')
FROM (
  SELECT '2068191900000000341' id,'/shop/cs/workbench/online' path
  UNION ALL SELECT '2068191900000000342','/shop/cs/workbench/session/page'
  UNION ALL SELECT '2068191900000000343','/shop/cs/workbench/message/page'
  UNION ALL SELECT '2068191900000000344','/shop/cs/workbench/message/send'
  UNION ALL SELECT '2068191900000000345','/shop/cs/workbench/session/read'
  UNION ALL SELECT '2068191900000000346','/shop/cs/workbench/upload'
  UNION ALL SELECT '2068191900000000347','/shop/cs/workbench/user/detail'
  UNION ALL SELECT '2068191900000000348','/shop/cs/workbench/product/page'
  UNION ALL SELECT '2068191900000000349','/shop/cs/workbench/order/page'
  UNION ALL SELECT '2068191900000000350','/shop/cs/workbench/session/close'
) v
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
    AND `TARGET_ID` = v.path COLLATE utf8mb4_general_ci
    AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION' COLLATE utf8mb4_general_ci
);
