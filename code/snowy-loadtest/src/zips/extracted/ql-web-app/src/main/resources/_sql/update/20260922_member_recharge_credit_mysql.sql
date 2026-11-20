-- 会员充值金账户、订单抵扣、充值单资产类型、充值金流水
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `member_user_ext`
  ADD COLUMN `recharge_credit` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '充值金' AFTER `refund_credit`,
  ADD COLUMN `recharge_credit_frozen` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '充值金历史冻结' AFTER `recharge_credit`;

ALTER TABLE `shop_order`
  ADD COLUMN `recharge_credit_amount` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '充值金抵扣' AFTER `balance_deduct_amount`;

ALTER TABLE `finance_recharge_order`
  ADD COLUMN `asset_type` varchar(32) DEFAULT NULL COMMENT 'BALANCE/RECHARGE_CREDIT，空视为余额';

CREATE TABLE `member_recharge_fund_log` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL DEFAULT '-1' COMMENT '租户ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `cid` int NOT NULL DEFAULT 0 COMMENT '用户编号',
  `scene` varchar(32) NOT NULL COMMENT '场景',
  `amount` decimal(12,2) NOT NULL COMMENT '变动金额，入账正、支出负',
  `after_recharge_credit` decimal(12,2) DEFAULT NULL COMMENT '变动后充值金',
  `description` varchar(256) DEFAULT NULL COMMENT '描述',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `pay_method` varchar(32) DEFAULT NULL COMMENT 'PAY_METHOD',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `biz_id` varchar(64) DEFAULT NULL COMMENT '幂等业务ID',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_mrcfl_scene_biz` (`scene`,`biz_id`),
  KEY `idx_mrcfl_user_ctime` (`user_id`,`create_time`,`id`),
  KEY `idx_mrcfl_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='会员充值金流水';

UPDATE `shop_product`
SET `first_pay_methods` = CONCAT(`first_pay_methods`, ',RECHARGE_CREDIT')
WHERE `first_pay_methods` IS NOT NULL
  AND TRIM(`first_pay_methods`) <> ''
  AND FIND_IN_SET('RECHARGE_CREDIT', `first_pay_methods`) = 0;
