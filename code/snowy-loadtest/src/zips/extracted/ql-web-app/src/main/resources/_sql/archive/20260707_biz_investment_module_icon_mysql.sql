-- ============================================================
-- 招商中心：模块图标 + 菜单图标补全
-- 日期：2026-07-07
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260707_biz_investment_module_icon_mysql.sql
-- ============================================================

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE`
SET `ICON` = 'fund-projection-screen-outlined', `COLOR` = '#13C2C2', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000001' AND `TITLE` = '招商中心';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'solution-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000002' AND `TITLE` = '招商角色';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'shopping-cart-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000003' AND `TITLE` = '订单分配规则';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'rise-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000004' AND `TITLE` = '业绩阶梯';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'aim-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000005' AND `TITLE` = '订金对赌';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'gift-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000006' AND `TITLE` = '权益配置';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'container-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000007' AND `TITLE` = '权益管理';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'filter-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000008' AND `TITLE` = '对赌排除';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'branches-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000009' AND `TITLE` = '前置条件';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'dollar-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067200000000000010' AND `TITLE` = '收益流水';
