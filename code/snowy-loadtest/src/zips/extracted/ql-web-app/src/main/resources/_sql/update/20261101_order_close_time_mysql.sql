-- 先执行本脚本，再发布包含 closeTime 字段的服务。可重复执行。
SET NAMES utf8mb4;
SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.columns
  WHERE table_schema = DATABASE() AND table_name = 'shop_order' AND column_name = 'close_time'),
  'SELECT 1', 'ALTER TABLE shop_order ADD COLUMN close_time datetime NULL COMMENT ''下单时固定的支付截止时间''');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 历史待付款单按当前交易配置固定截止时间；只补空值，重复执行不会延长支付期限。
UPDATE shop_order o
SET close_time = TIMESTAMPADD(MINUTE, COALESCE((
  SELECT CASE
    WHEN CAST(JSON_UNQUOTE(JSON_EXTRACT(s.set_value, '$.closeMinutes')) AS SIGNED) > 0
      THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(s.set_value, '$.closeMinutes')) AS SIGNED)
    WHEN CAST(JSON_UNQUOTE(JSON_EXTRACT(s.set_value, '$.closeDays')) AS SIGNED) > 0
      THEN CAST(JSON_UNQUOTE(JSON_EXTRACT(s.set_value, '$.closeDays')) AS SIGNED) * 1440
    ELSE 1440 END
  FROM shop_config_setting s
  WHERE s.set_key = 'TRADE' AND s.delete_flag = 'NOT_DELETE'
    AND s.tenant_id <=> o.tenant_id AND JSON_VALID(s.set_value)
  ORDER BY s.update_time DESC, s.id DESC LIMIT 1
), 1440), o.create_time)
WHERE o.order_status = '10' AND o.pay_status = '10'
  AND o.close_time IS NULL AND o.create_time IS NOT NULL
  AND o.delete_flag = 'NOT_DELETE';

SET @ddl = IF(EXISTS(SELECT 1 FROM information_schema.statistics
  WHERE table_schema = DATABASE() AND table_name = 'shop_order' AND index_name = 'idx_order_unpaid_close'),
  'SELECT 1', 'ALTER TABLE shop_order ADD INDEX idx_order_unpaid_close (order_status, pay_status, close_time)');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
