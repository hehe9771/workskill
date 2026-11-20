-- ============================================================
-- 商品分佣规则接口权限：按钮资源 + Sa-Token URL 权限
-- 日期：2026-08-27
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260827_order_alloc_rule_perm_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @CU = '1543837863788879871' COLLATE utf8mb4_general_ci;
SET @MALL = '2063985852143710210' COLLATE utf8mb4_general_ci;
SET @SUPER = '1570687866138206208' COLLATE utf8mb4_general_ci;
-- 现有「商品管理」菜单，见 20260712_shop_product_manage_audit_mysql.sql
SET @PRODUCT_MENU = '2065826003033853953' COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`VISIBLE`,`SORT_CODE`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT v.id,'-1',@PRODUCT_MENU,v.title,v.name,v.path,'BUTTON',@MALL,'BUTTON',
  v.path,NULL,'YES',v.sort_code,'NOT_DELETE',NOW(),@CU
FROM (
  SELECT '2068270500000000501' id,'商品分配规则列表' title,'orderBusinessAllocRuleList' name,'/order/business/allocRule/list' path,51 sort_code
  UNION ALL SELECT '2068270500000000502','添加商品分配规则','orderBusinessAllocRuleAdd','/order/business/allocRule/add',52
  UNION ALL SELECT '2068270500000000503','删除商品分配规则','orderBusinessAllocRuleDelete','/order/business/allocRule/delete',53
  UNION ALL SELECT '2068270500000000504','保存商品分配规则','orderBusinessAllocRuleSaveBatch','/order/business/allocRule/saveBatch',54
  UNION ALL SELECT '2068270500000000505','订单分配明细','orderBusinessAllocDetail','/order/business/allocDetail',55
) v
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = v.id COLLATE utf8mb4_general_ci);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT v.id,'-1',@SUPER,v.path,'SYS_ROLE_HAS_PERMISSION',
  CONCAT('{"apiUrl":"',v.path,'","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}')
FROM (
  SELECT '2068270500000000601' id,'/order/business/allocRule/list' path
  UNION ALL SELECT '2068270500000000602','/order/business/allocRule/add'
  UNION ALL SELECT '2068270500000000603','/order/business/allocRule/delete'
  UNION ALL SELECT '2068270500000000604','/order/business/allocRule/saveBatch'
  UNION ALL SELECT '2068270500000000605','/order/business/allocDetail'
) v
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
    AND `TARGET_ID` = v.path COLLATE utf8mb4_general_ci
    AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION' COLLATE utf8mb4_general_ci
);

