-- 招商分配配置：补齐 tenant_id，避免多租户拦截查不到后撞主键导致 detail 500
-- 默认租户与 ql.config.ten.default-ten-id 一致：-1

UPDATE biz_biz_allocation_setting
SET tenant_id = '-1'
WHERE tenant_id IS NULL OR tenant_id = '';

UPDATE biz_biz_allocation_item
SET tenant_id = '-1'
WHERE tenant_id IS NULL OR tenant_id = '';
