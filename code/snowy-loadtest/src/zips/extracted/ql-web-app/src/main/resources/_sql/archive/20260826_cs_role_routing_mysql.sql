USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

ALTER TABLE `cs_config`
  ADD COLUMN `visible_role_codes` varchar(2000) DEFAULT NULL COMMENT '可咨询角色 JSON，空=不限制' AFTER `offline_hint`;

ALTER TABLE `cs_agent`
  ADD COLUMN `service_role_codes` varchar(2000) DEFAULT NULL COMMENT '服务对象角色 JSON，空=全部' AFTER `nickname`;

ALTER TABLE `cs_session`
  ADD COLUMN `entry_role` varchar(50) NOT NULL DEFAULT 'member' COMMENT '进线角色' AFTER `channel`;

UPDATE `cs_session` SET `entry_role` = 'member' WHERE `entry_role` IS NULL OR `entry_role` = '';
