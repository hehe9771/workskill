-- 系统配置：2.0 回切总闸。默认关闭。已有则不覆盖，避免重复执行把人工打开的开关写回关闭。
-- 系统配置保存只更新已有键，缺这一行时页面改了也不会落库。

SET NAMES utf8mb4;

INSERT INTO `dev_config` (`ID`, `TENANT_ID`, `CONFIG_KEY`, `CONFIG_VALUE`, `CATEGORY`, `REMARK`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `UPDATE_TIME`)
SELECT '2067102100000001401', '-1', 'QL_LEGACY_SYNC_ENABLED', 'false', 'SYS_BASE', '2.0回切同步是否开启', 91, NULL, 'NOT_DELETE', NOW(), NOW()
FROM DUAL
WHERE NOT EXISTS (
    SELECT 1 FROM `dev_config`
    WHERE `CONFIG_KEY` = 'QL_LEGACY_SYNC_ENABLED' AND `DELETE_FLAG` = 'NOT_DELETE'
);
