-- ============================================================
-- 财务并发安全：角色/多货币流水业务键唯一约束 + 提现打款尝试序号
-- MySQL 8+；可重复执行。脚本不删除、不合并任何财务流水。
-- 若发现有效业务键重复会立即中止，必须先人工对账。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

DROP PROCEDURE IF EXISTS `ql_finance_concurrency_20260802`;
DELIMITER $$
CREATE PROCEDURE `ql_finance_concurrency_20260802`()
BEGIN
    DECLARE v_column_comment VARCHAR(1024) DEFAULT NULL;
    DECLARE v_generation_expression LONGTEXT DEFAULT NULL;
    DECLARE v_index_columns TEXT DEFAULT NULL;
    DECLARE v_index_non_unique INT DEFAULT NULL;
    DECLARE v_index_prefix_parts INT DEFAULT NULL;

    IF DATABASE() IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No database selected; select ql-cloud-ent before running this migration';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_user_cash'
          AND TABLE_TYPE = 'BASE TABLE'
    ) OR NOT EXISTS (
        SELECT 1
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND TABLE_TYPE = 'BASE TABLE'
    ) OR NOT EXISTS (
        SELECT 1
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND TABLE_TYPE = 'BASE TABLE'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Required finance tables are missing; apply earlier finance migrations first';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_user_cash'
          AND COLUMN_NAME = 'pay_status'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_user_cash.pay_status is missing; apply 20260728 finance migration first';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND COLUMN_NAME = 'biz_type'
    ) OR NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND COLUMN_NAME = 'biz_id'
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_role_flow business-key columns are missing; repair the base schema first';
    END IF;

    IF (
        SELECT COUNT(*)
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND COLUMN_NAME IN (
              'user_id', 'currency_code', 'biz_type', 'biz_id', 'delete_flag'
          )
    ) <> 5 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_currency_trade_flow business-key columns are missing; repair the base schema first';
    END IF;

    -- Blank-only role-flow values are treated as an absent idempotency key by the Java
    -- service. Ignore them in duplicate preflight; they are normalized to NULL below so
    -- the composite unique key retains MySQL's multiple-NULL semantics.
    IF EXISTS (
        SELECT 1
        FROM `finance_role_flow`
        WHERE `biz_type` IS NOT NULL
          AND TRIM(`biz_type`) <> ''
          AND `biz_id` IS NOT NULL
          AND TRIM(`biz_id`) <> ''
        GROUP BY `biz_type`, `biz_id`
        HAVING COUNT(*) > 1
        LIMIT 1
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_role_flow has duplicate business keys; reconcile them manually first';
    END IF;

    IF EXISTS (
        SELECT 1
        FROM `finance_currency_trade_flow`
        WHERE `delete_flag` = 'NOT_DELETE'
          AND `biz_type` IS NOT NULL
          AND TRIM(`biz_type`) <> ''
          AND `biz_id` IS NOT NULL
          AND TRIM(`biz_id`) <> ''
        GROUP BY `user_id`, `currency_code`, `biz_type`, `biz_id`
        HAVING COUNT(*) > 1
        LIMIT 1
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_currency_trade_flow has duplicate business keys; reconcile them manually first';
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_user_cash'
          AND COLUMN_NAME = 'pay_attempt'
    ) THEN
        ALTER TABLE `finance_user_cash`
            ADD COLUMN `pay_attempt` INT NOT NULL DEFAULT 1
                COMMENT '打款尝试序号，从1开始' AFTER `pay_status`;
    END IF;

    UPDATE `finance_user_cash`
    SET `pay_attempt` = 1
    WHERE `pay_attempt` IS NULL OR `pay_attempt` < 1;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_user_cash'
          AND COLUMN_NAME = 'pay_attempt'
          AND DATA_TYPE = 'int'
          AND IS_NULLABLE = 'NO'
          AND COLUMN_DEFAULT = '1'
    ) THEN
        ALTER TABLE `finance_user_cash`
            MODIFY COLUMN `pay_attempt` INT NOT NULL DEFAULT 1
                COMMENT '打款尝试序号，从1开始' AFTER `pay_status`;
    END IF;

    UPDATE `finance_role_flow`
    SET `biz_type` = NULL
    WHERE `biz_type` IS NOT NULL AND TRIM(`biz_type`) = '';

    UPDATE `finance_role_flow`
    SET `biz_id` = NULL
    WHERE `biz_id` IS NOT NULL AND TRIM(`biz_id`) = '';

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND INDEX_NAME = 'uk_finance_role_flow_biz'
    ) THEN
        ALTER TABLE `finance_role_flow`
            ADD UNIQUE KEY `uk_finance_role_flow_biz` (`biz_type`, `biz_id`);
    ELSE
        SELECT GROUP_CONCAT(LOWER(COLUMN_NAME) ORDER BY SEQ_IN_INDEX),
               MAX(NON_UNIQUE), SUM(SUB_PART IS NOT NULL)
        INTO v_index_columns, v_index_non_unique, v_index_prefix_parts
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND INDEX_NAME = 'uk_finance_role_flow_biz';

        IF v_index_columns <> 'biz_type,biz_id'
                OR v_index_non_unique <> 0 OR v_index_prefix_parts <> 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'uk_finance_role_flow_biz has an incompatible definition';
        END IF;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND COLUMN_NAME = 'active_currency_biz_key'
    ) THEN
        ALTER TABLE `finance_currency_trade_flow`
            ADD COLUMN `active_currency_biz_key` VARCHAR(160)
                GENERATED ALWAYS AS (
                    CASE WHEN `delete_flag` = 'NOT_DELETE'
                              AND `biz_type` IS NOT NULL
                              AND TRIM(`biz_type`) <> ''
                              AND `biz_id` IS NOT NULL
                              AND TRIM(`biz_id`) <> ''
                        THEN CONCAT(
                            IF(`user_id` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`user_id`), 3, '0'), `user_id`)),
                            IF(`currency_code` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`currency_code`), 3, '0'), `currency_code`)),
                            IF(`biz_type` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`biz_type`), 3, '0'), `biz_type`)),
                            IF(`biz_id` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`biz_id`), 3, '0'), `biz_id`))
                        )
                        ELSE NULL
                    END
                ) STORED COMMENT 'finance-concurrency-v3';
    ELSE
        SELECT COLUMN_COMMENT, GENERATION_EXPRESSION
        INTO v_column_comment, v_generation_expression
        FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND COLUMN_NAME = 'active_currency_biz_key';

        IF v_generation_expression IS NULL OR v_generation_expression = '' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'active_currency_biz_key exists but is not generated; repair it manually';
        END IF;

        IF COALESCE(v_column_comment, '') <> 'finance-concurrency-v3' THEN
            ALTER TABLE `finance_currency_trade_flow`
                MODIFY COLUMN `active_currency_biz_key` VARCHAR(160)
                    GENERATED ALWAYS AS (
                        CASE WHEN `delete_flag` = 'NOT_DELETE'
                                  AND `biz_type` IS NOT NULL
                                  AND TRIM(`biz_type`) <> ''
                                  AND `biz_id` IS NOT NULL
                                  AND TRIM(`biz_id`) <> ''
                            THEN CONCAT(
                                IF(`user_id` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`user_id`), 3, '0'), `user_id`)),
                                IF(`currency_code` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`currency_code`), 3, '0'), `currency_code`)),
                                IF(`biz_type` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`biz_type`), 3, '0'), `biz_type`)),
                                IF(`biz_id` IS NULL, '---', CONCAT(LPAD(CHAR_LENGTH(`biz_id`), 3, '0'), `biz_id`))
                            )
                            ELSE NULL
                        END
                    ) STORED COMMENT 'finance-concurrency-v3';
        END IF;
    END IF;

    IF NOT EXISTS (
        SELECT 1
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND INDEX_NAME = 'uk_finance_currency_flow_active_biz'
    ) THEN
        ALTER TABLE `finance_currency_trade_flow`
            ADD UNIQUE KEY `uk_finance_currency_flow_active_biz` (`active_currency_biz_key`);
    ELSE
        SELECT GROUP_CONCAT(LOWER(COLUMN_NAME) ORDER BY SEQ_IN_INDEX),
               MAX(NON_UNIQUE), SUM(SUB_PART IS NOT NULL)
        INTO v_index_columns, v_index_non_unique, v_index_prefix_parts
        FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_currency_trade_flow'
          AND INDEX_NAME = 'uk_finance_currency_flow_active_biz';

        IF v_index_columns <> 'active_currency_biz_key'
                OR v_index_non_unique <> 0 OR v_index_prefix_parts <> 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'uk_finance_currency_flow_active_biz has an incompatible definition';
        END IF;
    END IF;
END$$
DELIMITER ;

CALL `ql_finance_concurrency_20260802`();
DROP PROCEDURE IF EXISTS `ql_finance_concurrency_20260802`;
