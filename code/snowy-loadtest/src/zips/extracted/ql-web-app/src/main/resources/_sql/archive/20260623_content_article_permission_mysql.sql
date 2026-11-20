-- 补全内容模块超管 API 权限
DELETE FROM `SYS_RELATION` WHERE `ID` BETWEEN '2067060300000000101' AND '2067060300000000115';
INSERT INTO `SYS_RELATION` VALUES
('2067060300000000101', '-1', '1570687866138206208', '/content/articlecategory/treeList', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/treeList","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000102', '-1', '1570687866138206208', '/content/articlecategory/treeSelector', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/treeSelector","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000103', '-1', '1570687866138206208', '/content/articlecategory/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000104', '-1', '1570687866138206208', '/content/articlecategory/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000105', '-1', '1570687866138206208', '/content/articlecategory/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000106', '-1', '1570687866138206208', '/content/articlecategory/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000107', '-1', '1570687866138206208', '/content/articlecategory/changeStatus', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/articlecategory/changeStatus","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000108', '-1', '1570687866138206208', '/content/article/page', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/page","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000109', '-1', '1570687866138206208', '/content/article/add', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/add","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000110', '-1', '1570687866138206208', '/content/article/edit', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/edit","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000111', '-1', '1570687866138206208', '/content/article/delete', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/delete","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000112', '-1', '1570687866138206208', '/content/article/detail', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/detail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000113', '-1', '1570687866138206208', '/content/article/editMaterial', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/editMaterial","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'),
('2067060300000000114', '-1', '1570687866138206208', '/content/article/editRelated', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/content/article/editRelated","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}');
