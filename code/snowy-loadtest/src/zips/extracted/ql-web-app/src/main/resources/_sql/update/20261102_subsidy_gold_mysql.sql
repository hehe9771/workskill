-- 签到佣金单独记成补贴金。历史流水场景号是 6，打上 legacy_scene=6 后仍能和旧数据对上。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db = DATABASE();
SET @cu = 'system';

SET @add_gold = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_account` ADD COLUMN `subsidy_gold` decimal(12,2) NOT NULL DEFAULT ''0.00'' COMMENT ''补贴金可用，仅签到佣金'' AFTER `frozen_balance`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_account' AND COLUMN_NAME = 'subsidy_gold'
);
PREPARE stmt FROM @add_gold; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_gold_frozen = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_account` ADD COLUMN `subsidy_gold_frozen` decimal(12,2) NOT NULL DEFAULT ''0.00'' COMMENT ''补贴金冻结'' AFTER `subsidy_gold`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_account' AND COLUMN_NAME = 'subsidy_gold_frozen'
);
PREPARE stmt FROM @add_gold_frozen; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_gold_converted = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_account` ADD COLUMN `subsidy_gold_converted` decimal(12,2) NOT NULL DEFAULT ''0.00'' COMMENT ''补贴金已转出'' AFTER `subsidy_gold_frozen`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_account' AND COLUMN_NAME = 'subsidy_gold_converted'
);
PREPARE stmt FROM @add_gold_converted; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_migrated = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_account` ADD COLUMN `subsidy_migrated` char(1) NOT NULL DEFAULT ''N'' COMMENT ''历史场景6是否已划入补贴金'' AFTER `subsidy_gold_converted`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_account' AND COLUMN_NAME = 'subsidy_migrated'
);
PREPARE stmt FROM @add_migrated; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_legacy_scene = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_flow` ADD COLUMN `legacy_scene` int DEFAULT NULL COMMENT ''历史场景号，签到佣金为6'' AFTER `scene`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_flow' AND COLUMN_NAME = 'legacy_scene'
);
PREPARE stmt FROM @add_legacy_scene; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @add_legacy_idx = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_flow` ADD KEY `idx_frf_legacy_scene` (`legacy_scene`,`role_id`)',
        'SELECT 1')
    FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_flow' AND INDEX_NAME = 'idx_frf_legacy_scene'
);
PREPARE stmt FROM @add_legacy_idx; EXECUTE stmt; DEALLOCATE PREPARE stmt;

INSERT INTO `finance_currency_config` (
    `id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`,
    `doc_precision`, `allow_overdraft`, `category`, `is_cash`, `sort_code`, `status`, `delete_flag`,
    `create_time`, `create_user`, `update_time`, `update_user`
)
SELECT '2068110200000000006', '-1', 'SUBSIDY_GOLD', '补贴金', '¥', 1.0000,
       2, 'N', 'CASH', 'N', 121, 'ENABLE', 'NOT_DELETE', NOW(), @cu, NOW(), @cu
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `finance_currency_config`
    WHERE `currency_code` = 'SUBSIDY_GOLD' AND `delete_flag` = 'NOT_DELETE'
);

-- 历史场景 6，以及已经按首单抽奖入账的流水，都标成 6，方便和旧数据对上。
UPDATE `finance_role_flow` f
SET f.legacy_scene = 6
WHERE f.delete_flag = 'NOT_DELETE'
  AND f.legacy_scene IS NULL
  AND (
      f.scene = '6'
      OR EXISTS (
          SELECT 1 FROM `shop_order_alloc_detail` d
          WHERE d.delete_flag = 'NOT_DELETE'
            AND d.revenue_type = 'FIRST_ORDER_LOTTERY'
            AND f.biz_type IN ('ORDER_ALLOC', 'ORDER_ALLOC_REVERSAL')
            AND f.biz_id = CAST(d.id AS CHAR)
      )
  );

DROP TEMPORARY TABLE IF EXISTS `tmp_subsidy_gold_move`;
CREATE TEMPORARY TABLE `tmp_subsidy_gold_move` AS
SELECT a.role_id,
       LEAST(GREATEST(IFNULL(a.balance, 0), 0), GREATEST(IFNULL(s.net_amount, 0), 0)) AS moved
FROM `finance_role_account` a
JOIN (
    SELECT role_id, SUM(amount) AS net_amount
    FROM `finance_role_flow`
    WHERE delete_flag = 'NOT_DELETE' AND legacy_scene = 6
    GROUP BY role_id
) s ON s.role_id = a.role_id
WHERE a.delete_flag = 'NOT_DELETE'
  AND IFNULL(a.subsidy_migrated, 'N') <> 'Y';

UPDATE `finance_role_account` a
JOIN `tmp_subsidy_gold_move` m ON m.role_id = a.role_id
SET a.balance = IFNULL(a.balance, 0) - m.moved,
    a.subsidy_gold = IFNULL(a.subsidy_gold, 0) + m.moved,
    a.subsidy_migrated = 'Y',
    a.update_time = NOW()
WHERE m.moved > 0;

UPDATE `finance_role_account` a
JOIN `tmp_subsidy_gold_move` m ON m.role_id = a.role_id
SET a.subsidy_migrated = 'Y',
    a.update_time = NOW()
WHERE m.moved = 0
  AND IFNULL(a.subsidy_migrated, 'N') <> 'Y';

DROP TEMPORARY TABLE IF EXISTS `tmp_subsidy_gold_move`;
