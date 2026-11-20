-- ============================================================
-- P1 API 权限：资金溯源 + 营销占位功能
-- 日期：2026-07-02
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

INSERT INTO `SYS_RELATION`
SELECT '2067110700000000210', '-1', '1570687866138206208', '/finance/trace/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/finance/trace/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067110700000000210');

INSERT INTO `SYS_RELATION`
SELECT '2067070400000000101', '-1', '1570687866138206208', '/marketing/lottery/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/lottery/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067070400000000101');

INSERT INTO `SYS_RELATION`
SELECT '2067070400000000102', '-1', '1570687866138206208', '/marketing/seckill/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067070400000000102');

INSERT INTO `SYS_RELATION`
SELECT '2067070400000000103', '-1', '1570687866138206208', '/marketing/giftcard/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/giftcard/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `ID` = '2067070400000000103');
