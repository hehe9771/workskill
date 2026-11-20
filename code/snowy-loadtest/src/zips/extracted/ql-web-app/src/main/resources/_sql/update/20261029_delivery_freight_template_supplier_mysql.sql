-- 运费模板归属供应商。supplier_id 为空表示平台模板，现有行不回填。

ALTER TABLE `delivery_freight_template`
  ADD COLUMN `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID，空=平台模板' AFTER `tenant_id`,
  ADD KEY `idx_freight_template_supplier` (`supplier_id`, `status`);

UPDATE `supplier_admin`
SET `menu_codes` = CASE
    WHEN `menu_codes` IS NULL OR `menu_codes` = '' THEN 'dashboard,product,order,finance,setting,freight'
    ELSE CONCAT(`menu_codes`, ',freight')
END
WHERE `delete_flag` = 'NOT_DELETE'
  AND (`menu_codes` IS NULL OR `menu_codes` = '' OR FIND_IN_SET('freight', `menu_codes`) = 0);
