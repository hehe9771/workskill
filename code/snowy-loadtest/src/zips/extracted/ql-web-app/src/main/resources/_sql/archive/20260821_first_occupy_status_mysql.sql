-- ============================================================
-- 首单体验占用：experience_seq + occupy_status，活行唯一
-- 日期：2026-08-21
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260821_first_occupy_status_mysql.sql
--
-- 若 ADD UNIQUE 失败，先查重复：
-- SELECT user_id, product_id, experience_seq, delete_flag, COUNT(*) c
-- FROM shop_user_product_first
-- GROUP BY user_id, product_id, experience_seq, delete_flag HAVING c>1;
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @col_seq := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_user_product_first'
      AND COLUMN_NAME = 'experience_seq'
);
SET @sql := IF(@col_seq = 0,
    'ALTER TABLE `shop_user_product_first` ADD COLUMN `experience_seq` int NOT NULL DEFAULT 1 COMMENT ''体验序号，从1起'' AFTER `order_id`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_st := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_user_product_first'
      AND COLUMN_NAME = 'occupy_status'
);
SET @sql := IF(@col_st = 0,
    'ALTER TABLE `shop_user_product_first` ADD COLUMN `occupy_status` varchar(16) NOT NULL DEFAULT ''PAID'' COMMENT ''RESERVED待支付占用/PAID已支付/RELEASED已释放'' AFTER `experience_seq`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `shop_user_product_first` t
JOIN (
    SELECT id,
           ROW_NUMBER() OVER (
               PARTITION BY user_id, product_id, delete_flag
               ORDER BY create_time, id
           ) AS seq
    FROM `shop_user_product_first`
) s ON t.id = s.id
SET t.experience_seq = s.seq,
    t.occupy_status = IFNULL(NULLIF(t.occupy_status, ''), 'PAID');

SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_user_product_first'
      AND INDEX_NAME = 'uk_user_product_seq_del'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `shop_user_product_first` ADD UNIQUE INDEX `uk_user_product_seq_del` (`user_id`, `product_id`, `experience_seq`, `delete_flag`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
