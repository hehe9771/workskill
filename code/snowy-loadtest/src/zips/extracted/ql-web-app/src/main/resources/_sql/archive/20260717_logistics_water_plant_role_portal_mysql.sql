-- 水厂角色门户：绑定 biz_role / C 端用户
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `logistics_water_plant`
    ADD COLUMN `role_id` varchar(32) DEFAULT NULL COMMENT '绑定角色ID' AFTER `account`;

ALTER TABLE `logistics_water_plant`
    ADD COLUMN `user_id` varchar(32) DEFAULT NULL COMMENT '绑定C端用户ID' AFTER `role_id`;
