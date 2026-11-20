-- ============================================================
-- 角色流水业务键唯一：冲正 ORDER_ALLOC 重复入账后加 uk_finance_role_flow_biz
-- 日期：2026-08-28
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260828_finance_role_flow_biz_uk_mysql.sql
--
-- 可重复执行。同秒同键的后写入账视为重复：改写其 biz_id 以免挡唯一索引，
-- 并从角色账户扣回对应金额，另记 ORDER_ALLOC_DEDUP 冲正流水。
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_0900_ai_ci;
SET collation_connection = utf8mb4_0900_ai_ci;

DROP PROCEDURE IF EXISTS `ql_finance_role_flow_biz_uk_20260828`;
DELIMITER $$
CREATE PROCEDURE `ql_finance_role_flow_biz_uk_20260828`()
BEGIN
    DECLARE v_id VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_role_id VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_account_id VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_user_id VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_tenant_id VARCHAR(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_amount DECIMAL(12, 2);
    DECLARE v_biz_id VARCHAR(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
    DECLARE v_before DECIMAL(12, 2);
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_updated INT DEFAULT 0;

    DECLARE extra_cur CURSOR FOR
        SELECT f.id, f.role_id, f.account_id, f.user_id, IFNULL(f.tenant_id, '-1'), f.amount, f.biz_id
        FROM finance_role_flow f
        JOIN (
            SELECT biz_type, biz_id, MIN(id) AS keep_id
            FROM finance_role_flow
            WHERE delete_flag = 'NOT_DELETE'
              AND biz_type IS NOT NULL AND LENGTH(TRIM(biz_type)) > 0
              AND biz_id IS NOT NULL AND LENGTH(TRIM(biz_id)) > 0
            GROUP BY biz_type, biz_id
            HAVING COUNT(*) > 1
        ) g ON g.biz_type = f.biz_type AND g.biz_id = f.biz_id AND f.id <> g.keep_id
        WHERE f.delete_flag = 'NOT_DELETE'
        ORDER BY f.create_time, f.id;

    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    IF DATABASE() IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'No database selected; select ql-cloud-ent before running this migration';
    END IF;

    START TRANSACTION;
    OPEN extra_cur;
    extra_loop: LOOP
        FETCH extra_cur INTO v_id, v_role_id, v_account_id, v_user_id, v_tenant_id, v_amount, v_biz_id;
        IF v_done = 1 THEN
            LEAVE extra_loop;
        END IF;
        IF v_amount IS NULL OR v_amount <= 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'duplicate ORDER_ALLOC extra row has non-positive amount; abort';
        END IF;
        IF EXISTS (
            SELECT 1 FROM finance_role_flow
            WHERE biz_type COLLATE utf8mb4_0900_ai_ci = 'ORDER_ALLOC_DEDUP'
              AND biz_id COLLATE utf8mb4_0900_ai_ci = v_id
              AND delete_flag = 'NOT_DELETE'
        ) THEN
            ITERATE extra_loop;
        END IF;

        SELECT COUNT(*) INTO v_updated
        FROM finance_role_account
        WHERE role_id = v_role_id AND delete_flag = 'NOT_DELETE';
        IF v_updated <> 1 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'role account missing while reversing duplicate ORDER_ALLOC';
        END IF;

        SELECT IFNULL(balance, 0) INTO v_before
        FROM finance_role_account
        WHERE role_id = v_role_id AND delete_flag = 'NOT_DELETE'
        LIMIT 1
        FOR UPDATE;

        UPDATE finance_role_account
        SET balance = IFNULL(balance, 0) - v_amount,
            total_earned = GREATEST(0, IFNULL(total_earned, 0) - v_amount),
            last_trade_time = NOW(),
            update_time = NOW()
        WHERE role_id = v_role_id
          AND delete_flag = 'NOT_DELETE'
          AND IFNULL(balance, 0) >= v_amount;
        SET v_updated = ROW_COUNT();
        IF v_updated <> 1 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'role account debit failed while reversing duplicate ORDER_ALLOC';
        END IF;

        INSERT INTO finance_role_flow (
            id, tenant_id, user_id, role_id, account_id, scene, amount,
            before_balance, after_balance, biz_type, biz_id, remark,
            delete_flag, create_time, update_time
        ) VALUES (
            LEFT(REPLACE(UUID(), '-', ''), 20),
            v_tenant_id, v_user_id, v_role_id, v_account_id, 'ADJUST',
            -v_amount, v_before, v_before - v_amount,
            'ORDER_ALLOC_DEDUP', v_id,
            CONCAT('冲正重复结算 biz_id=', v_biz_id),
            'NOT_DELETE', NOW(), NOW()
        );

        UPDATE finance_role_flow
        SET biz_id = LEFT(CONCAT(biz_id, '#DUP#', id), 64),
            remark = LEFT(CONCAT(IFNULL(remark, ''), ' [重复入账已冲正]'), 500),
            update_time = NOW()
        WHERE id = v_id;
    END LOOP;
    CLOSE extra_cur;

    IF EXISTS (
        SELECT 1
        FROM finance_role_flow
        WHERE delete_flag = 'NOT_DELETE'
          AND biz_type IS NOT NULL AND LENGTH(TRIM(biz_type)) > 0
          AND biz_id IS NOT NULL AND LENGTH(TRIM(biz_id)) > 0
        GROUP BY biz_type, biz_id
        HAVING COUNT(*) > 1
    ) THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'finance_role_flow still has duplicate business keys after dedup';
    END IF;
    COMMIT;

    IF NOT EXISTS (
        SELECT 1 FROM information_schema.STATISTICS
        WHERE TABLE_SCHEMA = DATABASE()
          AND TABLE_NAME = 'finance_role_flow'
          AND INDEX_NAME = 'uk_finance_role_flow_biz'
    ) THEN
        ALTER TABLE `finance_role_flow`
            ADD UNIQUE KEY `uk_finance_role_flow_biz` (`biz_type`, `biz_id`);
    END IF;
END$$
DELIMITER ;

CALL `ql_finance_role_flow_biz_uk_20260828`();
DROP PROCEDURE IF EXISTS `ql_finance_role_flow_biz_uk_20260828`;
