-- ============================================================
-- 供应商账期到期结算定时任务登记（任务调度：运维 → 系统运维 → 任务调度）
-- 任务类：vip.ql.finance.modular.settled.task.SupplierSettleDueTimerTaskRunner
-- 说明：登记后状态为 STOPPED，与页面新增行为一致，需在任务调度页面点「运行」开始调度
-- cron：每 10 分钟扫描一次到期快照，如需调整频率请在页面编辑
-- ============================================================
SET NAMES utf8mb4;

INSERT INTO `dev_job` (`ID`, `TENANT_ID`, `NAME`, `CODE`, `CATEGORY`, `ACTION_CLASS`, `CRON_EXPRESSION`, `JOB_STATUS`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '1908600013000000001', '-1', '供应商账期到期结算', 'SUPSTLDUE1', 'BIZ',
       'vip.ql.finance.modular.settled.task.SupplierSettleDueTimerTaskRunner',
       '0 0/10 * * * ?', 'STOPPED', 100, NULL, 'NOT_DELETE', NOW(), NULL, NOW(), NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `dev_job`
    WHERE `ACTION_CLASS` = 'vip.ql.finance.modular.settled.task.SupplierSettleDueTimerTaskRunner'
      AND `DELETE_FLAG` = 'NOT_DELETE'
);
