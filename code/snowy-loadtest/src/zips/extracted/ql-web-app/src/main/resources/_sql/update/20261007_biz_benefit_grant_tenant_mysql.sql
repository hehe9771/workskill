-- 权益发放漏写租户时，C 端按 tenant_id='-1' 查询会把这些行滤掉，购买者名额显示 0。
-- 幂等：只补空租户，不改已经有租户的行。新建行由代码写 '-1'。

SET NAMES utf8mb4;

UPDATE `biz_benefit_grant`
SET `tenant_id` = '-1'
WHERE `tenant_id` IS NULL OR `tenant_id` = '';

ALTER TABLE `biz_benefit_grant`
    MODIFY `tenant_id` varchar(20) DEFAULT '-1';
