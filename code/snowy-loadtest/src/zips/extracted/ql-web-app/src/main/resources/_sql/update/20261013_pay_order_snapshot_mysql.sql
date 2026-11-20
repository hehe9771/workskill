-- 支付成功快照，以及支付单上的通道请求报文
SET @col_exists = (
    SELECT COUNT(*) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'pay_order' AND COLUMN_NAME = 'REQUEST_RAW'
);
SET @ddl = IF(@col_exists = 0,
    'ALTER TABLE `pay_order` ADD COLUMN `REQUEST_RAW` text NULL COMMENT ''发给通道的请求报文'' AFTER `THIRD_TRADE_NO`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `pay_order_snapshot` (
  `ID` bigint NOT NULL COMMENT '主键',
  `TENANT_ID` varchar(20) NULL COMMENT '租户id',
  `PAY_ORDER_ID` bigint NULL COMMENT '支付单ID',
  `OUT_TRADE_NO` varchar(255) NOT NULL COMMENT '商户订单号',
  `PAY_PLATFORM` varchar(64) NULL COMMENT '支付平台',
  `CHANNEL_CODE` varchar(64) NULL COMMENT '通道编码',
  `PAY_SOURCE` varchar(32) NULL COMMENT '支付来源',
  `MERCHANT_ID` varchar(64) NULL COMMENT '商户号',
  `PAY_MERCHANT_ID` bigint NULL COMMENT '支付商户ID',
  `FEE_RATE` decimal(10,4) NULL COMMENT '手续费率快照',
  `PAY_AMOUNT` varchar(64) NULL COMMENT '支付金额',
  `PAY_TIME` datetime NULL COMMENT '支付时间',
  `REQUEST_RAW` text NULL COMMENT '发给通道的请求报文',
  `RESPONSE_RAW` text NULL COMMENT '通道返回报文',
  `NOTIFY_RAW` text NULL COMMENT '支付成功回调报文',
  `DELETE_FLAG` varchar(255) NULL COMMENT '删除标志',
  `CREATE_TIME` datetime NULL COMMENT '创建时间',
  `CREATE_USER` varchar(20) NULL COMMENT '创建用户',
  `UPDATE_TIME` datetime NULL COMMENT '修改时间',
  `UPDATE_USER` varchar(20) NULL COMMENT '修改用户',
  PRIMARY KEY (`ID`),
  UNIQUE KEY `uk_pay_order_snapshot_out_trade_no` (`OUT_TRADE_NO`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付成功快照';
