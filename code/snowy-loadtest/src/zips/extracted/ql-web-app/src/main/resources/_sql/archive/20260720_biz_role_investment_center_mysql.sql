-- 20260720_biz_role_investment_center_mysql.sql
ALTER TABLE biz_role
  ADD COLUMN investment_center_role_id varchar(20) NULL COMMENT '所属招商服务中心角色ID' AFTER referrer_role_id;
