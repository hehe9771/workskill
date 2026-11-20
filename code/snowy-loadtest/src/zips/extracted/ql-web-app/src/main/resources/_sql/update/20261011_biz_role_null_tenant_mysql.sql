-- 区域代理申请未写 tenant_id 时，C 端管理中心按 tenant_id='-1' 过滤会看不到已开通身份。
UPDATE biz_role
SET tenant_id = '-1'
WHERE tenant_id IS NULL OR tenant_id = '';
