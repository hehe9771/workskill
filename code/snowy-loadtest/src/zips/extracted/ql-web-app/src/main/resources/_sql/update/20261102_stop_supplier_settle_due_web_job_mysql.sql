-- 供应商账期到期结算已由每分钟的交易定时调用 settleDue。
-- 本任务类在 finance-func，ql-web-app 加载不到，每 10 分钟报找不到类。停掉后需重启 ql-web-app，内存里的 Hutool 调度才会卸掉。
SET NAMES utf8mb4;

UPDATE dev_job
SET JOB_STATUS = 'STOPPED', UPDATE_TIME = NOW()
WHERE ACTION_CLASS = 'vip.ql.finance.modular.settled.task.SupplierSettleDueTimerTaskRunner'
  AND DELETE_FLAG = 'NOT_DELETE';
