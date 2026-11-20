-- 本地测试：补齐招商角色，供「选择推荐人」与 /biz/role/page 查询
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 盟主：t_alliance
INSERT INTO `biz_role` (`id`, `tenant_id`, `user_id`, `user_name`, `type_id`, `level_id`, `beneficiary_code`, `role_category`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '2088000300000000002', '-1', '2088000000000000002', '测试盟主',
       '2067200100000000007', '2067200200000000012', 'deliveryStation', 'provider',
       NULL, 0, 0, 'admin_add', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role` WHERE `id` = '2088000300000000002');

-- 上级服务商：t_sp_parent
INSERT INTO `biz_role` (`id`, `tenant_id`, `user_id`, `user_name`, `type_id`, `level_id`, `beneficiary_code`, `role_category`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '2088000300000000004', '-1', '2088000000000000004', '上级服务商',
       '2067200100000000006', '2067200200000000009', 'providerB', 'provider',
       NULL, 0, 0, 'admin_add', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role` WHERE `id` = '2088000300000000004');

-- 绑定服务商：t_sp_bound（推荐人=上级服务商）
INSERT INTO `biz_role` (`id`, `tenant_id`, `user_id`, `user_name`, `type_id`, `level_id`, `beneficiary_code`, `role_category`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '2088000300000000003', '-1', '2088000000000000003', '绑定服务商',
       '2067200100000000006', '2067200200000000009', 'providerB', 'provider',
       '2088000300000000004', 0, 0, 'admin_add', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role` WHERE `id` = '2088000300000000003');

-- 直推服务商：t_sp_direct
INSERT INTO `biz_role` (`id`, `tenant_id`, `user_id`, `user_name`, `type_id`, `level_id`, `beneficiary_code`, `role_category`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '2088000300000000006', '-1', '2088000000000000006', '直推服务商',
       '2067200100000000006', '2067200200000000009', 'providerB', 'provider',
       '2088000300000000004', 0, 0, 'admin_add', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role` WHERE `id` = '2088000300000000006');

-- 招商服务中心（可选推荐人过滤 investment）
INSERT INTO `biz_role` (`id`, `tenant_id`, `user_id`, `user_name`, `type_id`, `level_id`, `beneficiary_code`, `role_category`, `referrer_role_id`, `receivable_amount`, `received_amount`, `biz_nature`, `status`, `delete_flag`, `create_time`, `create_user`)
SELECT '2088000300000000010', '-1', '2088000000000000002', '测试盟主',
       '2067200100000000005', '2067200200000000008', 'investment', 'agent',
       NULL, 0, 0, 'admin_add', 'active', 'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `biz_role` WHERE `id` = '2088000300000000010');

-- 同步身份标签
UPDATE `member_user_ext` SET `identity_tag` = 'DELIVERY_STATION', `update_time` = NOW() WHERE `id` = '2088000000000000002';
UPDATE `member_user_ext` SET `identity_tag` = 'SERVICE_PROVIDER', `bound_service_provider_id` = '2088000000000000004', `update_time` = NOW() WHERE `id` IN ('2088000000000000003', '2088000000000000006');
UPDATE `member_user_ext` SET `identity_tag` = 'SERVICE_PROVIDER', `update_time` = NOW() WHERE `id` = '2088000000000000004';
