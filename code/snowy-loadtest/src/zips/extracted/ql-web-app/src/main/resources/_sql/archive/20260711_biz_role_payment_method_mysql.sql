-- 招商角色：支付方式字段
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CALL ql_add_column_if_missing('biz_role', 'payment_method', "varchar(32) DEFAULT NULL COMMENT '支付方式 wechat/alipay/cash/balance/bank' AFTER `received_amount`");
