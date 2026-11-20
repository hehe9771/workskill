-- 补齐服务商D的上级服务商代理链，使「服务商直推」场景下 PARENT_SERVICE_PROVIDER 可解析受益人
-- 服务商D(2067200100000000004) → 上级服务商(2067200100000000504)
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `agent_user`
SET `parent_user_id` = '2067200100000000504',
    `update_time` = NOW()
WHERE `user_id` = '2067200100000000004'
  AND (`parent_user_id` IS NULL OR `parent_user_id` = '');
