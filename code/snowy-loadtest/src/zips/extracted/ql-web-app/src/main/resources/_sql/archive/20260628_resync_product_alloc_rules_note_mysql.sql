-- 商品保存后规则同步依赖 B 端 edit；本脚本列出需重新保存以刷新 shop_product_alloc_rule 的上架商品
USE ql-cloud-ent;
SET NAMES utf8mb4;

SELECT p.id, p.product_name, p.first_experience_enabled,
       ar1.rule_name AS first_rule, ar2.rule_name AS repurchase_rule, ar3.rule_name AS default_rule,
       (SELECT COUNT(*) FROM shop_product_alloc_rule r WHERE r.product_id=p.id AND r.delete_flag='NOT_DELETE') AS rule_cnt
FROM shop_product p
LEFT JOIN biz_allocation_rule ar1 ON ar1.id = p.first_alloc_rule_id
LEFT JOIN biz_allocation_rule ar2 ON ar2.id = p.repurchase_alloc_rule_id
LEFT JOIN biz_allocation_rule ar3 ON ar3.id = p.default_alloc_rule_id
WHERE p.delete_flag='NOT_DELETE' AND p.status='ON'
ORDER BY p.id;

-- 可选：清理历史上 providerA 错误映射产生的纯 ALLIANCE 场景直推规则（部署新代码后由 B 端重新保存商品触发 sync）
-- DELETE FROM shop_product_alloc_rule
-- WHERE role_code='DIRECT_ALLIANCE' AND scene_type='ALLIANCE'
--   AND product_id IN (SELECT id FROM shop_product WHERE status='ON' AND delete_flag='NOT_DELETE');
