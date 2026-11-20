-- 超时自动关单标识，并恢复「设置」模块下的交易设置菜单

SET @db := DATABASE();

SET @has_col := (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'cancel_type'
);
SET @ddl := IF(@has_col = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `cancel_type` varchar(16) NULL COMMENT ''取消来源 AUTO超时自动关单'' AFTER `cancel_time`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE shop_order o
INNER JOIN shop_order_log l
    ON l.order_id = o.id
   AND l.action_type = 'CANCEL'
   AND l.action_desc = '取消订单'
   AND (l.operator_id IS NULL OR l.operator_id = '')
SET o.cancel_type = 'AUTO'
WHERE o.order_status = '50'
  AND o.pay_status = '10'
  AND o.cancel_time >= '2026-10-13 23:42:00'
  AND o.create_time <= DATE_SUB(o.cancel_time, INTERVAL 1430 MINUTE)
  AND (o.cancel_type IS NULL OR o.cancel_type = '');

UPDATE sys_resource
SET DELETE_FLAG = 'NOT_DELETE',
    VISIBLE = 'YES',
    PARENT_ID = '0',
    MODULE = '2067120100000000001',
    SORT_CODE = 12,
    UPDATE_TIME = NOW()
WHERE ID = '2067120100000000003';

INSERT INTO sys_relation (ID, TENANT_ID, OBJECT_ID, TARGET_ID, CATEGORY, EXT_JSON)
SELECT '2067121400000000001', '-1', '1570687866138206208', '2067120100000000003', 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2067120100000000003","buttonInfo":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_relation
    WHERE OBJECT_ID = '1570687866138206208'
      AND TARGET_ID = '2067120100000000003'
      AND CATEGORY = 'SYS_ROLE_HAS_RESOURCE'
);

INSERT INTO sys_relation (ID, TENANT_ID, OBJECT_ID, TARGET_ID, CATEGORY, EXT_JSON)
SELECT '2067121400000000002', '-1', '1570687866138206208', '/shopconfig/trade/detail', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shopconfig/trade/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_relation
    WHERE OBJECT_ID = '1570687866138206208' AND TARGET_ID = '/shopconfig/trade/detail' AND CATEGORY = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO sys_relation (ID, TENANT_ID, OBJECT_ID, TARGET_ID, CATEGORY, EXT_JSON)
SELECT '2067121400000000003', '-1', '1570687866138206208', '/shopconfig/trade/save', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shopconfig/trade/save","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_relation
    WHERE OBJECT_ID = '1570687866138206208' AND TARGET_ID = '/shopconfig/trade/save' AND CATEGORY = 'SYS_ROLE_HAS_PERMISSION'
);

INSERT INTO sys_relation (ID, TENANT_ID, OBJECT_ID, TARGET_ID, CATEGORY, EXT_JSON)
SELECT '2067121400000000004', '-1', '1570687866138206208', '/shopconfig/trade/runScheduledTasks', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shopconfig/trade/runScheduledTasks","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM sys_relation
    WHERE OBJECT_ID = '1570687866138206208' AND TARGET_ID = '/shopconfig/trade/runScheduledTasks' AND CATEGORY = 'SYS_ROLE_HAS_PERMISSION'
);
