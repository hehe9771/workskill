-- 会员扩展：全量 active 业务角色 JSON（2026-07-18）
-- 若列已存在可忽略报错后继续

ALTER TABLE `member_user_ext`
  ADD COLUMN `role_codes_json` text NULL COMMENT 'active业务角色JSON[{roleId,beneficiaryCode,roleName,status}]' AFTER `special_identity`;
