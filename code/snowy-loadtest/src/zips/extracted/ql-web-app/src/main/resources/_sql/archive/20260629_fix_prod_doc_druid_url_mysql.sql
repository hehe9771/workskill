-- 生产环境：系统工具菜单中接口文档/连接监控地址
-- 原地址 http://localhost:9003/* 在浏览器 iframe 中无法访问，需改为公网网关地址
USE ql-cloud-ent;
SET NAMES utf8mb4;

UPDATE `sys_resource`
SET `path` = 'https://qlapi.hnukai.cn/doc.html',
    `update_time` = NOW()
WHERE `id` = '1548901111999772926';

UPDATE `sys_resource`
SET `path` = 'https://qlapi.hnukai.cn/druid/index.html',
    `update_time` = NOW()
WHERE `id` = '1548901111999772826';

SELECT id, title, path FROM sys_resource
WHERE id IN ('1548901111999772926', '1548901111999772826');
