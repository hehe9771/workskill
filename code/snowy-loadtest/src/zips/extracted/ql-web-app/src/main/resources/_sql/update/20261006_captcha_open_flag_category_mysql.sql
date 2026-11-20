-- 前台验证码开关被记成业务自定义配置，系统配置页按 SYS_BASE 加载，开关读不到当前值。
USE `ql-cloud-ent`;
UPDATE `DEV_CONFIG`
SET `CATEGORY` = 'SYS_BASE',
    `REMARK` = 'C端全局验证码开关'
WHERE `CONFIG_KEY` = 'QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_C'
  AND `DELETE_FLAG` = 'NOT_DELETE'
  AND `CATEGORY` <> 'SYS_BASE';
