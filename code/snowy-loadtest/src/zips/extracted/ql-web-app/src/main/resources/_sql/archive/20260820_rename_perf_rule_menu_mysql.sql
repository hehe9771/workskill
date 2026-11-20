-- 招商菜单「业绩规则设置」→「复购业绩规则」（幂等）
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE`
SET `TITLE` = '复购业绩规则', `UPDATE_TIME` = NOW()
WHERE `ID` = '2068151700000000001'
  AND `DELETE_FLAG` = 'NOT_DELETE';
