-- 存量地区名称回填 ID：对照表带主键，避免百万级 JOIN 派生表卡死。
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;

DROP TABLE IF EXISTS `_tmp_region_city_map`;
DROP TABLE IF EXISTS `_tmp_region_district_map`;

CREATE TABLE `_tmp_region_city_map` (
  `parent_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `region_name` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`parent_id`, `region_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

CREATE TABLE `_tmp_region_district_map` (
  `parent_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `region_name` varchar(191) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  PRIMARY KEY (`parent_id`, `region_name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

INSERT INTO `_tmp_region_city_map` (`parent_id`, `region_name`, `id`)
SELECT `parent_id`, `region_name`, MIN(`id`)
FROM `shop_config_region`
WHERE `region_level` = 2 AND `delete_flag` = 'NOT_DELETE'
  AND CHAR_LENGTH(`region_name`) <= 191
GROUP BY `parent_id`, `region_name`
HAVING COUNT(*) = 1;

INSERT INTO `_tmp_region_district_map` (`parent_id`, `region_name`, `id`)
SELECT `parent_id`, `region_name`, MIN(`id`)
FROM `shop_config_region`
WHERE `region_level` = 3 AND `delete_flag` = 'NOT_DELETE'
  AND CHAR_LENGTH(`region_name`) <= 191
GROUP BY `parent_id`, `region_name`
HAVING COUNT(*) = 1;

UPDATE `member_user_address` a
JOIN (
    SELECT `region_name`, MIN(`id`) AS `id`
    FROM `shop_config_region`
    WHERE `region_level` = 1 AND `parent_id` = '0' AND `delete_flag` = 'NOT_DELETE'
    GROUP BY `region_name`
    HAVING COUNT(*) = 1
) p ON p.`region_name` = a.`province`
SET a.`province_id` = p.`id`
WHERE a.`province_id` IS NULL AND a.`province` IS NOT NULL;

UPDATE `member_user_address` a
JOIN `_tmp_region_city_map` c ON c.`parent_id` = a.`province_id` AND c.`region_name` = a.`city`
SET a.`city_id` = c.`id`
WHERE a.`city_id` IS NULL AND a.`city` IS NOT NULL AND a.`province_id` IS NOT NULL;

UPDATE `member_user_address` a
JOIN `_tmp_region_district_map` d ON d.`parent_id` = a.`city_id` AND d.`region_name` = a.`district`
SET a.`district_id` = d.`id`
WHERE a.`district_id` IS NULL AND a.`district` IS NOT NULL AND a.`city_id` IS NOT NULL;

UPDATE `shop_order_address` a
JOIN (
    SELECT `region_name`, MIN(`id`) AS `id`
    FROM `shop_config_region`
    WHERE `region_level` = 1 AND `parent_id` = '0' AND `delete_flag` = 'NOT_DELETE'
    GROUP BY `region_name`
    HAVING COUNT(*) = 1
) p ON p.`region_name` = a.`province`
SET a.`province_id` = p.`id`
WHERE a.`province_id` IS NULL AND a.`province` IS NOT NULL;

UPDATE `shop_order_address` a
JOIN `_tmp_region_city_map` c ON c.`parent_id` = a.`province_id` AND c.`region_name` = a.`city`
SET a.`city_id` = c.`id`
WHERE a.`city_id` IS NULL AND a.`city` IS NOT NULL AND a.`province_id` IS NOT NULL;

UPDATE `shop_order_address` a
JOIN `_tmp_region_district_map` d ON d.`parent_id` = a.`city_id` AND d.`region_name` = a.`district`
SET a.`district_id` = d.`id`
WHERE a.`district_id` IS NULL AND a.`district` IS NOT NULL AND a.`city_id` IS NOT NULL;

UPDATE `biz_role` a
JOIN (
    SELECT `region_name`, MIN(`id`) AS `id`
    FROM `shop_config_region`
    WHERE `region_level` = 1 AND `parent_id` = '0' AND `delete_flag` = 'NOT_DELETE'
    GROUP BY `region_name`
    HAVING COUNT(*) = 1
) p ON p.`region_name` = a.`province`
SET a.`province_id` = p.`id`
WHERE a.`province_id` IS NULL AND a.`province` IS NOT NULL;

UPDATE `biz_role` a
JOIN `_tmp_region_city_map` c ON c.`parent_id` = a.`province_id` AND c.`region_name` = a.`city`
SET a.`city_id` = c.`id`
WHERE a.`city_id` IS NULL AND a.`city` IS NOT NULL AND a.`province_id` IS NOT NULL;

UPDATE `biz_role` a
JOIN `_tmp_region_district_map` d ON d.`parent_id` = a.`city_id` AND d.`region_name` = a.`district`
SET a.`district_id` = d.`id`
WHERE a.`district_id` IS NULL AND a.`district` IS NOT NULL AND a.`city_id` IS NOT NULL;

UPDATE `delivery_freight_rule` f
JOIN `shop_config_region` p
  ON p.`region_name` = TRIM(SUBSTRING_INDEX(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', 1))
 AND p.`region_level` = 1 AND p.`parent_id` = '0' AND p.`delete_flag` = 'NOT_DELETE'
JOIN `shop_config_region` c
  ON c.`region_name` = TRIM(SUBSTRING_INDEX(SUBSTRING_INDEX(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', 2), '/', -1))
 AND c.`region_level` = 2 AND c.`parent_id` = p.`id` AND c.`delete_flag` = 'NOT_DELETE'
JOIN `shop_config_region` d
  ON d.`region_name` = TRIM(SUBSTRING_INDEX(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', -1))
 AND d.`region_level` = 3 AND d.`parent_id` = c.`id` AND d.`delete_flag` = 'NOT_DELETE'
SET f.`region_id` = d.`id`
WHERE f.`region_id` IS NULL AND f.`region` IS NOT NULL
  AND (LENGTH(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/')) - LENGTH(REPLACE(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', ''))) = 2;

UPDATE `delivery_freight_rule` f
JOIN `shop_config_region` p
  ON p.`region_name` = TRIM(SUBSTRING_INDEX(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', 1))
 AND p.`region_level` = 1 AND p.`parent_id` = '0' AND p.`delete_flag` = 'NOT_DELETE'
JOIN `shop_config_region` c
  ON c.`region_name` = TRIM(SUBSTRING_INDEX(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', -1))
 AND c.`region_level` = 2 AND c.`parent_id` = p.`id` AND c.`delete_flag` = 'NOT_DELETE'
SET f.`region_id` = c.`id`
WHERE f.`region_id` IS NULL AND f.`region` IS NOT NULL
  AND (LENGTH(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/')) - LENGTH(REPLACE(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'), '/', ''))) = 1;

UPDATE `delivery_freight_rule` f
JOIN `shop_config_region` p
  ON p.`region_name` = TRIM(REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/'))
 AND p.`region_level` = 1 AND p.`parent_id` = '0' AND p.`delete_flag` = 'NOT_DELETE'
SET f.`region_id` = p.`id`
WHERE f.`region_id` IS NULL AND f.`region` IS NOT NULL
  AND REPLACE(REPLACE(f.`region`, '／', '/'), ',', '/') NOT LIKE '%/%';

DROP TABLE IF EXISTS `_tmp_region_city_map`;
DROP TABLE IF EXISTS `_tmp_region_district_map`;
