-- 订单分配规则漏写租户时，业务服务按 tenant_id='-1' 查询会把这些规则滤掉，商品下拉里看不到。
-- 幂等：只补空租户，不改已经有租户的行。

SET NAMES utf8mb4;

UPDATE `biz_allocation_rule`
SET `tenant_id` = '-1'
WHERE `tenant_id` IS NULL OR `tenant_id` = '';

UPDATE `biz_allocation_rule_item`
SET `tenant_id` = '-1'
WHERE `tenant_id` IS NULL OR `tenant_id` = '';
