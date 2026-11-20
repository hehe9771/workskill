-- 培训会议：会议、绑定套餐、报名单、参会人、占座
-- 日期：2026-10-22
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

CREATE TABLE IF NOT EXISTS `shop_meeting` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `title` varchar(128) NOT NULL COMMENT '标题',
  `cover_url` varchar(512) NOT NULL COMMENT '介绍图',
  `start_time` datetime NOT NULL COMMENT '会议开始',
  `end_time` datetime NOT NULL COMMENT '会议结束',
  `location` varchar(255) NOT NULL COMMENT '地点',
  `content` mediumtext COMMENT '富文本介绍',
  `product_required` char(1) NOT NULL DEFAULT 'N' COMMENT '是否必须选套餐 Y/N',
  `capacity` int DEFAULT NULL COMMENT '人数上限，空表示不限制',
  `occupied_count` int NOT NULL DEFAULT 0 COMMENT '当前占用人数',
  `signup_start` datetime DEFAULT NULL COMMENT '报名区间开始，空表示上架后即可报名，有值须早于会议开始',
  `signup_end` datetime DEFAULT NULL COMMENT '报名区间结束，空表示会议开始前截止，有值须早于会议开始',
  `status` varchar(16) NOT NULL DEFAULT 'OFF' COMMENT 'ON上架/OFF下架',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训会议';

CREATE TABLE IF NOT EXISTS `shop_meeting_product` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `meeting_id` bigint NOT NULL COMMENT '会议ID',
  `product_id` bigint NOT NULL COMMENT '商品ID',
  `sku_id` bigint NOT NULL COMMENT '规格ID',
  `sort_code` int NOT NULL DEFAULT 0 COMMENT '排序',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_shop_meeting_product_meeting` (`meeting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训会议绑定套餐';

CREATE TABLE IF NOT EXISTS `shop_meeting_signup` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `signup_no` varchar(64) NOT NULL COMMENT '报名编号',
  `meeting_id` bigint NOT NULL COMMENT '会议ID',
  `buyer_user_id` bigint NOT NULL COMMENT '报名人用户ID',
  `buyer_cid` int NOT NULL COMMENT '报名人用户编码',
  `buyer_name` varchar(255) NOT NULL COMMENT '报名人姓名快照',
  `status` varchar(16) NOT NULL COMMENT 'PENDING_PAY/CONFIRMED/CLOSED',
  `order_id` bigint DEFAULT NULL COMMENT '订单ID，应付为0时为空',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `pay_amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT '套餐单价合计',
  `attendee_count` int NOT NULL COMMENT '本次参会人数',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_shop_meeting_signup_meeting` (`meeting_id`),
  KEY `idx_shop_meeting_signup_order` (`order_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训会议报名单';

CREATE TABLE IF NOT EXISTS `shop_meeting_attendee` (
  `id` bigint NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) DEFAULT NULL COMMENT '租户ID',
  `signup_id` bigint NOT NULL COMMENT '报名单ID',
  `meeting_id` bigint NOT NULL COMMENT '会议ID',
  `member_id` bigint NOT NULL COMMENT '参会会员ID',
  `user_code` int NOT NULL COMMENT '参会人用户编码',
  `member_name` varchar(255) NOT NULL COMMENT '参会人姓名快照',
  `phone` varchar(255) NOT NULL COMMENT '报名电话，SM4存储',
  `gender` varchar(16) NOT NULL COMMENT 'MALE/FEMALE',
  `province_id` bigint NOT NULL COMMENT '省地区ID',
  `city_id` bigint NOT NULL COMMENT '市地区ID',
  `district_id` bigint NOT NULL COMMENT '区地区ID',
  `province_name` varchar(64) NOT NULL COMMENT '省',
  `city_name` varchar(64) NOT NULL COMMENT '市',
  `district_name` varchar(64) NOT NULL COMMENT '区',
  `product_id` bigint DEFAULT NULL COMMENT '套餐商品ID',
  `sku_id` bigint DEFAULT NULL COMMENT '套餐规格ID',
  `product_name` varchar(255) DEFAULT NULL COMMENT '套餐名称快照',
  `sku_name` varchar(500) DEFAULT NULL COMMENT '规格名称快照',
  `price` decimal(18,2) DEFAULT NULL COMMENT '单价快照',
  `order_product_id` bigint DEFAULT NULL COMMENT '订单商品行ID',
  `status` varchar(16) NOT NULL COMMENT 'ACTIVE占用中/RELEASED已释放',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(64) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(64) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_shop_meeting_attendee_signup` (`signup_id`),
  KEY `idx_shop_meeting_attendee_meeting` (`meeting_id`),
  KEY `idx_shop_meeting_attendee_order_product` (`order_product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训会议参会人';

CREATE TABLE IF NOT EXISTS `shop_meeting_hold` (
  `id` bigint NOT NULL COMMENT '主键',
  `meeting_id` bigint NOT NULL COMMENT '会议ID',
  `member_id` bigint NOT NULL COMMENT '参会会员ID',
  `signup_id` bigint NOT NULL COMMENT '报名单ID',
  `attendee_id` bigint NOT NULL COMMENT '参会人ID',
  `create_time` datetime DEFAULT NULL COMMENT '占座时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_meeting_member` (`meeting_id`, `member_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='培训会议占座';

-- 会议管理菜单。按钮 CODE 是权限码。buttonInfo 存按钮主键，授权页按主键回显后再解析成这些权限码。
SET @SHOP_CATALOG := (
    SELECT PARENT_ID FROM SYS_RESOURCE
    WHERE DELETE_FLAG = 'NOT_DELETE' AND COMPONENT IN ('shop/product/index', 'shop/product')
    ORDER BY ID LIMIT 1
);
SET @SHOP_MODULE := (
    SELECT MODULE FROM SYS_RESOURCE
    WHERE DELETE_FLAG = 'NOT_DELETE' AND COMPONENT IN ('shop/product/index', 'shop/product')
    ORDER BY ID LIMIT 1
);
SET @CU := '1543837863788879871';
SET @SUPER_ROLE := '1570687866138206208';
SET @MENU_ID := '2067102200000001701';

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT @MENU_ID, '-1', @SHOP_CATALOG, '会议管理', 'shopMeeting', 'shopMeeting', 'MENU',
       @SHOP_MODULE, 'MENU', '/shop/meeting', 'shop/meeting/index', 'schedule-outlined', NULL,
       'YES', 'YES', 'YES', 55, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE @SHOP_CATALOG IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID);

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001702', '-1', @MENU_ID, '分页', 'shopMeetingPage', '/shop/meeting/page', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 1, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001702');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001703', '-1', @MENU_ID, '新增', 'shopMeetingAdd', '/shop/meeting/add', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 2, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001703');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001704', '-1', @MENU_ID, '编辑', 'shopMeetingEdit', '/shop/meeting/edit', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 3, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001704');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001705', '-1', @MENU_ID, '删除', 'shopMeetingDelete', '/shop/meeting/delete', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 4, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001705');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001706', '-1', @MENU_ID, '详情', 'shopMeetingDetail', '/shop/meeting/detail', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 5, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001706');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001707', '-1', @MENU_ID, '参会人', 'shopMeetingAttendeePage', '/shop/meeting/attendee/page', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 6, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001707');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001708', '-1', @MENU_ID, '导出', 'shopMeetingAttendeeExport', '/shop/meeting/attendee/export', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 7, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001708');

INSERT INTO `SYS_RESOURCE` (
    `ID`, `TENANT_ID`, `PARENT_ID`, `TITLE`, `NAME`, `CODE`, `CATEGORY`,
    `MODULE`, `MENU_TYPE`, `PATH`, `COMPONENT`, `ICON`, `COLOR`,
    `VISIBLE`, `DISPLAY_LAYOUT`, `KEEP_LIVE`, `SORT_CODE`, `EXT_JSON`,
    `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`
)
SELECT '2067102200000001709', '-1', @MENU_ID, '取消报名', 'shopMeetingCancel', '/shop/meeting/cancel', 'BUTTON',
       NULL, 'BUTTON', NULL, NULL, NULL, NULL,
       NULL, NULL, NULL, 8, NULL,
       'NOT_DELETE', NOW(), @CU, NOW(), @CU
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = '2067102200000001709');

INSERT INTO `SYS_RELATION` (`ID`, `TENANT_ID`, `OBJECT_ID`, `TARGET_ID`, `CATEGORY`, `EXT_JSON`)
SELECT '2067102200000001710', '-1', @SUPER_ROLE, @MENU_ID, 'SYS_ROLE_HAS_RESOURCE',
       '{"menuId":"2067102200000001701","buttonInfo":["2067102200000001702","2067102200000001703","2067102200000001704","2067102200000001705","2067102200000001706","2067102200000001707","2067102200000001708","2067102200000001709"]}'
FROM DUAL
WHERE EXISTS (SELECT 1 FROM `SYS_RESOURCE` WHERE `ID` = @MENU_ID)
  AND NOT EXISTS (
      SELECT 1 FROM `SYS_RELATION`
      WHERE `OBJECT_ID` = @SUPER_ROLE AND `TARGET_ID` = @MENU_ID AND `CATEGORY` = 'SYS_ROLE_HAS_RESOURCE'
  );
