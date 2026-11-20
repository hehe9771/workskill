-- 余额流水幂等键改为 (user_id, scene, biz_id)。
-- 覆盖主表和已有月表。新月表用 CREATE TABLE LIKE，会带上主表的新索引。
-- 同一用户、场景、业务号有重复时，加索引会失败并停在那张表。

DROP PROCEDURE IF EXISTS ql_balance_log_rekey;
DELIMITER $$
CREATE PROCEDURE ql_balance_log_rekey()
BEGIN
    DECLARE done INT DEFAULT 0;
    DECLARE tbl VARCHAR(64);
    DECLARE cur CURSOR FOR
        SELECT TABLE_NAME
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE()
          AND (TABLE_NAME = 'member_balance_log' OR TABLE_NAME REGEXP '^member_balance_log_[0-9]{6}$');

    OPEN cur;
    read_loop: LOOP
        BEGIN
            DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
            FETCH cur INTO tbl;
        END;
        IF done = 1 THEN
            LEAVE read_loop;
        END IF;

        IF EXISTS (
            SELECT 1 FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl
              AND INDEX_NAME = 'uk_member_balance_log_scene_biz'
        ) THEN
            SET @drop_sql = CONCAT('ALTER TABLE `', tbl, '` DROP INDEX `uk_member_balance_log_scene_biz`');
            PREPARE drop_stmt FROM @drop_sql;
            EXECUTE drop_stmt;
            DEALLOCATE PREPARE drop_stmt;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl
              AND INDEX_NAME = 'uk_member_balance_log_user_scene_biz'
        ) THEN
            SET @add_sql = CONCAT(
                'ALTER TABLE `', tbl,
                '` ADD UNIQUE INDEX `uk_member_balance_log_user_scene_biz` (`user_id`, `scene`, `biz_id`)');
            PREPARE add_stmt FROM @add_sql;
            EXECUTE add_stmt;
            DEALLOCATE PREPARE add_stmt;
        END IF;
    END LOOP;
    CLOSE cur;
END$$
DELIMITER ;

CALL ql_balance_log_rekey();
DROP PROCEDURE IF EXISTS ql_balance_log_rekey;
