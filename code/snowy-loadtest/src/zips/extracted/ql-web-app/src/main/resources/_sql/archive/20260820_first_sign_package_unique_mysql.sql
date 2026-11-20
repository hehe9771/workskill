-- ============================================================
-- 首单签到包 (order_id, product_id, experience_seq) 唯一，防并发支付回调重复发包
-- 日期：2026-08-20
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260820_first_sign_package_unique_mysql.sql
--
-- MemberFirstOrderSign 继承 CommonEntity，delete_flag 为 @TableLogic。
-- 三列 UNIQUE 会让软删行仍占键，无法再插入同键活行。
-- 与 logistics_plant_inventory.uk_plant_product_delete 一样带上 delete_flag，
-- 拒绝活行重复；同键最多一条 DELETED。
-- 不要给 shop_product_first_sign_rule 加 UNIQUE+delete_flag。
--
-- 若 ADD UNIQUE 失败，先查重复：
-- SELECT order_id, product_id, experience_seq, delete_flag, COUNT(*) c
-- FROM member_first_order_sign
-- GROUP BY order_id, product_id, experience_seq, delete_flag HAVING c>1;
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

UPDATE `member_first_order_sign`
SET `experience_seq` = 1
WHERE `experience_seq` IS NULL;

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_first_order_sign'
      AND INDEX_NAME = 'uk_first_sign_order_product_seq_del'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `member_first_order_sign` ADD UNIQUE INDEX `uk_first_sign_order_product_seq_del` (`order_id`, `product_id`, `experience_seq`, `delete_flag`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
