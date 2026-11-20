-- 共用基金池支出明细（股东/联创门户共用）
CREATE TABLE IF NOT EXISTS finance_dividend_fund_expense (
  id varchar(20) NOT NULL,
  tenant_id varchar(20) DEFAULT '-1',
  period_month varchar(7) DEFAULT NULL COMMENT 'YYYY-MM',
  amount decimal(12,2) NOT NULL DEFAULT 0.00,
  category varchar(64) DEFAULT NULL COMMENT '活动/会议等',
  title varchar(128) NOT NULL,
  remark varchar(512) DEFAULT NULL,
  operator_id varchar(20) DEFAULT NULL,
  operator_name varchar(64) DEFAULT NULL,
  status varchar(32) DEFAULT 'normal',
  delete_flag varchar(32) DEFAULT 'NOT_DELETE',
  create_time datetime DEFAULT NULL,
  create_user varchar(20) DEFAULT NULL,
  update_time datetime DEFAULT NULL,
  update_user varchar(20) DEFAULT NULL,
  PRIMARY KEY (id),
  KEY idx_fund_expense_month (period_month),
  KEY idx_fund_expense_create (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分红基金池支出';
