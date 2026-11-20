-- 物流配送：仓储中心库存菜单图标修复（warehouse-outlined 非 Ant Design 标准图标）
-- 日期：2026-07-01

USE `ql-cloud-ent`;
SET NAMES utf8mb4;

UPDATE `SYS_RESOURCE`
SET `ICON` = 'home-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067120200000000002' AND `PATH` = '/logistics/warehouseInventory';

UPDATE `SYS_RESOURCE`
SET `ICON` = 'car-outlined', `UPDATE_TIME` = NOW()
WHERE `ID` = '2067121500000000001' AND `ICON` = 'truck-outlined';
