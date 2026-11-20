-- ============================================================
-- Batch G Task G1-1: FINANCE_RED_PACKET 增加 dynamicRules
-- 连续未签加次数默认：MISS_CONSECUTIVE_DAYS / days=3 / extraSignTimes=1
-- ============================================================
SET NAMES utf8mb4;

-- 已有配置且尚未含 dynamicRules 时补入默认规则
UPDATE shop_config_setting
SET set_value = JSON_SET(
        set_value,
        '$.dynamicRules',
        CAST('[{"type":"MISS_CONSECUTIVE_DAYS","days":3,"extraSignTimes":1,"enabled":true}]' AS JSON)
    ),
    update_time = NOW()
WHERE set_key = 'FINANCE_RED_PACKET'
  AND (delete_flag = 'NOT_DELETE' OR delete_flag IS NULL)
  AND (JSON_EXTRACT(set_value, '$.dynamicRules') IS NULL
    OR JSON_LENGTH(JSON_EXTRACT(set_value, '$.dynamicRules')) = 0);

-- 不存在则插入完整默认
INSERT INTO shop_config_setting (id, tenant_id, set_key, set_value, delete_flag, create_time, create_user)
SELECT '2067110800000000501', '-1', 'FINANCE_RED_PACKET',
'{"dailySignLimit":1,"defaultBalanceRatio":93,"defaultVoucherRatio":7,"defaultSignTimes":24,"lastDayPayoutRemain":true,"lotteryTiers":[{"multiplier":0.3,"weight":10},{"multiplier":0.5,"weight":25},{"multiplier":1.0,"weight":40},{"multiplier":1.5,"weight":15},{"multiplier":2.0,"weight":8},{"multiplier":3.0,"weight":2}],"dynamicRules":[{"type":"MISS_CONSECUTIVE_DAYS","days":3,"extraSignTimes":1,"enabled":true}]}',
'NOT_DELETE', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM shop_config_setting WHERE set_key='FINANCE_RED_PACKET' AND (delete_flag='NOT_DELETE' OR delete_flag IS NULL));
