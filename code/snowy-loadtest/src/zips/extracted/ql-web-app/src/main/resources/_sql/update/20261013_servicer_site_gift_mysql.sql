-- 服务商身份开通赠送配送站、仓储中心。待开启，用户填资料后再启用。
-- 可重复执行。

INSERT INTO biz_benefit_item (id, tenant_id, name, benefit_type, params, enabled, remark, delete_flag, create_time, create_user, update_time, update_user)
SELECT '2067201300000000311', '-1', '赠送配送站', 'GIFT_IDENTITY',
       '{"beneficiaryCode":"deliveryStation","mode":"PENDING_OPEN"}',
       'YES', '服务商开通后待开启', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
WHERE NOT EXISTS (SELECT 1 FROM biz_benefit_item WHERE id = '2067201300000000311');

INSERT INTO biz_benefit_item (id, tenant_id, name, benefit_type, params, enabled, remark, delete_flag, create_time, create_user, update_time, update_user)
SELECT '2067201300000000312', '-1', '赠送仓储中心', 'GIFT_IDENTITY',
       '{"beneficiaryCode":"deliveryWarehouse","mode":"PENDING_OPEN"}',
       'YES', '服务商开通后待开启', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
WHERE NOT EXISTS (SELECT 1 FROM biz_benefit_item WHERE id = '2067201300000000312');

INSERT INTO biz_benefit_binding (id, tenant_id, subject_type, subject_id, target_type, target_id, trigger_event, sort_code, enabled, delete_flag, create_time, create_user, update_time, update_user)
SELECT '2067201300000000321', '-1', 'ROLE_OPEN', '2067200200000000009', 'ITEM', '2067201300000000311', 'ROLE_ACTIVATED', 20, 'YES', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
WHERE NOT EXISTS (SELECT 1 FROM biz_benefit_binding WHERE id = '2067201300000000321');

INSERT INTO biz_benefit_binding (id, tenant_id, subject_type, subject_id, target_type, target_id, trigger_event, sort_code, enabled, delete_flag, create_time, create_user, update_time, update_user)
SELECT '2067201300000000322', '-1', 'ROLE_OPEN', '2067200200000000009', 'ITEM', '2067201300000000312', 'ROLE_ACTIVATED', 21, 'YES', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
WHERE NOT EXISTS (SELECT 1 FROM biz_benefit_binding WHERE id = '2067201300000000322');
