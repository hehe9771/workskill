USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

SET @CU = '1543837863788879871' COLLATE utf8mb4_general_ci;
SET @MALL = '2063985852143710210' COLLATE utf8mb4_general_ci;
SET @SUPER = '1570687866138206208' COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RESOURCE` (
  `ID`,`TENANT_ID`,`PARENT_ID`,`TITLE`,`NAME`,`CODE`,`CATEGORY`,`MODULE`,`MENU_TYPE`,
  `PATH`,`COMPONENT`,`VISIBLE`,`SORT_CODE`,`DELETE_FLAG`,`CREATE_TIME`,`CREATE_USER`
)
SELECT v.id,'-1',v.parent_id,v.title,v.name,v.code,'BUTTON',@MALL,'BUTTON',
  v.path,NULL,'YES',v.sort_code,'NOT_DELETE',NOW(),@CU
FROM (
  SELECT '2068191900000000241' id,'2068191900000000105' parent_id,'上线' title,'csWorkbenchOnline' name,'CsWorkbenchOnline' code,'/shop/cs/workbench/online' path,1 sort_code
  UNION ALL SELECT '2068191900000000242','2068191900000000105','会话分页','csWorkbenchSessionPage','CsWorkbenchSessionPage','/shop/cs/workbench/session/page',2
  UNION ALL SELECT '2068191900000000243','2068191900000000105','消息分页','csWorkbenchMessagePage','CsWorkbenchMessagePage','/shop/cs/workbench/message/page',3
  UNION ALL SELECT '2068191900000000244','2068191900000000105','发送','csWorkbenchMessageSend','CsWorkbenchMessageSend','/shop/cs/workbench/message/send',4
  UNION ALL SELECT '2068191900000000245','2068191900000000105','已读','csWorkbenchSessionRead','CsWorkbenchSessionRead','/shop/cs/workbench/session/read',5
  UNION ALL SELECT '2068191900000000246','2068191900000000105','上传','csWorkbenchUpload','CsWorkbenchUpload','/shop/cs/workbench/upload',6
  UNION ALL SELECT '2068191900000000247','2068191900000000105','用户资料','csWorkbenchUserDetail','CsWorkbenchUserDetail','/shop/cs/workbench/user/detail',7
  UNION ALL SELECT '2068191900000000248','2068191900000000105','选品','csWorkbenchProductPage','CsWorkbenchProductPage','/shop/cs/workbench/product/page',8
  UNION ALL SELECT '2068191900000000249','2068191900000000105','选订单','csWorkbenchOrderPage','CsWorkbenchOrderPage','/shop/cs/workbench/order/page',9
  UNION ALL SELECT '2068191900000000250','2068191900000000105','结束会话','csWorkbenchSessionClose','CsWorkbenchSessionClose','/shop/cs/workbench/session/close',10
) v
WHERE NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = v.id COLLATE utf8mb4_general_ci);

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT CONCAT('20681919000000003', LPAD(6,2,'0')),'-1',@SUPER,'2068191900000000105','SYS_ROLE_HAS_RESOURCE',
  '{"menuId":"2068191900000000105","buttonInfo":[]}'
FROM DUAL
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
    AND `TARGET_ID` = '2068191900000000105' COLLATE utf8mb4_general_ci
    AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE' COLLATE utf8mb4_general_ci
);

UPDATE `SYS_RELATION`
SET `EXT_JSON` = '{"menuId":"2068191900000000105","buttonInfo":["2068191900000000241","2068191900000000242","2068191900000000243","2068191900000000244","2068191900000000245","2068191900000000246","2068191900000000247","2068191900000000248","2068191900000000249","2068191900000000250"]}'
WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
  AND `TARGET_ID` = '2068191900000000105' COLLATE utf8mb4_general_ci
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE' COLLATE utf8mb4_general_ci;

INSERT INTO `SYS_RELATION` (`ID`,`TENANT_ID`,`OBJECT_ID`,`TARGET_ID`,`CATEGORY`,`EXT_JSON`)
SELECT v.id,'-1',@SUPER,v.path,'SYS_ROLE_HAS_PERMISSION',
  CONCAT('{"apiUrl":"',v.path,'","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}')
FROM (
  SELECT '2068191900000000341' id,'/shop/cs/workbench/online' path
  UNION ALL SELECT '2068191900000000342','/shop/cs/workbench/session/page'
  UNION ALL SELECT '2068191900000000343','/shop/cs/workbench/message/page'
  UNION ALL SELECT '2068191900000000344','/shop/cs/workbench/message/send'
  UNION ALL SELECT '2068191900000000345','/shop/cs/workbench/session/read'
  UNION ALL SELECT '2068191900000000346','/shop/cs/workbench/upload'
  UNION ALL SELECT '2068191900000000347','/shop/cs/workbench/user/detail'
  UNION ALL SELECT '2068191900000000348','/shop/cs/workbench/product/page'
  UNION ALL SELECT '2068191900000000349','/shop/cs/workbench/order/page'
  UNION ALL SELECT '2068191900000000350','/shop/cs/workbench/session/close'
) v
WHERE NOT EXISTS (
  SELECT 1 FROM `SYS_RELATION`
  WHERE `OBJECT_ID` = @SUPER COLLATE utf8mb4_general_ci
    AND `TARGET_ID` = v.path COLLATE utf8mb4_general_ci
    AND `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION' COLLATE utf8mb4_general_ci
);
