-- ============================================================
-- 商城装修二期：固定页种子（member/category/product_detail）+ API 权限
-- 根因：type=3 固定页需默认 JSON 与 fixedDetail/fixedSave 权限
-- 日期：2026-07-29
-- 目标库：ql-cloud-ent（CLI 指定；生产同库名）
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260729_shop_diy_fixed_pages_mysql.sql
-- ============================================================
SET NAMES utf8mb4;

INSERT IGNORE INTO `shop_diy_page` (
  `id`, `tenant_id`, `type`, `template_code`, `name`, `title`, `version`,
  `value`, `status`, `is_diy`, `is_show`, `delete_flag`, `create_time`, `create_user`
) VALUES
('2067072900000000001', '-1', 3, 'member', '个人中心', '个人中心', 'v1',
 '{"header":{"style":1},"metrics":{"items":[{"id":"balance","label":"余额(元)","show":true,"sort":0},{"id":"voucher","label":"抵扣券","show":true,"sort":1},{"id":"coupon","label":"优惠券","show":true,"sort":2},{"id":"points","label":"积分","show":true,"sort":3}]},"order":{"show":true,"title":"我的订单","style":1},"menus":[{"id":"service","title":"我的服务","show":true,"items":[{"id":"address","label":"地址管理","icon":"","link":"","show":true,"sort":0},{"id":"couponCenter","label":"领券中心","icon":"","link":"","show":true,"sort":1},{"id":"distribution","label":"分销中心","icon":"","link":"","show":true,"sort":2},{"id":"checkin","label":"签到有礼","icon":"","link":"","show":true,"sort":3},{"id":"favorite","label":"我的收藏","icon":"","link":"","show":true,"sort":4},{"id":"points","label":"积分商城","icon":"","link":"","show":true,"sort":5},{"id":"station","label":"配送站","icon":"","link":"","show":true,"sort":6},{"id":"message","label":"我的消息","icon":"","link":"","show":true,"sort":7}]},{"id":"more","title":"更多功能","show":true,"items":[{"id":"coupon","label":"我的优惠券","icon":"","link":"","show":true,"sort":0},{"id":"physicalCoupon","label":"我的实物券","icon":"","link":"","show":true,"sort":1},{"id":"supplier","label":"供应商申请","icon":"","link":"","show":true,"sort":2},{"id":"agent","label":"区域代理申请","icon":"","link":"","show":true,"sort":3},{"id":"lottery","label":"我的抽奖","icon":"","link":"","show":true,"sort":4},{"id":"team","label":"我的团队","icon":"","link":"","show":true,"sort":5},{"id":"setting","label":"设置","icon":"","link":"","show":true,"sort":6},{"id":"invoice","label":"发票管理","icon":"","link":"","show":true,"sort":7},{"id":"application","label":"申请记录","icon":"","link":"","show":true,"sort":8},{"id":"service","label":"客服帮助","icon":"","link":"","show":true,"sort":9}]}]}',
 'Y', 'Y', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067072900000000002', '-1', 3, 'category', '商品分类', '商品分类', 'v1',
 '{"level":2,"layout":1,"showSearch":true,"showBanner":true}',
 'Y', 'Y', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871'),
('2067072900000000003', '-1', 3, 'product_detail', '商品详情', '商品详情', 'v1',
 '{"openShare":true,"swiperDot":true,"showService":true,"showReply":true,"replyNum":3,"showRecommend":false,"showCart":true}',
 'Y', 'Y', 'Y', 'NOT_DELETE', NOW(), '1543837863788879871');

-- superAdmin=1570687866138206208, bizAdmin=1570687866138206209

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT * FROM (
    SELECT '2067072900000000011' AS id, '-1' AS tenant, '1570687866138206208' AS role_id, '/shop/diy/fixedDetail' AS api, 'SYS_ROLE_HAS_PERMISSION' AS cat, '{"apiUrl":"/shop/diy/fixedDetail","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}' AS ext UNION ALL
    SELECT '2067072900000000012', '-1', '1570687866138206208', '/shop/diy/fixedSave', 'SYS_ROLE_HAS_PERMISSION', '{"apiUrl":"/shop/diy/fixedSave","scopeCategory":"SCOPE_ALL","scopeDefineOrgIdList":[]}'
) AS src
WHERE NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` r
    WHERE r.`OBJECT_ID` = src.role_id AND r.`TARGET_ID` = src.api AND r.`CATEGORY` = src.cat
);

-- 业务管理员：复制超管已有固定页 API 权限
INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT CONCAT('2067072910000', LPAD(ROW_NUMBER() OVER (ORDER BY src.`TARGET_ID`), 3, '0')),
       '-1', '1570687866138206209', src.`TARGET_ID`, 'SYS_ROLE_HAS_PERMISSION', src.`EXT_JSON`
FROM `SYS_RELATION` src
WHERE src.`OBJECT_ID` = '1570687866138206208'
  AND src.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  AND src.`TARGET_ID` REGEXP '^/shop/diy/fixed(Detail|Save)$'
  AND NOT EXISTS (
    SELECT 1 FROM `SYS_RELATION` dst
    WHERE dst.`OBJECT_ID` = '1570687866138206209'
      AND dst.`TARGET_ID` = src.`TARGET_ID`
      AND dst.`CATEGORY` = 'SYS_ROLE_HAS_PERMISSION'
  );
