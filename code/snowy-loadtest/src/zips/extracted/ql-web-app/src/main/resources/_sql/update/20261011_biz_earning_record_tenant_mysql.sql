-- 招商分佣流水未写 tenant_id 时，C 端和财务按 tenant_id='-1' 过滤会查不到待入账记录。
UPDATE biz_earning_record
SET tenant_id = '-1'
WHERE tenant_id IS NULL OR tenant_id = '';
