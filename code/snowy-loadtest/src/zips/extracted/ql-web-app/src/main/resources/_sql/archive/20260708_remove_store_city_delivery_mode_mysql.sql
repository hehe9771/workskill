-- 停用「门店配送-同城配送」配送方式
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `dev_dict`
SET `delete_flag` = 'DELETED', `update_time` = NOW()
WHERE `dict_value` = 'STORE_CITY'
  AND `parent_id` IN (
    SELECT `id` FROM (
      SELECT `id` FROM `dev_dict` WHERE `dict_value` = 'DELIVERY_MODE' AND `parent_id` = '0' LIMIT 1
    ) AS `dm`
  );

UPDATE `shop_product`
SET `delivery_mode` = NULLIF(
  TRIM(BOTH ',' FROM REPLACE(CONCAT(',', IFNULL(`delivery_mode`, ''), ','), ',STORE_CITY,', ',')),
  ''
)
WHERE IFNULL(`delivery_mode`, '') LIKE '%STORE_CITY%';
