-- 供应商门户 Phase2：测试种子 + API 权限
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file

SET @CU = '1543837863788879871';
SET @SUPPLIER_ID = '2067140100000000001';
SET @ROLE = '1570687866138206208';

-- 门户 API 权限（超管角色，便于网关/直连测试）
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000001', '-1', @ROLE, '/supplier/portal/product/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000002', '-1', @ROLE, '/supplier/portal/product/add', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/add' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000003', '-1', @ROLE, '/supplier/portal/product/submitAudit', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/product/submitAudit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/product/submitAudit' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000004', '-1', @ROLE, '/supplier/portal/order/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/order/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/order/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000005', '-1', @ROLE, '/supplier/portal/order/ship', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/order/ship","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/order/ship' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000006', '-1', @ROLE, '/supplier/portal/capital/page', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/page' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000007', '-1', @ROLE, '/supplier/portal/capital/summary', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/summary","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/summary' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000008', '-1', @ROLE, '/supplier/portal/capital/reconciliation', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/supplier/portal/capital/reconciliation","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/supplier/portal/capital/reconciliation' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067160100000000009', '-1', @ROLE, '/shop/product/supplierAuditPass', 'SYS_ROLE_HAS_PERMISSION',
       '{"apiUrl":"/shop/product/supplierAuditPass","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `SYS_RELATION` WHERE `TARGET_ID` = '/shop/product/supplierAuditPass' AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION');

-- 测试订单：待发货
INSERT INTO `shop_order` (
    `id`, `tenant_id`, `order_no`, `user_id`, `user_name`, `order_status`, `pay_status`, `delivery_status`,
    `delivery_type`, `supplier_id`, `supplier_name`, `total_amount`, `pay_amount`, `delete_flag`,
    `create_time`, `create_user`, `update_time`, `update_user`
)
SELECT
    '2067160100000000101', '-1', 'SUP20260702001', '1000000000000000001', '测试买家',
    '20', '20', '10', '10', @SUPPLIER_ID, 'F9默认供应商', 99.00, 99.00, 'NOT_DELETE',
    NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `shop_order` WHERE `order_no` = 'SUP20260702001' AND `delete_flag` = 'NOT_DELETE');

-- 测试资金流水：收入
INSERT INTO `supplier_capital_log` (
    `id`, `tenant_id`, `supplier_id`, `flow_type`, `money`, `after_money`, `order_id`, `order_no`, `description`,
    `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`
)
SELECT
    '2067160100000000201', '-1', @SUPPLIER_ID, 'INCOME', 150.00, 150.00,
    '2067160100000000101', 'SUP20260702001', '测试结算收入', 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `supplier_capital_log` WHERE `id` = '2067160100000000201');

-- 测试结算快照
INSERT INTO `finance_order_settled` (
    `id`, `tenant_id`, `order_id`, `order_no`, `order_money`, `pay_money`, `express_money`,
    `sys_money`, `supplier_money`, `agent_money`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`
)
SELECT
    '2067160100000000301', '-1', '2067160100000000101', 'SUP20260702001',
    99.00, 99.00, 0.00, 10.00, 80.00, 9.00, 'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE NOT EXISTS (SELECT 1 FROM `finance_order_settled` WHERE `id` = '2067160100000000301');
