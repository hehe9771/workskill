-- Phase3: 秒杀下单 / 礼品卡订单集成 API 权限
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`) VALUES
('2067070700000000314', '-1', '1570687866138206208', '/marketing/seckill/client/previewOrder', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/client/previewOrder","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067070700000000315', '-1', '1570687866138206208', '/marketing/seckill/client/createOrder', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/marketing/seckill/client/createOrder","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
