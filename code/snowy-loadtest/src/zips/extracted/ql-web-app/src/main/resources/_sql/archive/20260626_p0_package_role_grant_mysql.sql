-- ============================================================
-- P0: 套餐购买触发身份变更
-- 给 shop_product 增加授予角色字段
-- 日期：2026-06-26
-- ============================================================

ALTER TABLE `shop_product`
    ADD COLUMN `grant_role_type_id` varchar(20) DEFAULT NULL COMMENT '购买后授予角色类型ID' AFTER `deposit_amount`;

ALTER TABLE `shop_product`
    ADD COLUMN `grant_role_level_id` varchar(20) DEFAULT NULL COMMENT '购买后授予角色层级ID' AFTER `grant_role_type_id`;
