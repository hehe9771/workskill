-- 商品SKU 菜单改名为 最小SKU
-- 执行方式: 上传服务器后 bash scripts/remote-apply-sql-envprod.sh /tmp/ql-sql-update/rename-productsku-menu.sql
-- 或直接在菜单管理后台修改菜单标题

-- 先确认命中记录
SELECT id, pid, title, path FROM SYS_RESOURCE WHERE title = '商品SKU';

UPDATE SYS_RESOURCE SET title = '最小SKU' WHERE title = '商品SKU';
