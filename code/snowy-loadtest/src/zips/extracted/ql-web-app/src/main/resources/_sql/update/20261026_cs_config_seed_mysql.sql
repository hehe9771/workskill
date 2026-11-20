-- 客服全局配置默认行。baseline 只建表不插数据，cs_config 为空时 C 端 bootstrap 抛「客服配置不存在」。
-- 日期：2026-10-26
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

INSERT INTO `cs_config` (
  `id`, `work_start`, `work_end`, `default_welcome`, `offline_hint`,
  `visible_role_codes`, `auto_reply_enable`, `delete_flag`, `create_time`
)
SELECT 2068191900000000001, '08:00', '21:00', '您好，有什么可以帮您', '当前客服不在线，请留言',
  NULL, 'N', 'NOT_DELETE', NOW()
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `cs_config` WHERE `id` = 2068191900000000001
);
