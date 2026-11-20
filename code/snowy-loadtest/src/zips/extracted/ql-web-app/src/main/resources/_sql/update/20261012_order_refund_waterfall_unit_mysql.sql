-- 售后按支付组成依次退款（补贴券→复购券→余额→货币→充值金→通道），体验单按件退款。
DROP PROCEDURE IF EXISTS ql_add_column_if_absent;
DELIMITER $$
CREATE PROCEDURE ql_add_column_if_absent(IN p_table VARCHAR(64), IN p_column VARCHAR(64), IN p_ddl TEXT)
BEGIN
  IF (SELECT COUNT(*) FROM information_schema.columns
      WHERE table_schema = DATABASE() AND table_name = p_table AND column_name = p_column) = 0 THEN
    SET @ql_ddl = CONCAT('ALTER TABLE ', p_table, ' ADD COLUMN ', p_ddl);
    PREPARE ql_stmt FROM @ql_ddl;
    EXECUTE ql_stmt;
    DEALLOCATE PREPARE ql_stmt;
  END IF;
END$$
DELIMITER ;

CALL ql_add_column_if_absent('shop_order_refund', 'refund_value',
  'refund_value decimal(12,2) NULL COMMENT ''本次退款总价值（资金+券+货币）''');
CALL ql_add_column_if_absent('shop_order_refund', 'subsidy_refund_amount',
  'subsidy_refund_amount decimal(12,2) NULL COMMENT ''退回补贴券折合人民币''');
CALL ql_add_column_if_absent('shop_order_refund', 'subsidy_refund_qty',
  'subsidy_refund_qty decimal(24,8) NULL COMMENT ''退回补贴券数量''');
CALL ql_add_column_if_absent('shop_order_refund', 'voucher_refund_amount',
  'voucher_refund_amount decimal(12,2) NULL COMMENT ''退回复购券折合人民币''');
CALL ql_add_column_if_absent('shop_order_refund', 'voucher_refund_qty',
  'voucher_refund_qty decimal(24,8) NULL COMMENT ''退回复购券数量''');
CALL ql_add_column_if_absent('shop_order_refund', 'currency_refund_amount',
  'currency_refund_amount decimal(12,2) NULL COMMENT ''退回货币折合人民币''');
CALL ql_add_column_if_absent('shop_order_refund', 'currency_refund_qty',
  'currency_refund_qty decimal(24,8) NULL COMMENT ''退回货币数量''');
CALL ql_add_column_if_absent('shop_order_refund', 'recharge_refund_amount',
  'recharge_refund_amount decimal(12,2) NULL COMMENT ''退回充值金''');
CALL ql_add_column_if_absent('shop_order_refund', 'refund_quantity',
  'refund_quantity int NULL COMMENT ''体验单按件退款件数，空为整单或按金额''');
CALL ql_add_column_if_absent('shop_order_refund', 'reward_deduct_amount',
  'reward_deduct_amount decimal(12,2) NULL COMMENT ''已领签到奖励扣除''');
CALL ql_add_column_if_absent('shop_order_product', 'refunded_quantity',
  'refunded_quantity int NOT NULL DEFAULT 0 COMMENT ''已退款件数''');

DROP PROCEDURE IF EXISTS ql_add_column_if_absent;

CREATE TABLE IF NOT EXISTS shop_order_refund_unit (
  id bigint NOT NULL,
  tenant_id varchar(20) NULL,
  refund_id bigint NOT NULL COMMENT '售后单',
  order_id bigint NOT NULL,
  order_product_id bigint NOT NULL,
  product_id bigint NOT NULL,
  experience_seq int NOT NULL COMMENT '体验序号',
  unit_amount decimal(12,2) NOT NULL COMMENT '单件价值',
  reward_deduct decimal(12,2) NOT NULL DEFAULT 0 COMMENT '已领奖励扣除',
  sign_id bigint NULL COMMENT '对应签到包',
  status varchar(16) NOT NULL COMMENT 'PENDING/DONE/CANCELLED',
  active_key varchar(80) NULL COMMENT '进行中或已退时为 订单:商品:序号，驳回后置空',
  create_time datetime NULL,
  update_time datetime NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_refund_unit_active (active_key),
  KEY idx_refund_unit_refund (refund_id),
  KEY idx_refund_unit_order (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='售后按件明细';
