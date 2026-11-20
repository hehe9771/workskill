-- 商品标签可见身份改挂到指定会员：有会员的标签把原标签级身份复制到每个会员行
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product_tag_identity' AND COLUMN_NAME = 'user_id'),
    'SELECT 1',
    'ALTER TABLE `shop_product_tag_identity` ADD COLUMN `user_id` bigint NULL COMMENT ''指定会员用户ID，空表示未挂会员的标签级身份'' AFTER `tag_id`'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product_tag_identity' AND INDEX_NAME = 'uk_tag_identity'),
    'ALTER TABLE `shop_product_tag_identity` DROP INDEX `uk_tag_identity`',
    'SELECT 1'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @base := (SELECT IFNULL(MAX(`id`), 0) FROM `shop_product_tag_identity`);

INSERT INTO `shop_product_tag_identity`
    (`id`, `tenant_id`, `tag_id`, `user_id`, `identity_code`, `delete_flag`, `create_time`, `update_time`)
SELECT
    @base + ROW_NUMBER() OVER (ORDER BY m.id, i.id),
    m.tenant_id,
    m.tag_id,
    m.user_id,
    i.identity_code,
    'NOT_DELETE',
    NOW(),
    NOW()
FROM `shop_product_tag_member` m
INNER JOIN `shop_product_tag_identity` i
    ON i.tag_id = m.tag_id AND i.user_id IS NULL
WHERE (m.delete_flag IS NULL OR m.delete_flag = 'NOT_DELETE')
  AND (i.delete_flag IS NULL OR i.delete_flag = 'NOT_DELETE')
  AND NOT EXISTS (
      SELECT 1 FROM `shop_product_tag_identity` x
      WHERE x.tag_id = m.tag_id
        AND x.user_id = m.user_id
        AND x.identity_code = i.identity_code
        AND (x.delete_flag IS NULL OR x.delete_flag = 'NOT_DELETE')
  );

DELETE i FROM `shop_product_tag_identity` i
WHERE i.user_id IS NULL
  AND EXISTS (
      SELECT 1 FROM `shop_product_tag_member` m
      WHERE m.tag_id = i.tag_id
        AND (m.delete_flag IS NULL OR m.delete_flag = 'NOT_DELETE')
  );

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product_tag_identity' AND INDEX_NAME = 'uk_tag_user_identity'),
    'SELECT 1',
    'ALTER TABLE `shop_product_tag_identity` ADD UNIQUE KEY `uk_tag_user_identity` (`tag_id`, `user_id`, `identity_code`)'
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;
