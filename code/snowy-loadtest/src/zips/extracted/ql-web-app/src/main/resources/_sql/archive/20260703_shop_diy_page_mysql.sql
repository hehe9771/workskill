-- ============================================================
-- 商城装修（DIY）页面表 + 默认首页种子
-- 日期：2026-07-03
-- ============================================================

CREATE TABLE IF NOT EXISTS `shop_diy_page` (
  `id`              varchar(20)  NOT NULL COMMENT '主键',
  `tenant_id`       varchar(20)  DEFAULT '-1' COMMENT '租户ID',
  `type`            tinyint      NOT NULL DEFAULT 1 COMMENT '1首页/专题 3固定页可视化',
  `template_code`   varchar(64)  DEFAULT '' COMMENT 'member/category等固定页编码',
  `name`            varchar(100) NOT NULL DEFAULT '' COMMENT '模板名称',
  `title`           varchar(100) DEFAULT '' COMMENT '页面标题',
  `version`         varchar(32)  DEFAULT '' COMMENT '版本号(C端缓存)',
  `cover_image`     varchar(500) DEFAULT '' COMMENT '封面图',
  `value`           longtext     COMMENT '页面JSON(pageMeta+widgets)',
  `default_value`   longtext     COMMENT '还原快照',
  `color_data`      longtext     COMMENT '主题色JSON',
  `status`          varchar(8)   DEFAULT 'N' COMMENT 'Y=当前启用首页',
  `is_diy`          varchar(8)   DEFAULT 'Y' COMMENT '是否DIY页面',
  `is_show`         varchar(8)   DEFAULT 'Y' COMMENT '页面是否显示',
  `is_bg_color`     varchar(8)   DEFAULT 'N' COMMENT '启用背景色',
  `is_bg_pic`       varchar(8)   DEFAULT 'N' COMMENT '启用背景图',
  `color_picker`    varchar(20)  DEFAULT '' COMMENT '背景色',
  `bg_pic`          varchar(500) DEFAULT '' COMMENT '背景图',
  `bg_tab_val`      tinyint      DEFAULT 0 COMMENT '背景图样式0拉伸1平铺2锁定',
  `delete_flag`     varchar(10)  DEFAULT 'NOT_DELETE',
  `create_time`     datetime     DEFAULT NULL,
  `create_user`     varchar(20)  DEFAULT NULL,
  `update_time`     datetime     DEFAULT NULL,
  `update_user`     varchar(20)  DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_diy_type_status` (`type`, `status`),
  KEY `idx_diy_template` (`template_code`, `type`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商城装修页面';

-- 默认首页（可被管理端编辑器覆盖）
INSERT IGNORE INTO `shop_diy_page` (
  `id`, `tenant_id`, `type`, `template_code`, `name`, `title`, `version`, `cover_image`, `value`,
  `status`, `is_diy`, `is_show`, `is_bg_color`, `color_picker`, `delete_flag`, `create_time`, `create_user`
) VALUES (
  '2067070300000000001',
  '-1',
  1,
  'home_default',
  '青蓝默认首页',
  '青蓝山泉',
  'v1',
  '',
  '{"pageMeta":{"title":"青蓝山泉","isShow":true,"isBgColor":true,"colorPicker":"#f3f8fb","isBgPic":false,"bgPic":"","bgTabVal":0},"widgets":[{"id":"w_search_1","name":"searchBox","isHide":false,"placeholder":"搜索商品 / 门店 / 服务"},{"id":"w_swiper_1","name":"swiperBg","isHide":false,"swiperConfig":{"list":[{"img":"https://picsum.photos/750/320?random=ql1","link":"","title":"青蓝山泉"},{"img":"https://picsum.photos/750/320?random=ql2","link":"","title":"源头好水"}]}},{"id":"w_notice_1","name":"news","isHide":false,"rollConfig":{"list":[{"text":"欢迎使用青蓝山泉商城"},{"text":"新用户专享体验装限时特惠"}]}},{"id":"w_menu_1","name":"menus","isHide":false,"rowConfig":{"val":4},"menuConfig":{"list":[{"title":"水源资质","link":""},{"title":"领券中心","link":""},{"title":"积分商城","link":""},{"title":"每日签到","link":""},{"title":"精品优选","link":""},{"title":"知识科普","link":""},{"title":"发现视频","link":""},{"title":"服务中心","link":""}]}},{"id":"w_title_1","name":"titles","isHide":false,"titleConfig":{"val":"为你推荐"}},{"id":"w_goods_1","name":"goodList","isHide":false,"typeConfig":{"activeValue":5},"numberConfig":{"val":6},"styleConfig":{"tabVal":1},"goodsList":{"ids":[]}}]}',
  'Y',
  'Y',
  'Y',
  'Y',
  '#f3f8fb',
  'NOT_DELETE',
  NOW(),
  '1543837863788879871'
);
