-- 抽奖补贴券、抽奖佣金按业务号幂等。biz_id 为空的旧数据可以有多行。
-- 新月表由 CREATE TABLE LIKE 带上主表索引。已有补贴券月表在这里补列和唯一索引。

DROP PROCEDURE IF EXISTS ql_add_lottery_reward_biz_id;
DELIMITER $$
CREATE PROCEDURE ql_add_lottery_reward_biz_id()
BEGIN
    DECLARE done INT DEFAULT 0;
    DECLARE tbl VARCHAR(64);
    DECLARE cur CURSOR FOR
        SELECT TABLE_NAME
        FROM information_schema.TABLES
        WHERE TABLE_SCHEMA = DATABASE()
          AND (TABLE_NAME = 'member_subsidy_log'
               OR TABLE_NAME REGEXP '^member_subsidy_log_[0-9]{6}$'
               OR TABLE_NAME = 'shop_order_alloc_detail');

    OPEN cur;
    read_loop: LOOP
        BEGIN
            DECLARE CONTINUE HANDLER FOR NOT FOUND SET done = 1;
            FETCH cur INTO tbl;
        END;
        IF done = 1 THEN
            LEAVE read_loop;
        END IF;

        IF NOT EXISTS (
            SELECT 1 FROM information_schema.COLUMNS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl AND COLUMN_NAME = 'biz_id'
        ) THEN
            SET @add_col = CONCAT('ALTER TABLE `', tbl,
                '` ADD COLUMN `biz_id` varchar(64) NULL COMMENT ''业务幂等键''');
            PREPARE add_col_stmt FROM @add_col;
            EXECUTE add_col_stmt;
            DEALLOCATE PREPARE add_col_stmt;
        END IF;

        IF tbl = 'shop_order_alloc_detail' THEN
            IF NOT EXISTS (
                SELECT 1 FROM information_schema.STATISTICS
                WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl
                  AND INDEX_NAME = 'uk_alloc_detail_biz_id'
            ) THEN
                SET @add_idx = CONCAT('ALTER TABLE `', tbl,
                    '` ADD UNIQUE INDEX `uk_alloc_detail_biz_id` (`biz_id`)');
                PREPARE add_idx_stmt FROM @add_idx;
                EXECUTE add_idx_stmt;
                DEALLOCATE PREPARE add_idx_stmt;
            END IF;
        ELSEIF NOT EXISTS (
            SELECT 1 FROM information_schema.STATISTICS
            WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = tbl
              AND INDEX_NAME = 'uk_msl_user_scene_biz'
        ) THEN
            SET @add_idx = CONCAT('ALTER TABLE `', tbl,
                '` ADD UNIQUE INDEX `uk_msl_user_scene_biz` (`user_id`, `scene`, `biz_id`)');
            PREPARE add_idx_stmt FROM @add_idx;
            EXECUTE add_idx_stmt;
            DEALLOCATE PREPARE add_idx_stmt;
        END IF;
    END LOOP;
    CLOSE cur;
END$$
DELIMITER ;

CALL ql_add_lottery_reward_biz_id();
DROP PROCEDURE IF EXISTS ql_add_lottery_reward_biz_id;
