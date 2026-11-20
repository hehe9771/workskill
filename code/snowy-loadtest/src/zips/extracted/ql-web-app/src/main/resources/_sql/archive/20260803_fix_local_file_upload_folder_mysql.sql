-- 修复生产环境本地上传目录：默认 /defaultUploadFolder 在 Linux 下 www 用户无权创建，导致 C 端/Feign 上传 500
-- 修改后需清理 Redis 缓存键：Cache:dev-config:{tenCode}:QL_FILE_LOCAL_FOLDER_FOR_UNIX
UPDATE `DEV_CONFIG`
SET `CONFIG_VALUE` = '/www/wwwroot/ql/upload'
WHERE `CONFIG_KEY` = 'QL_FILE_LOCAL_FOLDER_FOR_UNIX'
  AND (`CONFIG_VALUE` = '/defaultUploadFolder' OR `CONFIG_VALUE` IS NULL OR `CONFIG_VALUE` = '');
