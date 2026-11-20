-- 修复财务菜单中文乱码 + 各子菜单独立组件路径（避免 Vue 路由 name 冲突）
-- 用法: mysql ... --default-character-set=utf8mb4 ql-cloud-ent < 20260730_finance_menu_utf8_fix_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE` SET `TITLE` = '财务' WHERE `ID` = '2067110100000000001';

UPDATE `SYS_RESOURCE` SET `TITLE` = '财务驾驶舱', `COMPONENT` = 'finance/dashboard/index', `ICON` = 'appstore-outlined' WHERE `ID` = '2067110200000000001';
UPDATE `SYS_RESOURCE` SET `TITLE` = '收支汇总', `COMPONENT` = 'finance/incomeExpense/index', `ICON` = 'wallet-outlined' WHERE `ID` = '2067110200000000002';
UPDATE `SYS_RESOURCE` SET `TITLE` = '账户管理', `COMPONENT` = 'finance/account/index', `ICON` = 'team-outlined' WHERE `ID` = '2067110100000000005';
UPDATE `SYS_RESOURCE` SET `TITLE` = '入账管理', `COMPONENT` = 'finance/revenue/index', `ICON` = 'import-outlined' WHERE `ID` = '2067110100000000006';
UPDATE `SYS_RESOURCE` SET `TITLE` = '提现管理', `COMPONENT` = 'finance/cash/index', `ICON` = 'export-outlined' WHERE `ID` = '2067110100000000004';
UPDATE `SYS_RESOURCE` SET `TITLE` = '红包管理', `COMPONENT` = 'finance/redPacket/index', `ICON` = 'gift-outlined' WHERE `ID` = '2067110200000000003';
UPDATE `SYS_RESOURCE` SET `TITLE` = '转账管理', `COMPONENT` = 'finance/transfer/index', `ICON` = 'swap-outlined' WHERE `ID` = '2067110200000000004';
UPDATE `SYS_RESOURCE` SET `TITLE` = '风控管理', `COMPONENT` = 'finance/risk/index', `ICON` = 'safety-outlined' WHERE `ID` = '2067110200000000005';
UPDATE `SYS_RESOURCE` SET `TITLE` = '对账管理', `COMPONENT` = 'finance/reconciliation/index', `ICON` = 'file-done-outlined' WHERE `ID` = '2067110200000000006';
UPDATE `SYS_RESOURCE` SET `TITLE` = '操作日志', `COMPONENT` = 'finance/audit/index', `ICON` = 'file-text-outlined' WHERE `ID` = '2067110100000000007';
UPDATE `SYS_RESOURCE` SET `TITLE` = '资金溯源', `COMPONENT` = 'finance/trace/index', `ICON` = 'node-index-outlined' WHERE `ID` = '2067110200000000007';
UPDATE `SYS_RESOURCE` SET `TITLE` = '报表中心', `COMPONENT` = 'finance/report/index', `ICON` = 'bar-chart-outlined' WHERE `ID` = '2067110200000000008';
UPDATE `SYS_RESOURCE` SET `TITLE` = '结算记录', `COMPONENT` = 'finance/settled/index', `ICON` = 'file-done-outlined' WHERE `ID` = '2067110100000000002';
UPDATE `SYS_RESOURCE` SET `TITLE` = '充值记录', `COMPONENT` = 'finance/recharge/index', `ICON` = 'wallet-outlined' WHERE `ID` = '2067110100000000003';
UPDATE `SYS_RESOURCE` SET `TITLE` = '货币配置', `COMPONENT` = 'finance/currencyConfig/index', `ICON` = 'gold-outlined' WHERE `ID` = '2067110200000000009';
