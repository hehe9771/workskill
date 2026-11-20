-- 物流采购域：隐藏原型未保留的左侧菜单（阈值/车型/云仓转本地/采购申请/采购审核）
-- 2026-07-28

UPDATE `SYS_RESOURCE`
SET `VISIBLE` = 'NO',
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = '1543837863788879871'
WHERE `CATEGORY` = 'MENU'
  AND `DELETE_FLAG` = 'NOT_DELETE'
  AND `PATH` IN (
    '/logistics/thresholdConfig',
    '/logistics/truckModel',
    '/logistics/cloudTransfer',
    '/logistics/purchaseApply',
    '/logistics/purchaseApplyAudit'
  );
