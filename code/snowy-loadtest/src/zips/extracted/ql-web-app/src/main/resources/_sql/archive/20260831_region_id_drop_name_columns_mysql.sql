-- ============================================================
-- 上线稳定后再跑：地区名称列清理（Task 11）
-- 本文件仅供后续人工执行，今天不执行。
-- 禁止删除 shop_order_address 的 province/city/district。
-- 前置条件（必须由人工确认，禁止自动化 runner 直接执行）：
-- 1. BizRole、MemberUserAddress、DeliveryFreightRule、
--    DeliveryFreightUndeliverable 已移除待删字段或标记为 @TableField(exist = false)。
-- 2. Java/SQL 中已无这些待删名称列的读写；仍不得删除 shop_order_address 名称列。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `member_user_address`
    DROP COLUMN `province`,
    DROP COLUMN `city`,
    DROP COLUMN `district`;

ALTER TABLE `biz_role`
    DROP COLUMN `province`,
    DROP COLUMN `city`,
    DROP COLUMN `district`;

ALTER TABLE `delivery_freight_rule`
    DROP COLUMN `region`;

ALTER TABLE `delivery_freight_undeliverable`
    DROP COLUMN `region`;
