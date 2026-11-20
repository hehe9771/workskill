-- 修复 ql-cloud-ent 中乱码/缺失的表与字段注释（utf8mb4）
-- 来源：20260711_dividend_weight_monthly_mysql.sql + 实体 Schema
SET NAMES utf8mb4;

ALTER TABLE `finance_dividend_distribution_batch` COMMENT = '分红发放批次';
ALTER TABLE `finance_dividend_perf_detail` COMMENT = '分红业绩明细';
ALTER TABLE `finance_dividend_perf_monthly` COMMENT = '分红月度业绩快照';
ALTER TABLE `finance_dividend_weight_config` COMMENT = '分红权重配置';
ALTER TABLE `finance_user_currency_account` COMMENT = '用户货币账户';
ALTER TABLE `member_balance_log` COMMENT = '会员余额流水';
ALTER TABLE `pay_client_method_switch` COMMENT = 'C端支付方式场景开关';
ALTER TABLE `delivery_label_setting` COMMENT = '快递面单设置';
ALTER TABLE `delivery_freight_rule` COMMENT = '运费规则';
ALTER TABLE `delivery_freight_template` COMMENT = '运费模板';

ALTER TABLE `finance_dividend_distribution_batch`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT '-1' COMMENT '租户ID',
  MODIFY COLUMN `batch_no` varchar(64) NOT NULL COMMENT '批次号',
  MODIFY COLUMN `period_month` varchar(7) NOT NULL COMMENT '业绩统计月',
  MODIFY COLUMN `pool_id` varchar(20) NOT NULL COMMENT '分红池ID',
  MODIFY COLUMN `pool_amount` decimal(18,2) NULL DEFAULT 0.00 COMMENT '本次分配池额',
  MODIFY COLUMN `total_weight_score` decimal(18,4) NULL DEFAULT 0.0000 COMMENT '全体加权分',
  MODIFY COLUMN `role_count` int NULL DEFAULT 0 COMMENT '参与角色数',
  MODIFY COLUMN `remark` varchar(512) NULL DEFAULT NULL COMMENT '备注',
  MODIFY COLUMN `run_time` datetime NULL DEFAULT NULL COMMENT '生成时间';

ALTER TABLE `finance_dividend_perf_detail`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT '-1' COMMENT '租户ID',
  MODIFY COLUMN `period_month` varchar(7) NOT NULL COMMENT '统计月 YYYY-MM',
  MODIFY COLUMN `role_id` varchar(20) NOT NULL COMMENT '股东/联创角色ID',
  MODIFY COLUMN `user_id` varchar(20) NULL DEFAULT NULL COMMENT '用户ID',
  MODIFY COLUMN `source_id` varchar(64) NOT NULL COMMENT '订单号/角色ID',
  MODIFY COLUMN `amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '业绩金额',
  MODIFY COLUMN `stat_time` datetime NULL DEFAULT NULL COMMENT '统计时间(确认收货/角色激活)';

ALTER TABLE `finance_dividend_perf_monthly`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT '-1' COMMENT '租户ID',
  MODIFY COLUMN `period_month` varchar(7) NOT NULL COMMENT '统计月',
  MODIFY COLUMN `role_id` varchar(20) NOT NULL COMMENT '角色ID',
  MODIFY COLUMN `user_id` varchar(20) NULL DEFAULT NULL COMMENT '用户ID',
  MODIFY COLUMN `user_name` varchar(128) NULL DEFAULT NULL COMMENT '用户姓名',
  MODIFY COLUMN `team_order_amt` decimal(18,2) NULL DEFAULT 0.00 COMMENT '团队订单业绩',
  MODIFY COLUMN `team_biz_amt` decimal(18,2) NULL DEFAULT 0.00 COMMENT '团队招商业绩',
  MODIFY COLUMN `direct_order_amt` decimal(18,2) NULL DEFAULT 0.00 COMMENT '直推订单业绩',
  MODIFY COLUMN `direct_biz_amt` decimal(18,2) NULL DEFAULT 0.00 COMMENT '直推招商业绩',
  MODIFY COLUMN `team_gross` decimal(18,2) NULL DEFAULT 0.00 COMMENT '团队业绩合计',
  MODIFY COLUMN `direct_gross` decimal(18,2) NULL DEFAULT 0.00 COMMENT '直推业绩合计',
  MODIFY COLUMN `team_weight_score` decimal(18,4) NULL DEFAULT 0.0000 COMMENT '团队加权分',
  MODIFY COLUMN `direct_weight_score` decimal(18,4) NULL DEFAULT 0.0000 COMMENT '直推加权分',
  MODIFY COLUMN `total_weight_score` decimal(18,4) NULL DEFAULT 0.0000 COMMENT '总加权分',
  MODIFY COLUMN `weight_ratio` decimal(18,8) NULL DEFAULT 0.00000000 COMMENT '占比',
  MODIFY COLUMN `dividend_amount` decimal(18,2) NULL DEFAULT 0.00 COMMENT '分红金额',
  MODIFY COLUMN `batch_id` varchar(20) NULL DEFAULT NULL COMMENT '发放批次ID';

ALTER TABLE `finance_dividend_weight_config`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT '-1' COMMENT '租户ID',
  MODIFY COLUMN `team_ratio` decimal(8,2) NOT NULL DEFAULT 60.00 COMMENT '团队业绩占比',
  MODIFY COLUMN `direct_ratio` decimal(8,2) NOT NULL DEFAULT 40.00 COMMENT '直推业绩占比',
  MODIFY COLUMN `remark` varchar(256) NULL DEFAULT NULL COMMENT '备注';

ALTER TABLE `finance_user_currency_account`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT NULL COMMENT '租户ID',
  MODIFY COLUMN `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  MODIFY COLUMN `currency_code` varchar(32) NOT NULL COMMENT '货币编码',
  MODIFY COLUMN `balance` decimal(12,2) NULL DEFAULT 0.00 COMMENT '可用余额',
  MODIFY COLUMN `frozen_balance` decimal(12,2) NULL DEFAULT 0.00 COMMENT '冻结余额',
  MODIFY COLUMN `last_trade_time` datetime NULL DEFAULT NULL COMMENT '最后交易时间';

ALTER TABLE `finance_dividend_distribution`
  MODIFY COLUMN `period_month` varchar(7) NULL DEFAULT NULL COMMENT '统计月',
  MODIFY COLUMN `batch_id` varchar(20) NULL DEFAULT NULL COMMENT '批次ID',
  MODIFY COLUMN `team_weight_score` decimal(18,4) NULL DEFAULT NULL COMMENT '团队加权分',
  MODIFY COLUMN `direct_weight_score` decimal(18,4) NULL DEFAULT NULL COMMENT '直推加权分',
  MODIFY COLUMN `weight_ratio` decimal(18,8) NULL DEFAULT NULL COMMENT '占比';

ALTER TABLE `member_balance_log`
  MODIFY COLUMN `id` varchar(20) NOT NULL COMMENT '主键',
  MODIFY COLUMN `tenant_id` varchar(20) NULL DEFAULT NULL COMMENT '租户ID',
  MODIFY COLUMN `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  MODIFY COLUMN `scene` varchar(32) NOT NULL COMMENT '场景',
  MODIFY COLUMN `amount` decimal(12,2) NOT NULL COMMENT '变动金额',
  MODIFY COLUMN `after_balance` decimal(12,2) NOT NULL COMMENT '变动后余额',
  MODIFY COLUMN `description` varchar(256) NULL DEFAULT NULL COMMENT '描述',
  MODIFY COLUMN `remark` varchar(512) NULL DEFAULT NULL COMMENT '备注',
  MODIFY COLUMN `order_id` varchar(20) NULL DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `order_no` varchar(64) NULL DEFAULT NULL COMMENT '订单号';
