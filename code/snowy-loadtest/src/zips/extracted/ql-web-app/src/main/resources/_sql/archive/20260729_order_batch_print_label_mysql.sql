-- ============================================================
-- 订单批量打印面单：扩展电子面单配置 + API 权限
-- 日期：2026-07-29
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260729_order_batch_print_label_mysql.sql
-- 运行后还需在 DevConfig 配置：QL_KUAIDI100_KEY、QL_KUAIDI100_SECRET（电子面单签名）
-- ============================================================
SET NAMES utf8mb4;

-- 扩展 delivery_label_setting
ALTER TABLE `delivery_label_setting`
  ADD COLUMN `template_id` varchar(64) NULL COMMENT '快递100面单模板tempId' AFTER `net`,
  ADD COLUMN `send_name` varchar(64) NULL COMMENT '寄件人姓名' AFTER `template_id`,
  ADD COLUMN `send_mobile` varchar(32) NULL COMMENT '寄件人手机' AFTER `send_name`,
  ADD COLUMN `send_addr` varchar(255) NULL COMMENT '寄件人完整地址' AFTER `send_mobile`;

-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067292930000000001' AS id, '-1' AS tenant, '1570687866138206208' AS role_id,
           '/order/manage/batchPrintLabel' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat,
           '{"apiUrl":"/order/manage/batchPrintLabel","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067292931000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` REGEXP '^/order/manage/batchPrintLabel'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
