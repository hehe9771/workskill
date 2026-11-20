-- 支付回调审计表（对齐线上 PaymentCallbackRecords）
CREATE TABLE IF NOT EXISTS `PAY_NOTIFY_RECORD` (
  `ID` varchar(64) NOT NULL COMMENT '主键',
  `PLATFORM` varchar(32) DEFAULT NULL COMMENT '通道平台',
  `NOTIFY_TYPE` varchar(16) DEFAULT NULL COMMENT 'PAY/REFUND',
  `OUT_TRADE_NO` varchar(64) DEFAULT NULL COMMENT '商户订单号',
  `TRADE_NO` varchar(64) DEFAULT NULL COMMENT '通道交易号',
  `NOTIFY_EVENT_ID` varchar(128) DEFAULT NULL COMMENT '事件幂等键',
  `VERIFIED` varchar(8) DEFAULT NULL COMMENT '验签 Y/N',
  `HANDLE_STATUS` varchar(16) DEFAULT NULL COMMENT 'SUCCESS/FAIL/REJECT',
  `MESSAGE` varchar(512) DEFAULT NULL COMMENT '说明',
  `RAW_BODY` varchar(4000) DEFAULT NULL COMMENT '原始报文截断',
  `DELETE_FLAG` varchar(16) DEFAULT NULL,
  `CREATE_TIME` datetime DEFAULT NULL,
  `CREATE_USER` varchar(64) DEFAULT NULL,
  `UPDATE_TIME` datetime DEFAULT NULL,
  `UPDATE_USER` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`ID`),
  KEY `idx_pay_notify_out_trade_no` (`OUT_TRADE_NO`),
  KEY `idx_pay_notify_event` (`NOTIFY_EVENT_ID`),
  KEY `idx_pay_notify_create_time` (`CREATE_TIME`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付回调审计';
