-- 登记未支付订单自动关单任务。
-- 调度由 ql-web-app 执行，关单通过 Feign 在 ql-order-app 执行。
SET NAMES utf8mb4;

-- 同一任务已存在时恢复为运行中，避免历史 STOPPED 记录导致超时单永远不处理。
UPDATE `dev_job`
SET `JOB_STATUS` = 'RUNNING',
    `CRON_EXPRESSION` = '0 */1 * * * ?',
    `UPDATE_TIME` = NOW()
WHERE `ACTION_CLASS` = 'vip.ql.web.task.ShopConfigTradeScheduledTimerTaskRunner'
  AND `DELETE_FLAG` = 'NOT_DELETE';

INSERT INTO `dev_job` (`ID`, `TENANT_ID`, `NAME`, `CODE`, `CATEGORY`, `ACTION_CLASS`, `CRON_EXPRESSION`, `JOB_STATUS`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2110000000000000001', '-1', '交易超时关单', 'ORDER_CLOSE1', 'BIZ',
       'vip.ql.web.task.ShopConfigTradeScheduledTimerTaskRunner',
       '0 */1 * * * ?', 'RUNNING', 90, NULL, 'NOT_DELETE', NOW(), NULL, NOW(), NULL
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `dev_job`
    WHERE `ACTION_CLASS` = 'vip.ql.web.task.ShopConfigTradeScheduledTimerTaskRunner'
      AND `DELETE_FLAG` = 'NOT_DELETE'
);
