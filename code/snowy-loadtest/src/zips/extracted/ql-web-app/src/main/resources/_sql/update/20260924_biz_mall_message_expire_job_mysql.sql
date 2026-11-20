-- 商城消息到期任务。调度进程是 ql-web-app，执行类必须在 web 上。
SET NAMES utf8mb4;

INSERT INTO `dev_job` (`ID`, `TENANT_ID`, `NAME`, `CODE`, `CATEGORY`, `ACTION_CLASS`, `CRON_EXPRESSION`, `JOB_STATUS`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2069242400000000201', '-1', '商城消息到期失效', 'MALLMSGEXP1', 'BIZ',
       'vip.ql.web.task.BizMallMessageExpireTimerTaskRunner',
       '0 */1 * * * ?', 'RUNNING', 110, NULL, 'NOT_DELETE', NOW(), NULL, NOW(), NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `dev_job`
    WHERE `ACTION_CLASS` = 'vip.ql.web.task.BizMallMessageExpireTimerTaskRunner'
      AND `DELETE_FLAG` = 'NOT_DELETE'
);
