-- 把 Camunda 核心表从 utf8mb3_bin 转到 utf8mb4_bin
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260903_unify_collation_camunda_utf8mb4_bin_mysql.sql
--
-- 背景：20260902_unify_collation_utf8mb4_0900_mysql.sql 把 284 张业务/框架表统一到了
-- utf8mb4_0900_ai_ci，但排除了 Camunda 核心的 act_ge_ / act_hi_ / act_id_ / act_re_ / act_ru_
-- 共 49 张（utf8mb3_bin），全库因此仍有两种字符集。本脚本消灭剩下的 utf8mb3。
--
-- 为什么是 utf8mb4_bin 而不是 utf8mb4_0900_ai_ci：
-- Camunda 官方 MySQL 建表脚本用 utf8_bin，引擎依赖二进制比较的大小写敏感语义，
-- 且明确不支持改成大小写不敏感的排序规则。act_ru_authorization 上
-- (USER_ID_, TYPE_, RESOURCE_TYPE_, RESOURCE_ID_) 是唯一键，换成 ai_ci 后仅大小写不同的
-- 两条授权会撞唯一键；流程变量名与业务键的查询语义也会从精确匹配变成忽略大小写。
-- 转成 utf8mb4_bin 既让字符集全库统一为 utf8mb4，又保住 bin 的比较语义。
--
-- 索引与行宽已实测，转换不会触发上限（2026-09-03 在生产结构镜像上核算）：
--   最大索引键 act_ru_variable.ACT_IDX_VARIABLE_TASK_NAME_TYPE = 2296 字节（上限 3072，ROW_FORMAT 全为 Dynamic）
--   act_ru_job.ACT_IDX_JOB_HANDLER 是前缀索引 (HANDLER_TYPE_(100), HANDLER_CFG_(155))，转换后 1020 字节
--   最大行宽 act_hi_op_log = 55074 字节（上限 65535）
--   最长单列 act_ext_agent.PROCESS varchar(5000) = 20000 字节
--
-- 注意：CONVERT TO CHARACTER SET 会重建表。请在数据清空后、导入前执行。

USE `ql-cloud-ent`;

-- Camunda 表之间有 42 个外键约束（如 act_ru_execution.PARENT_ID_ -> act_ru_execution.ID_）。
-- 逐表转换时父子表字符集会短暂不一致，MySQL 会报
-- ERROR 3780 Referencing column and referenced column are incompatible，
-- 因此转换期间必须关闭外键检查，转完再打开。约束本身不会丢。
SET @old_fk_checks = @@FOREIGN_KEY_CHECKS;
SET FOREIGN_KEY_CHECKS = 0;

DROP PROCEDURE IF EXISTS ql_unify_camunda_collation;

DELIMITER $$
CREATE PROCEDURE ql_unify_camunda_collation()
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_table VARCHAR(255);
    DECLARE cur CURSOR FOR
        SELECT TABLE_NAME
          FROM information_schema.TABLES
         WHERE TABLE_SCHEMA = DATABASE()
           AND TABLE_TYPE = 'BASE TABLE'
           AND TABLE_NAME REGEXP '^act_(ge|hi|id|re|ru)_'
           AND TABLE_COLLATION <> 'utf8mb4_bin'
         ORDER BY TABLE_NAME;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    OPEN cur;
    convert_loop: LOOP
        FETCH cur INTO v_table;
        IF v_done = 1 THEN
            LEAVE convert_loop;
        END IF;
        SET @sql = CONCAT('ALTER TABLE `', v_table,
                          '` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_bin');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END LOOP;
    CLOSE cur;
END$$
DELIMITER ;

CALL ql_unify_camunda_collation();

DROP PROCEDURE IF EXISTS ql_unify_camunda_collation;

SET FOREIGN_KEY_CHECKS = @old_fk_checks;

-- 校验零：外键应仍为 42 个
SELECT COUNT(*) AS fk_columns
  FROM information_schema.KEY_COLUMN_USAGE
 WHERE TABLE_SCHEMA = DATABASE() AND REFERENCED_TABLE_NAME IS NOT NULL;

-- 校验一：Camunda 核心表应全部为 utf8mb4_bin，返回 0 行
SELECT TABLE_NAME, TABLE_COLLATION AS still_diverged
  FROM information_schema.TABLES
 WHERE TABLE_SCHEMA = DATABASE()
   AND TABLE_TYPE = 'BASE TABLE'
   AND TABLE_NAME REGEXP '^act_(ge|hi|id|re|ru)_'
   AND TABLE_COLLATION <> 'utf8mb4_bin';

-- 校验二：全库不应再有任何 utf8mb3/utf8 字符集的列，返回 0 行
SELECT TABLE_NAME, COLUMN_NAME, CHARACTER_SET_NAME
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE()
   AND CHARACTER_SET_NAME IN ('utf8', 'utf8mb3');

-- 校验三：全库排序规则应只剩 utf8mb4_0900_ai_ci 与 utf8mb4_bin 两种
SELECT COLLATION_NAME, COUNT(*) AS cols
  FROM information_schema.COLUMNS
 WHERE TABLE_SCHEMA = DATABASE() AND COLLATION_NAME IS NOT NULL
 GROUP BY COLLATION_NAME ORDER BY cols DESC;
