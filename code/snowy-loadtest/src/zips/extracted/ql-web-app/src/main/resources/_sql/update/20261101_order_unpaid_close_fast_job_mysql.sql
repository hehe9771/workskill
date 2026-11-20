-- 发布新 runner 后执行，再重启 ql-web-app 以加载调度。
SET NAMES utf8mb4;
UPDATE dev_job SET JOB_STATUS = 'RUNNING', CRON_EXPRESSION = '*/5 * * * * ?', UPDATE_TIME = NOW()
WHERE ACTION_CLASS = 'vip.ql.web.task.ShopOrderUnpaidCloseTimerTaskRunner' AND DELETE_FLAG = 'NOT_DELETE';

INSERT INTO dev_job (ID, TENANT_ID, NAME, CODE, CATEGORY, ACTION_CLASS, CRON_EXPRESSION,
  JOB_STATUS, SORT_CODE, EXT_JSON, DELETE_FLAG, CREATE_TIME, CREATE_USER, UPDATE_TIME, UPDATE_USER)
SELECT '2110000000000000002', '-1', '未支付订单五秒关单', 'ORDER_CLOSE5', 'BIZ',
  'vip.ql.web.task.ShopOrderUnpaidCloseTimerTaskRunner', '*/5 * * * * ?',
  'RUNNING', 89, NULL, 'NOT_DELETE', NOW(), NULL, NOW(), NULL
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM dev_job
  WHERE ACTION_CLASS = 'vip.ql.web.task.ShopOrderUnpaidCloseTimerTaskRunner' AND DELETE_FLAG = 'NOT_DELETE');

-- 交易综合任务保持每分钟执行，提供关单补漏及原有收货、结算处理。
UPDATE dev_job SET CRON_EXPRESSION = '0 */1 * * * ?', JOB_STATUS = 'RUNNING', UPDATE_TIME = NOW()
WHERE ACTION_CLASS = 'vip.ql.web.task.ShopConfigTradeScheduledTimerTaskRunner' AND DELETE_FLAG = 'NOT_DELETE';
