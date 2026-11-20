-- 坐席工作时间。当前时刻落在时段内才算在线。已有坐席首次加列时继承全局客服设置。
SET @cs_agent_work_time_new = (
  SELECT COUNT(*) FROM information_schema.COLUMNS
  WHERE TABLE_SCHEMA = DATABASE()
    AND TABLE_NAME = 'cs_agent'
    AND COLUMN_NAME = 'work_start'
);

SET @ddl = IF(
 @cs_agent_work_time_new = 0,
 'ALTER TABLE cs_agent ADD COLUMN work_start varchar(8) NOT NULL DEFAULT ''08:00''',
 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @ddl = IF(
 (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE()
  AND TABLE_NAME = 'cs_agent' AND COLUMN_NAME = 'work_end') = 0,
 'ALTER TABLE cs_agent ADD COLUMN work_end varchar(8) NOT NULL DEFAULT ''21:00''',
 'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE cs_agent a
INNER JOIN cs_config c ON c.id = 2068191900000000001 AND c.delete_flag = 'NOT_DELETE'
SET a.work_start = IFNULL(NULLIF(c.work_start, ''), '08:00'),
    a.work_end = IFNULL(NULLIF(c.work_end, ''), '21:00')
WHERE @cs_agent_work_time_new = 0;
