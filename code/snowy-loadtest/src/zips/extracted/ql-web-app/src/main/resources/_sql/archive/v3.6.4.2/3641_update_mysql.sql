-- ============================================================
-- 权限调整功能：
-- 1) 在 bizUser 菜单下新增"权限调整"按钮 (bizUserTransfer)
-- 2) 该按钮授权给超管角色
-- 3) BizTransferController 下 5 个接口授权给超管与业管
-- ============================================================

-- 一、清理可能存在的旧数据，保证幂等
DELETE FROM `SYS_RESOURCE` WHERE `ID` = '2003522569956777986';
DELETE FROM `SYS_RELATION`
WHERE `CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND `OBJECT_ID` IN ('1570687866138206208', '1570687866138206209')
  AND `TARGET_ID` IN (
    '/biz/user/transfer/resourceList',
    '/biz/user/transfer/resourceDetail',
    '/biz/user/transfer/execute',
    '/biz/user/transfer/orgTreeSelector',
    '/biz/user/transfer/userSelector'
  );

-- 二、新增按钮资源：bizUserTransfer
INSERT INTO `SYS_RESOURCE` VALUES ('2003522569956777986', '-1', '1548901111999773979', '权限调整', NULL, 'bizUserTransfer', 'BUTTON', NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, NULL, 10, NULL, 'NOT_DELETE', NOW(), '1', NOW(), '1');

-- 三、把新按钮ID追加到超管已有的 bizUser 菜单授权 EXT_JSON 中（避免重复追加）
UPDATE `SYS_RELATION`
SET `EXT_JSON` = JSON_ARRAY_APPEND(`EXT_JSON`, '$.buttonInfo', '2003522569956777986')
WHERE `OBJECT_ID` = '1570687866138206208'
  AND `TARGET_ID` = '1548901111999773979'
  AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  AND JSON_SEARCH(`EXT_JSON`, 'one', '2003522569956777986', NULL, '$.buttonInfo') IS NULL;

-- 四、超管接口授权（BizTransferController 下的 5 个接口）
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778001', '-1', '1570687866138206208', '/biz/user/transfer/resourceList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/resourceList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778002', '-1', '1570687866138206208', '/biz/user/transfer/resourceDetail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/resourceDetail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778003', '-1', '1570687866138206208', '/biz/user/transfer/execute', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/execute","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778004', '-1', '1570687866138206208', '/biz/user/transfer/orgTreeSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/orgTreeSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778005', '-1', '1570687866138206208', '/biz/user/transfer/userSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/userSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- 五、业管接口授权（BizTransferController 下的 5 个接口）
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778006', '-1', '1570687866138206209', '/biz/user/transfer/resourceList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/resourceList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778007', '-1', '1570687866138206209', '/biz/user/transfer/resourceDetail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/resourceDetail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778008', '-1', '1570687866138206209', '/biz/user/transfer/execute', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/execute","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778009', '-1', '1570687866138206209', '/biz/user/transfer/orgTreeSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/orgTreeSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
INSERT INTO `SYS_RELATION` VALUES ('2003522569956778010', '-1', '1570687866138206209', '/biz/user/transfer/userSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/biz/user/transfer/userSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');

-- ============================================================
-- 表单数据写入表字段类型调整：tinyint(0/1) -> varchar(5)('YES'/'NO')
-- 与 FlwModelWriteDataTableEnum 对齐，多数据库保持一致
-- ============================================================

-- 一、列类型由 tinyint 改为 varchar(5)，原 1/0 自动转为 '1'/'0'
ALTER TABLE `ACT_EXT_FORM` MODIFY COLUMN `DATA_WRITE_TABLE` varchar(5) DEFAULT NULL COMMENT '数据写入表';

-- 二、把历史 '1'/'0' 数据迁移为 'YES'/'NO'
UPDATE `ACT_EXT_FORM` SET `DATA_WRITE_TABLE` = 'YES' WHERE `DATA_WRITE_TABLE` = '1';
UPDATE `ACT_EXT_FORM` SET `DATA_WRITE_TABLE` = 'NO'  WHERE `DATA_WRITE_TABLE` = '0';
