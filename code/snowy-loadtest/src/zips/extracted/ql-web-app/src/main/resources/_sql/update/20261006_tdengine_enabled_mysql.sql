-- 系统配置：涛思数据库开关。默认关闭，与当前 ql.tdengine.enabled=false 一致。
-- 已有则不覆盖，避免重复执行把人工打开的开关写回关闭。

SET NAMES utf8mb4;

INSERT INTO `dev_config` (`ID`, `TENANT_ID`, `CONFIG_KEY`, `CONFIG_VALUE`, `CATEGORY`, `REMARK`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `UPDATE_TIME`)
SELECT '2067100600000001301', '-1', 'QL_TDENGINE_ENABLED', 'false', 'SYS_BASE', '涛思数据库是否开启', 90, NULL, 'NOT_DELETE', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `dev_config`
    WHERE `CONFIG_KEY` = 'QL_TDENGINE_ENABLED' AND `DELETE_FLAG` = 'NOT_DELETE'
);
