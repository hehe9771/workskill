-- 有角色的签到佣金仍留在可提现余额。上次划出的金额加回 balance，补贴金余额保持不变。
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @db = DATABASE();

SET @add_restored = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE `finance_role_account` ADD COLUMN `subsidy_balance_restored` char(1) NOT NULL DEFAULT ''N'' COMMENT ''签到佣金是否已加回可提现余额'' AFTER `subsidy_migrated`',
        'SELECT 1')
    FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'finance_role_account' AND COLUMN_NAME = 'subsidy_balance_restored'
);
PREPARE stmt FROM @add_restored; EXECUTE stmt; DEALLOCATE PREPARE stmt;

UPDATE `finance_role_account`
SET `balance` = IFNULL(`balance`, 0) + IFNULL(`subsidy_gold`, 0),
    `subsidy_balance_restored` = 'Y',
    `update_time` = NOW()
WHERE `delete_flag` = 'NOT_DELETE'
  AND IFNULL(`subsidy_migrated`, 'N') = 'Y'
  AND IFNULL(`subsidy_balance_restored`, 'N') <> 'Y';
