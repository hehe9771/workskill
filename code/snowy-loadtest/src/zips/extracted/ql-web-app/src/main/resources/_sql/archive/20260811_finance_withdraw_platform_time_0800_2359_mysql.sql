-- 平台提现时段调整为 08:00-23:59
SET NAMES utf8mb4;

UPDATE shop_config_setting
SET set_value = JSON_SET(
        COALESCE(set_value, '{}'),
        '$.timeWindows',
        CAST('[{"start":"08:00","end":"23:59"}]' AS JSON),
        '$.timezone',
        COALESCE(JSON_UNQUOTE(JSON_EXTRACT(set_value, '$.timezone')), 'Asia/Shanghai')
    )
WHERE set_key = 'FINANCE_WITHDRAW_PLATFORM'
  AND (delete_flag = 'NOT_DELETE' OR delete_flag IS NULL);
