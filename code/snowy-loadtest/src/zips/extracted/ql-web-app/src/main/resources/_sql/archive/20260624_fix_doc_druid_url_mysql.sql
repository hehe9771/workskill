-- 修复系统工具菜单中接口文档/连接监控地址（单体版 82 端口 -> 微服务网关 9003）
UPDATE `SYS_RESOURCE` SET `PATH` = 'http://localhost:9003/doc.html' WHERE `ID` = '1548901111999772926';
UPDATE `SYS_RESOURCE` SET `PATH` = 'http://localhost:9003/druid/index.html' WHERE `ID` = '1548901111999772826';
