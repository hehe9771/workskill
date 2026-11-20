-- content_article 增加发布状态（与 content_video 一致）
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260728_content_article_publish_status_mysql.sql

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'content_article'
      AND COLUMN_NAME = 'publish_status'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `content_article` ADD COLUMN `publish_status` varchar(32) DEFAULT ''PENDING'' COMMENT ''PUBLISHED/PENDING/REJECTED/FORCED_OFF'' AFTER `hot_show`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE `content_article`
SET `publish_status` = 'PENDING'
WHERE `publish_status` IS NULL OR `publish_status` = '';

SET @idx_exists := (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'content_article'
      AND INDEX_NAME = 'idx_publish_status'
);
SET @idx_ddl := IF(@idx_exists = 0,
    'ALTER TABLE `content_article` ADD INDEX `idx_publish_status` (`publish_status`)',
    'SELECT 1');
PREPARE idx_stmt FROM @idx_ddl;
EXECUTE idx_stmt;
DEALLOCATE PREPARE idx_stmt;
