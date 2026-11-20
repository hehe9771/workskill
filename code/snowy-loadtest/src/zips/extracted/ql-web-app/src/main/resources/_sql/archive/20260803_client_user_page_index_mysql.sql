-- 会员列表分页：匹配租户、逻辑删除和稳定创建时间排序
SET @idx = (
    SELECT COUNT(*)
      FROM information_schema.STATISTICS
     WHERE TABLE_SCHEMA = DATABASE()
       AND TABLE_NAME = 'CLIENT_USER'
       AND INDEX_NAME = 'idx_client_user_tenant_del_ctime_id'
);
SET @sql = IF(
    @idx = 0,
    'ALTER TABLE `CLIENT_USER` ADD INDEX `idx_client_user_tenant_del_ctime_id` (`TENANT_ID`, `DELETE_FLAG`, `CREATE_TIME`, `ID`), ALGORITHM=INPLACE, LOCK=NONE',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
