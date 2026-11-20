-- 青蓝集团3.0系统开发
-- 2026-08-29 日终对账口径调整：系统余额改为今日平台收入，新增现金类收入列（银行对账基准）
-- 目标库：ql-cloud-ent
-- 说明：cash_income 为当日现金类收入合计（微信/支付宝/第三方/银行卡/现金），
--       差异 = cash_income - 银行当日入账；余额等非现金收款不参与银行对账。

ALTER TABLE finance_reconciliation_day
    ADD COLUMN cash_income DECIMAL(18, 2) NULL COMMENT '当日现金类收入合计（银行对账基准）' AFTER sys_balance;

-- 补充（2026-08-29）：待填记录语义对齐——定时任务生成 PENDING 记录时银行入账未录入，
-- account_balance/diff_amount 须允许 NULL（原 NOT NULL DEFAULT 0 会把“待填”误存为 0），
-- 同时注释同步新口径（系统余额→今日平台收入）。
ALTER TABLE finance_reconciliation_day
    MODIFY COLUMN sys_balance DECIMAL(16, 2) NOT NULL DEFAULT 0.00 COMMENT '今日平台收入合计',
    MODIFY COLUMN account_balance DECIMAL(16, 2) NULL DEFAULT NULL COMMENT '银行当日入账合计（人工录入）',
    MODIFY COLUMN diff_amount DECIMAL(16, 2) NULL DEFAULT NULL COMMENT '差异金额（现金类收入-银行入账）';

-- 补充（2026-08-29）：收款方式明细快照——生成/完成对账时固化当日收款方式汇总（JSON 数组），
-- 页面支付方式抽屉以快照为准，不再随实时查询漂移。
ALTER TABLE finance_reconciliation_day
    ADD COLUMN pay_method_detail TEXT NULL COMMENT '收款方式明细快照（JSON，生成/完成对账时固化）' AFTER cash_income;
