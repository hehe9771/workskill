-- 服务商分析分页：绑定服务商 / 配送站负责人 / 推荐角色查找补索引
-- 根因：/operations/serviceProvider/page 按 bound_service_provider_id、logistics_station.user_id、
--       biz_role(referrer_role_id,type_id,level_id) 查询无索引，分页 N+1 后全表扫描慢。
-- mysql ... ql-cloud-ent < 20260813_ops_service_provider_page_idx_mysql.sql

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'member_user_ext'
      AND INDEX_NAME = 'idx_mue_bound_provider'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `member_user_ext` ADD INDEX `idx_mue_bound_provider` (`bound_service_provider_id`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'logistics_station'
      AND INDEX_NAME = 'idx_station_user'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `logistics_station` ADD INDEX `idx_station_user` (`user_id`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx = (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'biz_role'
      AND INDEX_NAME = 'idx_biz_role_referrer_type_level'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `biz_role` ADD INDEX `idx_biz_role_referrer_type_level` (`referrer_role_id`,`type_id`,`level_id`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
