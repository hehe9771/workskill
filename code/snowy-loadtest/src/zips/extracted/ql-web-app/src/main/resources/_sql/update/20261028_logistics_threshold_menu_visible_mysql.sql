-- 采购里的库存预警阈值配置曾被隐藏。重新显示，并改名为规则配置。

UPDATE `SYS_RESOURCE`
SET `VISIBLE` = 'YES',
    `TITLE` = '规则配置',
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = '1543837863788879871'
WHERE `CATEGORY` = 'MENU'
  AND `DELETE_FLAG` = 'NOT_DELETE'
  AND `PATH` = '/logistics/thresholdConfig';
