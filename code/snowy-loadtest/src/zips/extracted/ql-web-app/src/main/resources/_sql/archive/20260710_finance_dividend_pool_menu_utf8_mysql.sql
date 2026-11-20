-- 修复资金池管理菜单中文标题
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
UPDATE `SYS_RESOURCE` SET `TITLE` = '资金池管理' WHERE `ID` = '2067110200000000010';
UPDATE `finance_dividend_pool` SET `pool_name` = '联创分红资金池', `period_label` = '长期' WHERE `pool_no` = 'DP-COFOUNDER';
UPDATE `finance_dividend_pool` SET `pool_name` = '股东分红资金池', `period_label` = '长期' WHERE `pool_no` = 'DP-SHAREHOLDER';
UPDATE `finance_dividend_distribution` SET `beneficiary_code` = 'shareholder', `role_name` = '股东角色', `user_name` = '测试用户' WHERE `id` IN ('9902','9903');
