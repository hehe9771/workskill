-- 统一字符集排序规则到 utf8mb4_0900_ai_ci
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20260902_unify_collation_utf8mb4_0900_mysql.sql
--
-- 背景：_sql/update 里的建表语句多数写 `DEFAULT CHARSET=utf8mb4` 而不带 COLLATE。
-- MySQL 8.0 在"给了字符集、没给排序规则"时取该字符集的默认排序规则（utf8mb4_0900_ai_ci），
-- 而不是继承库默认（原为 utf8mb4_general_ci），于是库里分裂成两种排序规则。
-- 跨排序规则 JOIN 会直接报 ERROR 1267 Illegal mix of collations。
--
-- 处理范围：全部业务表与框架表，含 Snowy 自建的 act_ext_*（表单/印章/打印模板等，本就是 utf8mb4）。
-- 仅排除 Camunda 核心的 act_ge_ / act_hi_ / act_id_ / act_re_ / act_ru_ 共 49 张 ——
-- 它们是 utf8mb3_bin，转 utf8mb4 会让字节宽度翻倍冲击索引长度上限，且 Camunda 依赖 bin 的大小写敏感。
--
-- 注意：CONVERT TO CHARACTER SET 会重建表。请在数据清空后、导入前执行，避免大表长时间锁表。

USE `ql-cloud-ent`;

-- 库默认也一并改掉：改完之后，写不写 COLLATE 建出来的表都是 utf8mb4_0900_ai_ci，
-- 这个分叉问题从根上不可能再发生。
ALTER DATABASE `ql-cloud-ent` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

DROP PROCEDURE IF EXISTS ql_unify_collation;

DELIMITER $$
CREATE PROCEDURE ql_unify_collation()
BEGIN
    DECLARE v_done INT DEFAULT 0;
    DECLARE v_table VARCHAR(255);
    DECLARE cur CURSOR FOR
        SELECT TABLE_NAME
          FROM information_schema.TABLES
         WHERE TABLE_SCHEMA = DATABASE()
           AND TABLE_TYPE = 'BASE TABLE'
           AND TABLE_NAME NOT REGEXP '^act_(ge|hi|id|re|ru)_'
           AND TABLE_COLLATION <> 'utf8mb4_0900_ai_ci'
         ORDER BY TABLE_NAME;
    DECLARE CONTINUE HANDLER FOR NOT FOUND SET v_done = 1;

    OPEN cur;
    convert_loop: LOOP
        FETCH cur INTO v_table;
        IF v_done = 1 THEN
            LEAVE convert_loop;
        END IF;
        SET @sql = CONCAT('ALTER TABLE `', v_table,
                          '` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci');
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END LOOP;
    CLOSE cur;
END$$
DELIMITER ;

CALL ql_unify_collation();

DROP PROCEDURE IF EXISTS ql_unify_collation;

-- 校验：非 act_ 表应全部为 utf8mb4_0900_ai_ci，下面两个查询都应返回 0 行
SELECT TABLE_NAME, TABLE_COLLATION AS still_diverged
  FROM information_schema.TABLES
 WHERE TABLE_SCHEMA = DATABASE()
   AND TABLE_TYPE = 'BASE TABLE'
   AND TABLE_NAME NOT REGEXP '^act_(ge|hi|id|re|ru)_'
   AND TABLE_COLLATION <> 'utf8mb4_0900_ai_ci';

SELECT c.TABLE_NAME, c.COLUMN_NAME, c.COLLATION_NAME AS col_diverged
  FROM information_schema.COLUMNS c
 WHERE c.TABLE_SCHEMA = DATABASE()
   AND c.COLLATION_NAME IS NOT NULL
   AND c.TABLE_NAME NOT REGEXP '^act_(ge|hi|id|re|ru)_'
   AND c.COLLATION_NAME <> 'utf8mb4_0900_ai_ci';

