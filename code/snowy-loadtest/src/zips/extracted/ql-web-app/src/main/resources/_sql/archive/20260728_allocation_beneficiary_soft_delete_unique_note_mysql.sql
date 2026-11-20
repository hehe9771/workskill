-- ============================================================
-- 分配角色：软删后允许同编码重新新增（清理说明，逻辑已在后端处理）
-- 说明：uk_beneficiary_code 仅绑 beneficiary_code，软删行仍占唯一键。
--       后端 add/edit 已改为含软删查重，并对 DELETED 行物理删除后再插入。
-- 可选：清理历史软删残留（按需执行，非必须）
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 查看会挡住「重新新增」的软删编码
-- SELECT id, beneficiary_code, beneficiary_name, delete_flag, create_time
-- FROM biz_allocation_beneficiary
-- WHERE delete_flag = 'DELETED'
-- ORDER BY update_time DESC;
