-- 20260723_biz_role_branch_mysql.sql
-- 招商中心 → 分公司辖属（组织签约/辖属，非推荐树）
ALTER TABLE biz_role
  ADD COLUMN branch_role_id varchar(20) NULL COMMENT '所属分公司角色ID' AFTER investment_center_role_id;
