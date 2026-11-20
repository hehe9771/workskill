-- 业务雪花 ID：varchar → signed bigint（635 列 / 221 表）
--
-- 空库请直接导入新基准 baseline/ql-cloud-ent-baseline.sql，不必跑本文件。
-- 已有库：先把空串清成 NULL，再 ALTER MODIFY。重导可跳过 UPDATE。
-- 使用有符号 bigint，不要 unsigned（JDBC 会映射成 BigInteger）。
-- 生成：node scripts/_scan/gen-id-bigint-ddl.js
-- 源：scripts/_scan/id-final-convert.json

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

UPDATE `agent_user` SET `id` = NULL WHERE `id` = '';
UPDATE `agent_user` SET `parent_user_id` = NULL WHERE `parent_user_id` = '';
UPDATE `agent_user` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `agent_user`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `parent_user_id` bigint DEFAULT NULL COMMENT '上级分销商用户ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `biz_allocation_beneficiary` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_allocation_beneficiary`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_allocation_category` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_allocation_category`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_allocation_rule_item` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_allocation_rule_item` SET `rule_id` = NULL WHERE `rule_id` = '';

ALTER TABLE `biz_allocation_rule_item`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `rule_id` bigint NOT NULL COMMENT '规则ID';

UPDATE `biz_allocation_rule` SET `category_id` = NULL WHERE `category_id` = '';
UPDATE `biz_allocation_rule` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_allocation_rule` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `biz_allocation_rule` SET `successor_rule_id` = NULL WHERE `successor_rule_id` = '';

ALTER TABLE `biz_allocation_rule`
  MODIFY COLUMN `category_id` bigint DEFAULT NULL COMMENT '分类ID',
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '关联产品ID',
  MODIFY COLUMN `successor_rule_id` bigint DEFAULT NULL;

UPDATE `biz_benefit_binding` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_binding` SET `subject_id` = NULL WHERE `subject_id` = '';
UPDATE `biz_benefit_binding` SET `target_id` = NULL WHERE `target_id` = '';

ALTER TABLE `biz_benefit_binding`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `subject_id` bigint NOT NULL COMMENT '商品ID或roleLevelId',
  MODIFY COLUMN `target_id` bigint NOT NULL;

UPDATE `biz_benefit_grant` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_grant` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `biz_benefit_grant` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_benefit_grant` SET `role_type_id` = NULL WHERE `role_type_id` = '';
UPDATE `biz_benefit_grant` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `biz_benefit_grant`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID',
  MODIFY COLUMN `role_level_id` bigint DEFAULT NULL COMMENT '角色层级',
  MODIFY COLUMN `role_type_id` bigint DEFAULT NULL COMMENT '角色类型',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `biz_benefit_issue_log` SET `binding_id` = NULL WHERE `binding_id` = '';
UPDATE `biz_benefit_issue_log` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_issue_log` SET `item_id` = NULL WHERE `item_id` = '';
UPDATE `biz_benefit_issue_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `biz_benefit_issue_log` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `biz_benefit_issue_log` SET `subject_id` = NULL WHERE `subject_id` = '';
UPDATE `biz_benefit_issue_log` SET `target_id` = NULL WHERE `target_id` = '';
UPDATE `biz_benefit_issue_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `biz_benefit_issue_log`
  MODIFY COLUMN `binding_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `item_id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID；ROLE_OPEN时填0',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID；PRODUCT时填0',
  MODIFY COLUMN `subject_id` bigint NOT NULL,
  MODIFY COLUMN `target_id` bigint DEFAULT NULL,
  MODIFY COLUMN `user_id` bigint DEFAULT NULL;

UPDATE `biz_benefit_item` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_benefit_item`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_benefit_package_line` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_package_line` SET `item_id` = NULL WHERE `item_id` = '';
UPDATE `biz_benefit_package_line` SET `package_id` = NULL WHERE `package_id` = '';

ALTER TABLE `biz_benefit_package_line`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `item_id` bigint NOT NULL,
  MODIFY COLUMN `package_id` bigint NOT NULL;

UPDATE `biz_benefit_package` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_benefit_package`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_benefit_pick_record` SET `grant_id` = NULL WHERE `grant_id` = '';
UPDATE `biz_benefit_pick_record` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_pick_record` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `biz_benefit_pick_record`
  MODIFY COLUMN `grant_id` bigint NOT NULL COMMENT '权益发放ID',
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '产品ID';

UPDATE `biz_benefit_template_product` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_template_product` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `biz_benefit_template_product` SET `template_id` = NULL WHERE `template_id` = '';

ALTER TABLE `biz_benefit_template_product`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '产品ID',
  MODIFY COLUMN `template_id` bigint NOT NULL COMMENT '模板ID';

UPDATE `biz_benefit_template` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_benefit_template` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_benefit_template` SET `role_type_id` = NULL WHERE `role_type_id` = '';

ALTER TABLE `biz_benefit_template`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_level_id` bigint NOT NULL COMMENT '角色层级ID',
  MODIFY COLUMN `role_type_id` bigint NOT NULL COMMENT '角色类型ID';

UPDATE `biz_bet_exclude` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_bet_exclude` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_bet_exclude` SET `role_type_id` = NULL WHERE `role_type_id` = '';

ALTER TABLE `biz_bet_exclude`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_level_id` bigint NOT NULL COMMENT '角色层级ID',
  MODIFY COLUMN `role_type_id` bigint NOT NULL COMMENT '角色类型ID';

UPDATE `biz_biz_allocation_item` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_biz_allocation_item`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_biz_allocation_setting` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_biz_allocation_setting`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_deposit_bet` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_deposit_bet` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `biz_deposit_bet` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_deposit_bet` SET `role_type_id` = NULL WHERE `role_type_id` = '';
UPDATE `biz_deposit_bet` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `biz_deposit_bet`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '关联角色ID',
  MODIFY COLUMN `role_level_id` bigint DEFAULT NULL COMMENT '角色层级',
  MODIFY COLUMN `role_type_id` bigint DEFAULT NULL COMMENT '角色类型',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `biz_earning_record` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_earning_record` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `biz_earning_record` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_earning_record` SET `role_type_id` = NULL WHERE `role_type_id` = '';
UPDATE `biz_earning_record` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `biz_earning_record`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  MODIFY COLUMN `role_level_id` bigint DEFAULT NULL COMMENT '角色层级',
  MODIFY COLUMN `role_type_id` bigint DEFAULT NULL COMMENT '角色类型',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `biz_ladder_plan` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_ladder_plan` SET `ladder_id` = NULL WHERE `ladder_id` = '';

ALTER TABLE `biz_ladder_plan`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `ladder_id` bigint NOT NULL COMMENT '阶梯ID';

UPDATE `biz_ladder_settle_log` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_ladder_settle_log` SET `plan_id` = NULL WHERE `plan_id` = '';
UPDATE `biz_ladder_settle_log` SET `role_id` = NULL WHERE `role_id` = '';

ALTER TABLE `biz_ladder_settle_log`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plan_id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL;

UPDATE `biz_ladder_step` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_ladder_step` SET `plan_id` = NULL WHERE `plan_id` = '';

ALTER TABLE `biz_ladder_step`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plan_id` bigint NOT NULL COMMENT '方案ID';

UPDATE `biz_ladder` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_ladder` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_ladder` SET `role_type_id` = NULL WHERE `role_type_id` = '';

ALTER TABLE `biz_ladder`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_level_id` bigint DEFAULT NULL COMMENT '适用角色层级',
  MODIFY COLUMN `role_type_id` bigint DEFAULT NULL COMMENT '适用角色类型';

UPDATE `biz_notice` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `biz_notice`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键';

UPDATE `biz_performance_product` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_performance_product` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `biz_performance_product`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID';

UPDATE `biz_performance_rule_step` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_performance_rule_step` SET `rule_id` = NULL WHERE `rule_id` = '';

ALTER TABLE `biz_performance_rule_step`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `rule_id` bigint NOT NULL;

UPDATE `biz_performance_rule` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_performance_rule`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_pre_condition` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_pre_condition` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `biz_pre_condition` SET `require_role_level_id` = NULL WHERE `require_role_level_id` = '';
UPDATE `biz_pre_condition` SET `require_role_type_id` = NULL WHERE `require_role_type_id` = '';
UPDATE `biz_pre_condition` SET `role_level_id` = NULL WHERE `role_level_id` = '';
UPDATE `biz_pre_condition` SET `role_type_id` = NULL WHERE `role_type_id` = '';

ALTER TABLE `biz_pre_condition`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '需购买产品ID',
  MODIFY COLUMN `require_role_level_id` bigint DEFAULT NULL COMMENT '前置角色层级ID',
  MODIFY COLUMN `require_role_type_id` bigint DEFAULT NULL COMMENT '前置角色类型ID',
  MODIFY COLUMN `role_level_id` bigint NOT NULL COMMENT '目标角色层级ID',
  MODIFY COLUMN `role_type_id` bigint NOT NULL COMMENT '目标角色类型ID';

UPDATE `biz_role_cloud_product` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_role_cloud_product` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `biz_role_cloud_product` SET `role_id` = NULL WHERE `role_id` = '';

ALTER TABLE `biz_role_cloud_product`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '产品ID',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID';

UPDATE `biz_role_level` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_role_level` SET `type_id` = NULL WHERE `type_id` = '';

ALTER TABLE `biz_role_level`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `type_id` bigint NOT NULL COMMENT '角色类型ID';

UPDATE `biz_role_payment` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_role_payment` SET `role_id` = NULL WHERE `role_id` = '';

ALTER TABLE `biz_role_payment`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID';

UPDATE `biz_role_type` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `biz_role_type`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `biz_role` SET `branch_role_id` = NULL WHERE `branch_role_id` = '';
UPDATE `biz_role` SET `city_id` = NULL WHERE `city_id` = '';
UPDATE `biz_role` SET `district_id` = NULL WHERE `district_id` = '';
UPDATE `biz_role` SET `id` = NULL WHERE `id` = '';
UPDATE `biz_role` SET `investment_center_role_id` = NULL WHERE `investment_center_role_id` = '';
UPDATE `biz_role` SET `ladder_plan_id` = NULL WHERE `ladder_plan_id` = '';
UPDATE `biz_role` SET `level_id` = NULL WHERE `level_id` = '';
UPDATE `biz_role` SET `package_order_id` = NULL WHERE `package_order_id` = '';
UPDATE `biz_role` SET `province_id` = NULL WHERE `province_id` = '';
UPDATE `biz_role` SET `referrer_role_id` = NULL WHERE `referrer_role_id` = '';
UPDATE `biz_role` SET `type_id` = NULL WHERE `type_id` = '';
UPDATE `biz_role` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `biz_role`
  MODIFY COLUMN `branch_role_id` bigint DEFAULT NULL COMMENT '所属分公司角色ID',
  MODIFY COLUMN `city_id` bigint DEFAULT NULL COMMENT '市地区ID',
  MODIFY COLUMN `district_id` bigint DEFAULT NULL COMMENT '区地区ID',
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `investment_center_role_id` bigint DEFAULT NULL COMMENT '所属招商服务中心角色ID',
  MODIFY COLUMN `ladder_plan_id` bigint DEFAULT NULL COMMENT '业绩阶梯方案ID',
  MODIFY COLUMN `level_id` bigint NOT NULL COMMENT '角色层级ID',
  MODIFY COLUMN `package_order_id` bigint DEFAULT NULL COMMENT '资格套餐商城订单ID',
  MODIFY COLUMN `province_id` bigint DEFAULT NULL COMMENT '省地区ID',
  MODIFY COLUMN `referrer_role_id` bigint DEFAULT NULL COMMENT '推荐人角色ID',
  MODIFY COLUMN `type_id` bigint NOT NULL COMMENT '角色类型ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `client_relation` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `client_relation`
  MODIFY COLUMN `ID` bigint NOT NULL;

UPDATE `client_user_ext` SET `ID` = NULL WHERE `ID` = '';
UPDATE `client_user_ext` SET `USER_ID` = NULL WHERE `USER_ID` = '';

ALTER TABLE `client_user_ext`
  MODIFY COLUMN `ID` bigint NOT NULL,
  MODIFY COLUMN `USER_ID` bigint NOT NULL COMMENT '用户id';

UPDATE `client_user_password` SET `ID` = NULL WHERE `ID` = '';
UPDATE `client_user_password` SET `USER_ID` = NULL WHERE `USER_ID` = '';

ALTER TABLE `client_user_password`
  MODIFY COLUMN `ID` bigint NOT NULL,
  MODIFY COLUMN `USER_ID` bigint DEFAULT NULL COMMENT '用户id';

UPDATE `client_user` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `client_user`
  MODIFY COLUMN `ID` bigint NOT NULL;

UPDATE `cloud_stock_ledger` SET `id` = NULL WHERE `id` = '';
UPDATE `cloud_stock_ledger` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `cloud_stock_ledger` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `cloud_stock_ledger` SET `station_id` = NULL WHERE `station_id` = '';
UPDATE `cloud_stock_ledger` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `cloud_stock_ledger`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `station_id` bigint DEFAULT NULL,
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL;

UPDATE `content_article_category` SET `id` = NULL WHERE `id` = '';
UPDATE `content_article_category` SET `parent_id` = NULL WHERE `parent_id` = '';

ALTER TABLE `content_article_category`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `parent_id` bigint DEFAULT '0' COMMENT '上级分类ID，0为顶级';

UPDATE `content_article` SET `category_id` = NULL WHERE `category_id` = '';
UPDATE `content_article` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `content_article`
  MODIFY COLUMN `category_id` bigint DEFAULT NULL COMMENT '文章分类ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `content_poster` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `content_poster`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `content_source_point` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `content_source_point`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `content_video_category` SET `id` = NULL WHERE `id` = '';
UPDATE `content_video_category` SET `parent_id` = NULL WHERE `parent_id` = '';

ALTER TABLE `content_video_category`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `parent_id` bigint DEFAULT '0' COMMENT '上级分类ID';

UPDATE `content_video` SET `category_id` = NULL WHERE `category_id` = '';
UPDATE `content_video` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `content_video`
  MODIFY COLUMN `category_id` bigint DEFAULT NULL COMMENT '话题/分类ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `cs_agent` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `cs_agent`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `cs_config` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `cs_config`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `cs_feedback` SET `id` = NULL WHERE `id` = '';
UPDATE `cs_feedback` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `cs_feedback`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint DEFAULT NULL;

UPDATE `cs_message` SET `biz_id` = NULL WHERE `biz_id` = '';
UPDATE `cs_message` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `cs_message`
  MODIFY COLUMN `biz_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `cs_session` SET `agent_id` = NULL WHERE `agent_id` = '';
UPDATE `cs_session` SET `id` = NULL WHERE `id` = '';
UPDATE `cs_session` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `cs_session`
  MODIFY COLUMN `agent_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `cs_speech` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `cs_speech`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `delivery_express` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `delivery_express`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `delivery_freight_rule` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_freight_rule` SET `region_id` = NULL WHERE `region_id` = '';
UPDATE `delivery_freight_rule` SET `template_id` = NULL WHERE `template_id` = '';

ALTER TABLE `delivery_freight_rule`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `region_id` bigint DEFAULT NULL COMMENT '地区ID',
  MODIFY COLUMN `template_id` bigint NOT NULL;

UPDATE `delivery_freight_template` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `delivery_freight_template`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `delivery_freight_undeliverable` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_freight_undeliverable` SET `region_id` = NULL WHERE `region_id` = '';
UPDATE `delivery_freight_undeliverable` SET `template_id` = NULL WHERE `template_id` = '';

ALTER TABLE `delivery_freight_undeliverable`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `region_id` bigint DEFAULT NULL COMMENT '地区ID',
  MODIFY COLUMN `template_id` bigint NOT NULL;

UPDATE `delivery_label_setting` SET `express_id` = NULL WHERE `express_id` = '';
UPDATE `delivery_label_setting` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_label_setting` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `delivery_label_setting`
  MODIFY COLUMN `express_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID，空=平台配置';

UPDATE `delivery_local_order_transfer` SET `from_station_id` = NULL WHERE `from_station_id` = '';
UPDATE `delivery_local_order_transfer` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_local_order_transfer` SET `local_order_id` = NULL WHERE `local_order_id` = '';
UPDATE `delivery_local_order_transfer` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `delivery_local_order_transfer` SET `to_station_id` = NULL WHERE `to_station_id` = '';

ALTER TABLE `delivery_local_order_transfer`
  MODIFY COLUMN `from_station_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `local_order_id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `to_station_id` bigint NOT NULL;

UPDATE `delivery_local_order` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_local_order` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `delivery_local_order` SET `station_id` = NULL WHERE `station_id` = '';
UPDATE `delivery_local_order` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `delivery_local_order`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '商城订单ID',
  MODIFY COLUMN `station_id` bigint DEFAULT NULL COMMENT '配送站ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '买家ID';

UPDATE `delivery_order_stock_reservation` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_order_stock_reservation` SET `local_order_id` = NULL WHERE `local_order_id` = '';
UPDATE `delivery_order_stock_reservation` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `delivery_order_stock_reservation` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `delivery_order_stock_reservation` SET `station_id` = NULL WHERE `station_id` = '';

ALTER TABLE `delivery_order_stock_reservation`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `local_order_id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `station_id` bigint NOT NULL;

UPDATE `delivery_replenish_apply` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_replenish_apply` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `delivery_replenish_apply` SET `station_id` = NULL WHERE `station_id` = '';
UPDATE `delivery_replenish_apply` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `delivery_replenish_apply`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `station_id` bigint NOT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

UPDATE `delivery_station_address` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_station_address` SET `station_id` = NULL WHERE `station_id` = '';

ALTER TABLE `delivery_station_address`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `station_id` bigint NOT NULL;

UPDATE `delivery_station_product_stock` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_station_product_stock` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `delivery_station_product_stock` SET `station_id` = NULL WHERE `station_id` = '';

ALTER TABLE `delivery_station_product_stock`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `station_id` bigint NOT NULL COMMENT '配送站ID';

UPDATE `delivery_station` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_station` SET `user_id` = NULL WHERE `user_id` = '';
UPDATE `delivery_station` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `delivery_station`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint DEFAULT NULL,
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '绑定仓储中心ID(logistics_warehouse.id)';

UPDATE `delivery_stock_shortage` SET `id` = NULL WHERE `id` = '';
UPDATE `delivery_stock_shortage` SET `owner_id` = NULL WHERE `owner_id` = '';
UPDATE `delivery_stock_shortage` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `delivery_stock_shortage`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `owner_id` bigint DEFAULT NULL COMMENT '配送站ID或云仓角色ID',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '产品ID';

UPDATE `finance_acquisition_commission` SET `claim_id` = NULL WHERE `claim_id` = '';
UPDATE `finance_acquisition_commission` SET `claimant_user_id` = NULL WHERE `claimant_user_id` = '';
UPDATE `finance_acquisition_commission` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_acquisition_commission` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `finance_acquisition_commission` SET `sharer_user_id` = NULL WHERE `sharer_user_id` = '';

ALTER TABLE `finance_acquisition_commission`
  MODIFY COLUMN `claim_id` bigint NOT NULL,
  MODIFY COLUMN `claimant_user_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `sharer_user_id` bigint NOT NULL;

UPDATE `finance_acquisition_replenish_log` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_acquisition_replenish_log` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `finance_acquisition_replenish_log` SET `source_order_id` = NULL WHERE `source_order_id` = '';
UPDATE `finance_acquisition_replenish_log` SET `target_id` = NULL WHERE `target_id` = '';
UPDATE `finance_acquisition_replenish_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_acquisition_replenish_log`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `source_order_id` bigint NOT NULL,
  MODIFY COLUMN `target_id` bigint NOT NULL DEFAULT '0',
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `finance_benefit_adjust` SET `binding_id` = NULL WHERE `binding_id` = '';
UPDATE `finance_benefit_adjust` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_benefit_adjust` SET `item_id` = NULL WHERE `item_id` = '';
UPDATE `finance_benefit_adjust` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_benefit_adjust` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_benefit_adjust`
  MODIFY COLUMN `binding_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `item_id` bigint DEFAULT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `finance_commission_adjust` SET `alloc_detail_id` = NULL WHERE `alloc_detail_id` = '';
UPDATE `finance_commission_adjust` SET `debt_id` = NULL WHERE `debt_id` = '';
UPDATE `finance_commission_adjust` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_commission_adjust` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `finance_commission_adjust` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_commission_adjust` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_commission_adjust`
  MODIFY COLUMN `alloc_detail_id` bigint DEFAULT NULL,
  MODIFY COLUMN `debt_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL,
  MODIFY COLUMN `role_id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `finance_currency_config` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_currency_config`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_currency_trade_flow` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_currency_trade_flow` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_currency_trade_flow`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `finance_debt` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_debt` SET `source_id` = NULL WHERE `source_id` = '';
UPDATE `finance_debt` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_debt`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `source_id` bigint DEFAULT NULL COMMENT '来源业务ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `finance_dividend_distribution_batch` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_distribution_batch` SET `pool_id` = NULL WHERE `pool_id` = '';

ALTER TABLE `finance_dividend_distribution_batch`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `pool_id` bigint NOT NULL COMMENT '分红池ID';

UPDATE `finance_dividend_distribution` SET `batch_id` = NULL WHERE `batch_id` = '';
UPDATE `finance_dividend_distribution` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_distribution` SET `pool_id` = NULL WHERE `pool_id` = '';
UPDATE `finance_dividend_distribution` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_dividend_distribution` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_dividend_distribution`
  MODIFY COLUMN `batch_id` bigint DEFAULT NULL COMMENT '批次ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `pool_id` bigint NOT NULL COMMENT '分红池ID',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `finance_dividend_fund_expense` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_dividend_fund_expense`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `finance_dividend_perf_detail` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_perf_detail` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_dividend_perf_detail` SET `source_id` = NULL WHERE `source_id` = '';
UPDATE `finance_dividend_perf_detail` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_dividend_perf_detail`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '股东/联创角色ID',
  MODIFY COLUMN `source_id` bigint NOT NULL COMMENT '订单号/角色ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `finance_dividend_perf_monthly` SET `batch_id` = NULL WHERE `batch_id` = '';
UPDATE `finance_dividend_perf_monthly` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_perf_monthly` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_dividend_perf_monthly` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_dividend_perf_monthly`
  MODIFY COLUMN `batch_id` bigint DEFAULT NULL COMMENT '发放批次ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `finance_dividend_pool_income` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_pool_income` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `finance_dividend_pool_income` SET `pool_id` = NULL WHERE `pool_id` = '';

ALTER TABLE `finance_dividend_pool_income`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `pool_id` bigint DEFAULT NULL COMMENT '关联分红池ID';

UPDATE `finance_dividend_pool_transfer` SET `from_pool_id` = NULL WHERE `from_pool_id` = '';
UPDATE `finance_dividend_pool_transfer` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_dividend_pool_transfer` SET `to_pool_id` = NULL WHERE `to_pool_id` = '';

ALTER TABLE `finance_dividend_pool_transfer`
  MODIFY COLUMN `from_pool_id` bigint NOT NULL COMMENT '源池ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `to_pool_id` bigint NOT NULL COMMENT '目标池ID';

UPDATE `finance_dividend_pool` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_dividend_pool`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_dividend_weight_config` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_dividend_weight_config`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_fund_pool_day_stat` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_fund_pool_day_stat`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_order_settled_item` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_order_settled_item` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `finance_order_settled_item` SET `settled_id` = NULL WHERE `settled_id` = '';
UPDATE `finance_order_settled_item` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `finance_order_settled_item`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID',
  MODIFY COLUMN `settled_id` bigint NOT NULL COMMENT '结算快照ID',
  MODIFY COLUMN `supplier_id` bigint NOT NULL COMMENT '供应商ID';

UPDATE `finance_order_settled` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_order_settled` SET `order_id` = NULL WHERE `order_id` = '';

ALTER TABLE `finance_order_settled`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL;

UPDATE `finance_recharge_order` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_recharge_order` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_recharge_order`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `finance_reconciliation_day` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_reconciliation_day`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_reconciliation_diff` SET `day_id` = NULL WHERE `day_id` = '';
UPDATE `finance_reconciliation_diff` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_reconciliation_diff`
  MODIFY COLUMN `day_id` bigint NOT NULL COMMENT '日对账单ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_risk_alert` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_risk_alert` SET `source_id` = NULL WHERE `source_id` = '';
UPDATE `finance_risk_alert` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_risk_alert`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `source_id` bigint NOT NULL COMMENT '来源业务ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '关联用户ID';

UPDATE `finance_risk_handle_log` SET `alert_id` = NULL WHERE `alert_id` = '';
UPDATE `finance_risk_handle_log` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_risk_handle_log`
  MODIFY COLUMN `alert_id` bigint NOT NULL COMMENT '预警ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_role_account` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_role_account` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_role_account` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_role_account`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '招商角色ID biz_role.id',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `finance_role_flow` SET `account_id` = NULL WHERE `account_id` = '';
UPDATE `finance_role_flow` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_role_flow` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_role_flow` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_role_flow`
  MODIFY COLUMN `account_id` bigint NOT NULL COMMENT '账户ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint NOT NULL COMMENT '角色ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `finance_settle_batch` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_settle_batch`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `finance_stats` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `finance_stats`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `finance_todo` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_todo` SET `source_id` = NULL WHERE `source_id` = '';

ALTER TABLE `finance_todo`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `source_id` bigint NOT NULL COMMENT '来源业务ID';

UPDATE `finance_user_cash` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_user_cash` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `finance_user_cash` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_user_cash`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint DEFAULT NULL COMMENT '角色ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `finance_user_currency_account` SET `id` = NULL WHERE `id` = '';
UPDATE `finance_user_currency_account` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `finance_user_currency_account`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `logistics_carrier_driver` SET `carrier_id` = NULL WHERE `carrier_id` = '';
UPDATE `logistics_carrier_driver` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_carrier_driver` SET `vehicle_id` = NULL WHERE `vehicle_id` = '';

ALTER TABLE `logistics_carrier_driver`
  MODIFY COLUMN `carrier_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `vehicle_id` bigint DEFAULT NULL COMMENT '绑定车辆ID';

UPDATE `logistics_carrier_vehicle` SET `carrier_id` = NULL WHERE `carrier_id` = '';
UPDATE `logistics_carrier_vehicle` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_carrier_vehicle` SET `truck_model_id` = NULL WHERE `truck_model_id` = '';

ALTER TABLE `logistics_carrier_vehicle`
  MODIFY COLUMN `carrier_id` bigint NOT NULL COMMENT '承运商ID',
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `truck_model_id` bigint DEFAULT NULL COMMENT '车型ID';

UPDATE `logistics_carrier` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_carrier` SET `role_id` = NULL WHERE `role_id` = '';

ALTER TABLE `logistics_carrier`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint DEFAULT NULL COMMENT '绑定角色ID';

UPDATE `logistics_group_purchase_member` SET `group_id` = NULL WHERE `group_id` = '';
UPDATE `logistics_group_purchase_member` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_group_purchase_member` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_group_purchase_member` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_group_purchase_member`
  MODIFY COLUMN `group_id` bigint NOT NULL COMMENT '拼车ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '仓储中心ID';

UPDATE `logistics_group_purchase` SET `created_order_id` = NULL WHERE `created_order_id` = '';
UPDATE `logistics_group_purchase` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_group_purchase` SET `initiator_warehouse_id` = NULL WHERE `initiator_warehouse_id` = '';
UPDATE `logistics_group_purchase` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_group_purchase`
  MODIFY COLUMN `created_order_id` bigint DEFAULT NULL COMMENT '生成的采购订单ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `initiator_warehouse_id` bigint DEFAULT NULL COMMENT '发起人仓储中心ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID';

UPDATE `logistics_plant_inventory` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_plant_inventory` SET `plant_id` = NULL WHERE `plant_id` = '';
UPDATE `logistics_plant_inventory` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_plant_inventory`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plant_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL;

UPDATE `logistics_plant_production_batch` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_plant_production_batch` SET `plan_id` = NULL WHERE `plan_id` = '';
UPDATE `logistics_plant_production_batch` SET `plant_id` = NULL WHERE `plant_id` = '';
UPDATE `logistics_plant_production_batch` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_plant_production_batch`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plan_id` bigint NOT NULL,
  MODIFY COLUMN `plant_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL;

UPDATE `logistics_plant_stock_ledger` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_plant_stock_ledger` SET `plant_id` = NULL WHERE `plant_id` = '';
UPDATE `logistics_plant_stock_ledger` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_plant_stock_ledger`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plant_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL;

UPDATE `logistics_product_threshold` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_product_threshold` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_product_threshold`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID';

UPDATE `logistics_purchase_order_item` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_order_item` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `logistics_purchase_order_item` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_purchase_order_item` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_purchase_order_item`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '分仓仓储中心ID';

UPDATE `logistics_purchase_order_member` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_order_member` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `logistics_purchase_order_member` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_purchase_order_member`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '采购订单ID',
  MODIFY COLUMN `warehouse_id` bigint NOT NULL COMMENT '仓储中心ID';

UPDATE `logistics_purchase_order` SET `carrier_id` = NULL WHERE `carrier_id` = '';
UPDATE `logistics_purchase_order` SET `driver_id` = NULL WHERE `driver_id` = '';
UPDATE `logistics_purchase_order` SET `group_purchase_id` = NULL WHERE `group_purchase_id` = '';
UPDATE `logistics_purchase_order` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_order` SET `plant_id` = NULL WHERE `plant_id` = '';
UPDATE `logistics_purchase_order` SET `suggest_truck_model_id` = NULL WHERE `suggest_truck_model_id` = '';
UPDATE `logistics_purchase_order` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_purchase_order`
  MODIFY COLUMN `carrier_id` bigint DEFAULT NULL COMMENT '承运商ID',
  MODIFY COLUMN `driver_id` bigint DEFAULT NULL COMMENT '司机ID',
  MODIFY COLUMN `group_purchase_id` bigint DEFAULT NULL COMMENT '拼车单号',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `plant_id` bigint DEFAULT NULL COMMENT '水厂ID',
  MODIFY COLUMN `suggest_truck_model_id` bigint DEFAULT NULL COMMENT '建议车型ID',
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '仓储中心ID';

UPDATE `logistics_purchase_plan` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_plan` SET `plant_id` = NULL WHERE `plant_id` = '';
UPDATE `logistics_purchase_plan` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_purchase_plan`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `plant_id` bigint DEFAULT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL;

UPDATE `logistics_purchase_product` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_product` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `logistics_purchase_product`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商城商品ID';

UPDATE `logistics_purchase_receive` SET `driver_id` = NULL WHERE `driver_id` = '';
UPDATE `logistics_purchase_receive` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_purchase_receive` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `logistics_purchase_receive` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_purchase_receive`
  MODIFY COLUMN `driver_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

UPDATE `logistics_station_inventory` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_station_inventory` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_station_inventory` SET `station_id` = NULL WHERE `station_id` = '';

ALTER TABLE `logistics_station_inventory`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT 'Product ID',
  MODIFY COLUMN `station_id` bigint NOT NULL;

UPDATE `logistics_station_replenish_item` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_station_replenish_item` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_station_replenish_item` SET `replenish_id` = NULL WHERE `replenish_id` = '';

ALTER TABLE `logistics_station_replenish_item`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL,
  MODIFY COLUMN `replenish_id` bigint NOT NULL;

UPDATE `logistics_station_replenish` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_station_replenish` SET `station_id` = NULL WHERE `station_id` = '';
UPDATE `logistics_station_replenish` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_station_replenish`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `station_id` bigint NOT NULL COMMENT '配送站ID',
  MODIFY COLUMN `warehouse_id` bigint NOT NULL COMMENT '仓储中心ID';

UPDATE `logistics_station` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_station` SET `user_id` = NULL WHERE `user_id` = '';
UPDATE `logistics_station` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_station`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint DEFAULT NULL,
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '所属仓储中心';

UPDATE `logistics_stock_record` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_stock_record` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `logistics_stock_record` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_stock_record` SET `target_id` = NULL WHERE `target_id` = '';

ALTER TABLE `logistics_stock_record`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '关联订单ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `target_id` bigint DEFAULT NULL COMMENT '目标ID';

UPDATE `logistics_truck_model` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `logistics_truck_model`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `logistics_warehouse_address` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_warehouse_address` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_warehouse_address`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

UPDATE `logistics_warehouse_inventory` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_warehouse_inventory` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `logistics_warehouse_inventory` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `logistics_warehouse_inventory`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

UPDATE `logistics_warehouse` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_warehouse` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `logistics_warehouse` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `logistics_warehouse`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `role_id` bigint DEFAULT NULL COMMENT '绑定角色ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL;

UPDATE `logistics_water_plant` SET `id` = NULL WHERE `id` = '';
UPDATE `logistics_water_plant` SET `role_id` = NULL WHERE `role_id` = '';
UPDATE `logistics_water_plant` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `logistics_water_plant`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `role_id` bigint DEFAULT NULL COMMENT '绑定角色ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '绑定C端用户ID';

UPDATE `marketing_birthday_gift` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_birthday_gift`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `marketing_coupon_user` SET `coupon_id` = NULL WHERE `coupon_id` = '';
UPDATE `marketing_coupon_user` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_coupon_user` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `marketing_coupon_user` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `marketing_coupon_user`
  MODIFY COLUMN `coupon_id` bigint DEFAULT NULL COMMENT '优惠券ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '使用订单ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT 'C端用户ID';

UPDATE `marketing_coupon` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_coupon`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `marketing_giftcard_batch` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_giftcard_batch`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `marketing_giftcard_code` SET `batch_id` = NULL WHERE `batch_id` = '';
UPDATE `marketing_giftcard_code` SET `giftcard_id` = NULL WHERE `giftcard_id` = '';
UPDATE `marketing_giftcard_code` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_giftcard_code` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `marketing_giftcard_code`
  MODIFY COLUMN `batch_id` bigint DEFAULT NULL COMMENT '卡次ID',
  MODIFY COLUMN `giftcard_id` bigint DEFAULT NULL COMMENT '礼品卡ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '兑换用户';

UPDATE `marketing_giftcard_product` SET `giftcard_id` = NULL WHERE `giftcard_id` = '';
UPDATE `marketing_giftcard_product` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_giftcard_product` SET `shop_product_id` = NULL WHERE `shop_product_id` = '';
UPDATE `marketing_giftcard_product` SET `shop_sku_id` = NULL WHERE `shop_sku_id` = '';

ALTER TABLE `marketing_giftcard_product`
  MODIFY COLUMN `giftcard_id` bigint DEFAULT NULL COMMENT '礼品卡ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `shop_product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `shop_sku_id` bigint DEFAULT NULL COMMENT 'SKU ID';

UPDATE `marketing_giftcard` SET `batch_id` = NULL WHERE `batch_id` = '';
UPDATE `marketing_giftcard` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_giftcard`
  MODIFY COLUMN `batch_id` bigint DEFAULT NULL COMMENT '关联卡次',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `marketing_group_activity` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_group_activity` SET `shop_product_id` = NULL WHERE `shop_product_id` = '';

ALTER TABLE `marketing_group_activity`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `shop_product_id` bigint DEFAULT NULL COMMENT '商城商品ID';

UPDATE `marketing_group_participant` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_group_participant` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_group_participant` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `marketing_group_participant` SET `record_id` = NULL WHERE `record_id` = '';
UPDATE `marketing_group_participant` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `marketing_group_participant`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '拼团活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `record_id` bigint DEFAULT NULL COMMENT '开团记录ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `marketing_group_record` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_group_record` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_group_record` SET `leader_user_id` = NULL WHERE `leader_user_id` = '';

ALTER TABLE `marketing_group_record`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '拼团活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `leader_user_id` bigint DEFAULT NULL COMMENT '团长用户ID';

UPDATE `marketing_group_sku` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_group_sku` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_group_sku` SET `shop_sku_id` = NULL WHERE `shop_sku_id` = '';

ALTER TABLE `marketing_group_sku`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '拼团活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `shop_sku_id` bigint DEFAULT NULL COMMENT '商城SKU ID';

UPDATE `marketing_points_product` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_points_product` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `marketing_points_product` SET `sku_id` = NULL WHERE `sku_id` = '';

ALTER TABLE `marketing_points_product`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商城商品ID(兼容可空)',
  MODIFY COLUMN `sku_id` bigint DEFAULT NULL;

UPDATE `marketing_points_sign_config` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_points_sign_config`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `marketing_points_sign_log` SET `config_id` = NULL WHERE `config_id` = '';
UPDATE `marketing_points_sign_log` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_points_sign_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `marketing_points_sign_log`
  MODIFY COLUMN `config_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `marketing_seckill_activity` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_seckill_activity`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `marketing_seckill_order` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_seckill_order` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_seckill_order` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `marketing_seckill_order` SET `seckill_product_id` = NULL WHERE `seckill_product_id` = '';
UPDATE `marketing_seckill_order` SET `seckill_sku_id` = NULL WHERE `seckill_sku_id` = '';
UPDATE `marketing_seckill_order` SET `shop_sku_id` = NULL WHERE `shop_sku_id` = '';
UPDATE `marketing_seckill_order` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `marketing_seckill_order`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '秒杀活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '商城订单ID',
  MODIFY COLUMN `seckill_product_id` bigint DEFAULT NULL COMMENT '秒杀商品ID',
  MODIFY COLUMN `seckill_sku_id` bigint DEFAULT NULL COMMENT '秒杀规格ID',
  MODIFY COLUMN `shop_sku_id` bigint DEFAULT NULL COMMENT '商城SKU ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '买家用户ID';

UPDATE `marketing_seckill_product` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_seckill_product` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_seckill_product` SET `shop_product_id` = NULL WHERE `shop_product_id` = '';

ALTER TABLE `marketing_seckill_product`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '秒杀活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `shop_product_id` bigint DEFAULT NULL COMMENT '商城商品ID';

UPDATE `marketing_seckill_sku` SET `activity_id` = NULL WHERE `activity_id` = '';
UPDATE `marketing_seckill_sku` SET `id` = NULL WHERE `id` = '';
UPDATE `marketing_seckill_sku` SET `seckill_product_id` = NULL WHERE `seckill_product_id` = '';
UPDATE `marketing_seckill_sku` SET `shop_sku_id` = NULL WHERE `shop_sku_id` = '';

ALTER TABLE `marketing_seckill_sku`
  MODIFY COLUMN `activity_id` bigint DEFAULT NULL COMMENT '活动ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `seckill_product_id` bigint DEFAULT NULL COMMENT '秒杀商品ID',
  MODIFY COLUMN `shop_sku_id` bigint DEFAULT NULL COMMENT '商城SKU ID';

UPDATE `marketing_seckill_time_slot` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `marketing_seckill_time_slot`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `member_acquisition_benefit` SET `benefit_item_id` = NULL WHERE `benefit_item_id` = '';
UPDATE `member_acquisition_benefit` SET `id` = NULL WHERE `id` = '';
UPDATE `member_acquisition_benefit` SET `source_order_id` = NULL WHERE `source_order_id` = '';
UPDATE `member_acquisition_benefit` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_acquisition_benefit`
  MODIFY COLUMN `benefit_item_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `source_order_id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `member_acquisition_claim` SET `benefit_id` = NULL WHERE `benefit_id` = '';
UPDATE `member_acquisition_claim` SET `benefit_item_id` = NULL WHERE `benefit_item_id` = '';
UPDATE `member_acquisition_claim` SET `claim_order_id` = NULL WHERE `claim_order_id` = '';
UPDATE `member_acquisition_claim` SET `claimant_user_id` = NULL WHERE `claimant_user_id` = '';
UPDATE `member_acquisition_claim` SET `id` = NULL WHERE `id` = '';
UPDATE `member_acquisition_claim` SET `share_id` = NULL WHERE `share_id` = '';
UPDATE `member_acquisition_claim` SET `sharer_user_id` = NULL WHERE `sharer_user_id` = '';

ALTER TABLE `member_acquisition_claim`
  MODIFY COLUMN `benefit_id` bigint NOT NULL,
  MODIFY COLUMN `benefit_item_id` bigint NOT NULL,
  MODIFY COLUMN `claim_order_id` bigint DEFAULT NULL,
  MODIFY COLUMN `claimant_user_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `share_id` bigint NOT NULL,
  MODIFY COLUMN `sharer_user_id` bigint NOT NULL;

UPDATE `member_acquisition_share` SET `benefit_id` = NULL WHERE `benefit_id` = '';
UPDATE `member_acquisition_share` SET `id` = NULL WHERE `id` = '';
UPDATE `member_acquisition_share` SET `sharer_user_id` = NULL WHERE `sharer_user_id` = '';

ALTER TABLE `member_acquisition_share`
  MODIFY COLUMN `benefit_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `sharer_user_id` bigint NOT NULL;

UPDATE `member_balance_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_balance_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_balance_log` SET `sign_package_id` = NULL WHERE `sign_package_id` = '';
UPDATE `member_balance_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_balance_log`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `sign_package_id` bigint DEFAULT NULL COMMENT '签到包ID（日限按包统计）',
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `member_balance_transfer` SET `from_role_id` = NULL WHERE `from_role_id` = '';
UPDATE `member_balance_transfer` SET `from_user_id` = NULL WHERE `from_user_id` = '';
UPDATE `member_balance_transfer` SET `id` = NULL WHERE `id` = '';
UPDATE `member_balance_transfer` SET `to_role_id` = NULL WHERE `to_role_id` = '';
UPDATE `member_balance_transfer` SET `to_user_id` = NULL WHERE `to_user_id` = '';

ALTER TABLE `member_balance_transfer`
  MODIFY COLUMN `from_role_id` bigint DEFAULT NULL COMMENT '转出角色ID',
  MODIFY COLUMN `from_user_id` bigint NOT NULL COMMENT '转出用户ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `to_role_id` bigint DEFAULT NULL COMMENT '转入角色ID',
  MODIFY COLUMN `to_user_id` bigint NOT NULL COMMENT '转入用户ID';

UPDATE `member_deposit_bucket` SET `id` = NULL WHERE `id` = '';
UPDATE `member_deposit_bucket` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_deposit_bucket` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_deposit_bucket`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '押金商品ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `member_deposit_return` SET `id` = NULL WHERE `id` = '';
UPDATE `member_deposit_return` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_deposit_return` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_deposit_return`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '押金商品ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `member_first_order_sign` SET `id` = NULL WHERE `id` = '';
UPDATE `member_first_order_sign` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_first_order_sign` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_first_order_sign` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_first_order_sign`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `member_level` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `member_level`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `member_log_archive_meta` SET `last_id` = NULL WHERE `last_id` = '';

ALTER TABLE `member_log_archive_meta`
  MODIFY COLUMN `last_id` bigint DEFAULT NULL;

UPDATE `member_points_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_points_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_points_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_points_log`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `member_refund_fund_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_refund_fund_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_refund_fund_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_refund_fund_log`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `member_stats` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `member_stats`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `member_subsidy_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_subsidy_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_subsidy_log` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_subsidy_log` SET `refund_id` = NULL WHERE `refund_id` = '';
UPDATE `member_subsidy_log` SET `sign_package_id` = NULL WHERE `sign_package_id` = '';
UPDATE `member_subsidy_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_subsidy_log`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID（发券）',
  MODIFY COLUMN `refund_id` bigint DEFAULT NULL COMMENT '退款单ID（扣回幂等）',
  MODIFY COLUMN `sign_package_id` bigint DEFAULT NULL COMMENT '签到包ID（日限按包统计）',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `member_user_action_log` SET `biz_id` = NULL WHERE `biz_id` = '';
UPDATE `member_user_action_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_user_action_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_user_action_log`
  MODIFY COLUMN `biz_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `member_user_address` SET `city_id` = NULL WHERE `city_id` = '';
UPDATE `member_user_address` SET `district_id` = NULL WHERE `district_id` = '';
UPDATE `member_user_address` SET `id` = NULL WHERE `id` = '';
UPDATE `member_user_address` SET `province_id` = NULL WHERE `province_id` = '';
UPDATE `member_user_address` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_user_address`
  MODIFY COLUMN `city_id` bigint DEFAULT NULL COMMENT '市地区ID',
  MODIFY COLUMN `district_id` bigint DEFAULT NULL COMMENT '区地区ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `province_id` bigint DEFAULT NULL COMMENT '省地区ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `member_user_blacklist` SET `id` = NULL WHERE `id` = '';
UPDATE `member_user_blacklist` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_user_blacklist`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `member_user_cart` SET `id` = NULL WHERE `id` = '';
UPDATE `member_user_cart` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_user_cart` SET `sku_id` = NULL WHERE `sku_id` = '';
UPDATE `member_user_cart` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_user_cart`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID',
  MODIFY COLUMN `sku_id` bigint NOT NULL COMMENT 'SKU ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT 'C端用户ID';

UPDATE `member_user_ext` SET `bound_service_provider_id` = NULL WHERE `bound_service_provider_id` = '';
UPDATE `member_user_ext` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `member_user_ext`
  MODIFY COLUMN `bound_service_provider_id` bigint DEFAULT NULL COMMENT '绑定服务商',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键，同client_user.id';

UPDATE `member_voucher_log` SET `id` = NULL WHERE `id` = '';
UPDATE `member_voucher_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `member_voucher_log` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `member_voucher_log` SET `refund_id` = NULL WHERE `refund_id` = '';
UPDATE `member_voucher_log` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `member_voucher_log`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID（发券）',
  MODIFY COLUMN `refund_id` bigint DEFAULT NULL COMMENT '退款单ID（扣回幂等）',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '用户ID';

UPDATE `pay_client_method_switch` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `pay_client_method_switch`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `pay_merchant` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `pay_merchant`
  MODIFY COLUMN `ID` bigint NOT NULL;

UPDATE `pay_notify_record` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `pay_notify_record`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键';

UPDATE `pay_order_details` SET `ID` = NULL WHERE `ID` = '';
UPDATE `pay_order_details` SET `ORDER_ID` = NULL WHERE `ORDER_ID` = '';
UPDATE `pay_order_details` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';

ALTER TABLE `pay_order_details`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT 'id',
  MODIFY COLUMN `ORDER_ID` bigint DEFAULT NULL COMMENT '订单id',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '产品id';

UPDATE `pay_order_refund` SET `ID` = NULL WHERE `ID` = '';
UPDATE `pay_order_refund` SET `ORDER_ID` = NULL WHERE `ORDER_ID` = '';

ALTER TABLE `pay_order_refund`
  MODIFY COLUMN `ID` bigint NOT NULL,
  MODIFY COLUMN `ORDER_ID` bigint DEFAULT NULL COMMENT '订单id';

UPDATE `pay_order` SET `ID` = NULL WHERE `ID` = '';
UPDATE `pay_order` SET `PAY_MERCHANT_ID` = NULL WHERE `PAY_MERCHANT_ID` = '';
UPDATE `pay_order` SET `ROUTE_RULE_ID` = NULL WHERE `ROUTE_RULE_ID` = '';

ALTER TABLE `pay_order`
  MODIFY COLUMN `ID` bigint NOT NULL,
  MODIFY COLUMN `PAY_MERCHANT_ID` bigint DEFAULT NULL COMMENT '支付商户ID快照',
  MODIFY COLUMN `ROUTE_RULE_ID` bigint DEFAULT NULL COMMENT '路由规则ID快照';

UPDATE `pay_plugin_config` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `pay_plugin_config`
  MODIFY COLUMN `ID` bigint NOT NULL;

UPDATE `pay_quota_day` SET `ID` = NULL WHERE `ID` = '';
UPDATE `pay_quota_day` SET `SCOPE_ID` = NULL WHERE `SCOPE_ID` = '';

ALTER TABLE `pay_quota_day`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `SCOPE_ID` bigint NOT NULL COMMENT '规则或商户ID';

UPDATE `pay_route_merchant` SET `ID` = NULL WHERE `ID` = '';
UPDATE `pay_route_merchant` SET `MERCHANT_ID` = NULL WHERE `MERCHANT_ID` = '';
UPDATE `pay_route_merchant` SET `RULE_ID` = NULL WHERE `RULE_ID` = '';

ALTER TABLE `pay_route_merchant`
  MODIFY COLUMN `ID` bigint NOT NULL,
  MODIFY COLUMN `MERCHANT_ID` bigint NOT NULL,
  MODIFY COLUMN `RULE_ID` bigint NOT NULL;

UPDATE `pay_route_rule` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `pay_route_rule`
  MODIFY COLUMN `ID` bigint NOT NULL;

UPDATE `ql_mq_outbox` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `ql_mq_outbox`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `role_portal_notification_read` SET `id` = NULL WHERE `id` = '';
UPDATE `role_portal_notification_read` SET `notification_id` = NULL WHERE `notification_id` = '';
UPDATE `role_portal_notification_read` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `role_portal_notification_read`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `notification_id` bigint NOT NULL COMMENT '通知ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '阅读用户ID';

UPDATE `role_portal_notification` SET `id` = NULL WHERE `id` = '';
UPDATE `role_portal_notification` SET `target_role_id` = NULL WHERE `target_role_id` = '';
UPDATE `role_portal_notification` SET `target_user_id` = NULL WHERE `target_user_id` = '';

ALTER TABLE `role_portal_notification`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `target_role_id` bigint DEFAULT NULL COMMENT '目标角色ID',
  MODIFY COLUMN `target_user_id` bigint DEFAULT NULL COMMENT '目标用户ID';

UPDATE `shop_brand` SET `ID` = NULL WHERE `ID` = '';

ALTER TABLE `shop_brand`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键';

UPDATE `shop_config_message` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_config_message`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `shop_config_printer` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_config_printer`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `shop_config_region_population` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_config_region_population`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `shop_config_region` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_config_region` SET `parent_id` = NULL WHERE `parent_id` = '';

ALTER TABLE `shop_config_region`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `parent_id` bigint NOT NULL DEFAULT '0';

UPDATE `shop_config_return_address` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_config_return_address`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `shop_config_setting` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_config_setting`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `shop_diy_page` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_diy_page`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `shop_investment_box_stat` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_investment_box_stat` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `shop_investment_box_stat`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `shop_order_address` SET `city_id` = NULL WHERE `city_id` = '';
UPDATE `shop_order_address` SET `district_id` = NULL WHERE `district_id` = '';
UPDATE `shop_order_address` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_address` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_order_address` SET `province_id` = NULL WHERE `province_id` = '';

ALTER TABLE `shop_order_address`
  MODIFY COLUMN `city_id` bigint DEFAULT NULL COMMENT '市地区ID',
  MODIFY COLUMN `district_id` bigint DEFAULT NULL COMMENT '区地区ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID',
  MODIFY COLUMN `province_id` bigint DEFAULT NULL COMMENT '省地区ID';

UPDATE `shop_order_alloc_detail` SET `alloc_rule_id` = NULL WHERE `alloc_rule_id` = '';
UPDATE `shop_order_alloc_detail` SET `beneficiary_user_id` = NULL WHERE `beneficiary_user_id` = '';
UPDATE `shop_order_alloc_detail` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_alloc_detail` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_order_alloc_detail` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_order_alloc_detail`
  MODIFY COLUMN `alloc_rule_id` bigint DEFAULT NULL COMMENT '当时生效分配规则ID',
  MODIFY COLUMN `beneficiary_user_id` bigint DEFAULT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint DEFAULT NULL;

UPDATE `shop_order_batch_task` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_order_batch_task`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `shop_order_delivery` SET `express_id` = NULL WHERE `express_id` = '';
UPDATE `shop_order_delivery` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_delivery` SET `label_setting_id` = NULL WHERE `label_setting_id` = '';
UPDATE `shop_order_delivery` SET `order_id` = NULL WHERE `order_id` = '';

ALTER TABLE `shop_order_delivery`
  MODIFY COLUMN `express_id` bigint DEFAULT NULL COMMENT '快递公司ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `label_setting_id` bigint DEFAULT NULL COMMENT '电子面单配置ID',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID';

UPDATE `shop_order_log` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_log` SET `order_id` = NULL WHERE `order_id` = '';

ALTER TABLE `shop_order_log`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID';

UPDATE `shop_order_product_component` SET `bundle_product_id` = NULL WHERE `bundle_product_id` = '';
UPDATE `shop_order_product_component` SET `bundle_sku_id` = NULL WHERE `bundle_sku_id` = '';
UPDATE `shop_order_product_component` SET `component_product_id` = NULL WHERE `component_product_id` = '';
UPDATE `shop_order_product_component` SET `component_sku_id` = NULL WHERE `component_sku_id` = '';
UPDATE `shop_order_product_component` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_product_component` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_order_product_component` SET `order_product_id` = NULL WHERE `order_product_id` = '';

ALTER TABLE `shop_order_product_component`
  MODIFY COLUMN `bundle_product_id` bigint NOT NULL,
  MODIFY COLUMN `bundle_sku_id` bigint NOT NULL,
  MODIFY COLUMN `component_product_id` bigint NOT NULL,
  MODIFY COLUMN `component_sku_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `order_product_id` bigint NOT NULL;

UPDATE `shop_order_product` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_product` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_order_product` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `shop_order_product` SET `sku_id` = NULL WHERE `sku_id` = '';

ALTER TABLE `shop_order_product`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `sku_id` bigint DEFAULT NULL COMMENT 'SKU ID';

UPDATE `shop_order_refund` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order_refund` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_order_refund` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `shop_order_refund`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `order_id` bigint NOT NULL COMMENT '订单ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `shop_order` SET `coupon_id` = NULL WHERE `coupon_id` = '';
UPDATE `shop_order` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_order` SET `parent_order_id` = NULL WHERE `parent_order_id` = '';
UPDATE `shop_order` SET `points_product_id` = NULL WHERE `points_product_id` = '';
UPDATE `shop_order` SET `proxy_payer_id` = NULL WHERE `proxy_payer_id` = '';
UPDATE `shop_order` SET `station_id` = NULL WHERE `station_id` = '';
UPDATE `shop_order` SET `supplier_id` = NULL WHERE `supplier_id` = '';
UPDATE `shop_order` SET `user_id` = NULL WHERE `user_id` = '';
UPDATE `shop_order` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `shop_order`
  MODIFY COLUMN `coupon_id` bigint DEFAULT NULL COMMENT '优惠券ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `parent_order_id` bigint DEFAULT NULL COMMENT '转赠父订单ID',
  MODIFY COLUMN `points_product_id` bigint DEFAULT NULL COMMENT '积分兑换商品ID',
  MODIFY COLUMN `proxy_payer_id` bigint DEFAULT NULL COMMENT '代付人用户ID',
  MODIFY COLUMN `station_id` bigint DEFAULT NULL COMMENT '配送站ID',
  MODIFY COLUMN `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID',
  MODIFY COLUMN `user_id` bigint DEFAULT NULL COMMENT '买家ID',
  MODIFY COLUMN `warehouse_id` bigint DEFAULT NULL COMMENT '云仓目标仓储中心ID';

UPDATE `shop_physical_coupon_holding` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_physical_coupon_holding` SET `issuer_user_id` = NULL WHERE `issuer_user_id` = '';
UPDATE `shop_physical_coupon_holding` SET `source_order_id` = NULL WHERE `source_order_id` = '';
UPDATE `shop_physical_coupon_holding` SET `template_id` = NULL WHERE `template_id` = '';
UPDATE `shop_physical_coupon_holding` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `shop_physical_coupon_holding`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `issuer_user_id` bigint DEFAULT NULL COMMENT '原始发行人(代付人优先/买家)',
  MODIFY COLUMN `source_order_id` bigint DEFAULT NULL COMMENT '来源订单',
  MODIFY COLUMN `template_id` bigint NOT NULL COMMENT '券模板ID',
  MODIFY COLUMN `user_id` bigint NOT NULL COMMENT '持有人';

UPDATE `shop_physical_coupon_redeem` SET `holder_user_id` = NULL WHERE `holder_user_id` = '';
UPDATE `shop_physical_coupon_redeem` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_physical_coupon_redeem` SET `issuer_user_id` = NULL WHERE `issuer_user_id` = '';
UPDATE `shop_physical_coupon_redeem` SET `redeemer_role_id` = NULL WHERE `redeemer_role_id` = '';
UPDATE `shop_physical_coupon_redeem` SET `redeemer_user_id` = NULL WHERE `redeemer_user_id` = '';
UPDATE `shop_physical_coupon_redeem` SET `template_id` = NULL WHERE `template_id` = '';

ALTER TABLE `shop_physical_coupon_redeem`
  MODIFY COLUMN `holder_user_id` bigint NOT NULL COMMENT '领取/持券人',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `issuer_user_id` bigint DEFAULT NULL COMMENT '原始发行人',
  MODIFY COLUMN `redeemer_role_id` bigint DEFAULT NULL COMMENT '核销方角色账户对应 roleId',
  MODIFY COLUMN `redeemer_user_id` bigint NOT NULL COMMENT '核销人(盟主/服务商)',
  MODIFY COLUMN `template_id` bigint NOT NULL COMMENT '券模板ID';

UPDATE `shop_physical_coupon_template` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_physical_coupon_template` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_physical_coupon_template`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint DEFAULT NULL COMMENT '绑定套餐商品ID';

UPDATE `shop_physical_coupon_transfer_share` SET `accepted_user_id` = NULL WHERE `accepted_user_id` = '';
UPDATE `shop_physical_coupon_transfer_share` SET `from_user_id` = NULL WHERE `from_user_id` = '';
UPDATE `shop_physical_coupon_transfer_share` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_physical_coupon_transfer_share` SET `issuer_user_id` = NULL WHERE `issuer_user_id` = '';
UPDATE `shop_physical_coupon_transfer_share` SET `template_id` = NULL WHERE `template_id` = '';
UPDATE `shop_physical_coupon_transfer_share` SET `transfer_log_id` = NULL WHERE `transfer_log_id` = '';

ALTER TABLE `shop_physical_coupon_transfer_share`
  MODIFY COLUMN `accepted_user_id` bigint DEFAULT NULL,
  MODIFY COLUMN `from_user_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `issuer_user_id` bigint DEFAULT NULL,
  MODIFY COLUMN `template_id` bigint NOT NULL,
  MODIFY COLUMN `transfer_log_id` bigint DEFAULT NULL;

UPDATE `shop_physical_coupon_transfer` SET `from_user_id` = NULL WHERE `from_user_id` = '';
UPDATE `shop_physical_coupon_transfer` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_physical_coupon_transfer` SET `issuer_user_id` = NULL WHERE `issuer_user_id` = '';
UPDATE `shop_physical_coupon_transfer` SET `template_id` = NULL WHERE `template_id` = '';
UPDATE `shop_physical_coupon_transfer` SET `to_user_id` = NULL WHERE `to_user_id` = '';

ALTER TABLE `shop_physical_coupon_transfer`
  MODIFY COLUMN `from_user_id` bigint NOT NULL COMMENT '转出人',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `issuer_user_id` bigint DEFAULT NULL COMMENT '原始发行人快照',
  MODIFY COLUMN `template_id` bigint NOT NULL COMMENT '券模板ID',
  MODIFY COLUMN `to_user_id` bigint NOT NULL COMMENT '转入人';

UPDATE `shop_product_alloc_rule` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_alloc_rule` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_alloc_rule`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL;

UPDATE `shop_product_audit_log` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_audit_log` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_audit_log`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID';

UPDATE `shop_product_bundle_item` SET `bundle_product_id` = NULL WHERE `bundle_product_id` = '';
UPDATE `shop_product_bundle_item` SET `bundle_sku_id` = NULL WHERE `bundle_sku_id` = '';
UPDATE `shop_product_bundle_item` SET `component_product_id` = NULL WHERE `component_product_id` = '';
UPDATE `shop_product_bundle_item` SET `component_sku_id` = NULL WHERE `component_sku_id` = '';
UPDATE `shop_product_bundle_item` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `shop_product_bundle_item`
  MODIFY COLUMN `bundle_product_id` bigint NOT NULL,
  MODIFY COLUMN `bundle_sku_id` bigint NOT NULL,
  MODIFY COLUMN `component_product_id` bigint NOT NULL,
  MODIFY COLUMN `component_sku_id` bigint NOT NULL,
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `shop_product_category` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product_category` SET `PARENT_ID` = NULL WHERE `PARENT_ID` = '';

ALTER TABLE `shop_product_category`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `PARENT_ID` bigint DEFAULT '0' COMMENT '父级分类ID，0为顶级';

UPDATE `shop_product_comment` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product_comment` SET `ORDER_ID` = NULL WHERE `ORDER_ID` = '';
UPDATE `shop_product_comment` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';
UPDATE `shop_product_comment` SET `SKU_ID` = NULL WHERE `SKU_ID` = '';
UPDATE `shop_product_comment` SET `USER_ID` = NULL WHERE `USER_ID` = '';

ALTER TABLE `shop_product_comment`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `ORDER_ID` bigint DEFAULT NULL COMMENT '订单ID',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `SKU_ID` bigint DEFAULT NULL COMMENT '规格ID',
  MODIFY COLUMN `USER_ID` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `shop_product_first_sign_rule` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_first_sign_rule` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_first_sign_rule`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL;

UPDATE `shop_product_image` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_image` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_image`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID';

UPDATE `shop_product_param` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product_param` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';

ALTER TABLE `shop_product_param`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '商品ID';

UPDATE `shop_product_perf_step` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_perf_step` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_perf_step`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL;

UPDATE `shop_product_sku` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product_sku` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';

ALTER TABLE `shop_product_sku`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '商品ID';

UPDATE `shop_product_spec_rel` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_spec_rel` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `shop_product_spec_rel` SET `spec_id` = NULL WHERE `spec_id` = '';
UPDATE `shop_product_spec_rel` SET `spec_value_id` = NULL WHERE `spec_value_id` = '';

ALTER TABLE `shop_product_spec_rel`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID',
  MODIFY COLUMN `spec_id` bigint NOT NULL COMMENT '规格组ID',
  MODIFY COLUMN `spec_value_id` bigint NOT NULL COMMENT '规格值ID';

UPDATE `shop_product_spec_value` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_spec_value` SET `spec_id` = NULL WHERE `spec_id` = '';

ALTER TABLE `shop_product_spec_value`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `spec_id` bigint NOT NULL COMMENT '规格组ID';

UPDATE `shop_product_spec` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_product_spec` SET `product_id` = NULL WHERE `product_id` = '';

ALTER TABLE `shop_product_spec`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `product_id` bigint NOT NULL COMMENT '商品ID';

UPDATE `shop_product_store` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product_store` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';
UPDATE `shop_product_store` SET `STORE_ID` = NULL WHERE `STORE_ID` = '';

ALTER TABLE `shop_product_store`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `STORE_ID` bigint DEFAULT NULL COMMENT '门店ID';

UPDATE `shop_product` SET `BRAND_ID` = NULL WHERE `BRAND_ID` = '';
UPDATE `shop_product` SET `CATEGORY_ID` = NULL WHERE `CATEGORY_ID` = '';
UPDATE `shop_product` SET `default_alloc_rule_id` = NULL WHERE `default_alloc_rule_id` = '';
UPDATE `shop_product` SET `DEFAULT_SKU_ID` = NULL WHERE `DEFAULT_SKU_ID` = '';
UPDATE `shop_product` SET `first_alloc_rule_id` = NULL WHERE `first_alloc_rule_id` = '';
UPDATE `shop_product` SET `freight_template_id` = NULL WHERE `freight_template_id` = '';
UPDATE `shop_product` SET `grant_role_level_id` = NULL WHERE `grant_role_level_id` = '';
UPDATE `shop_product` SET `grant_role_type_id` = NULL WHERE `grant_role_type_id` = '';
UPDATE `shop_product` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_product` SET `perf_rule_id` = NULL WHERE `perf_rule_id` = '';
UPDATE `shop_product` SET `repurchase_alloc_rule_id` = NULL WHERE `repurchase_alloc_rule_id` = '';
UPDATE `shop_product` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `shop_product`
  MODIFY COLUMN `BRAND_ID` bigint DEFAULT NULL COMMENT '品牌',
  MODIFY COLUMN `CATEGORY_ID` bigint DEFAULT NULL COMMENT '分类ID',
  MODIFY COLUMN `default_alloc_rule_id` bigint DEFAULT NULL COMMENT '普通订单分配规则ID',
  MODIFY COLUMN `DEFAULT_SKU_ID` bigint DEFAULT NULL COMMENT '默认规格ID',
  MODIFY COLUMN `first_alloc_rule_id` bigint DEFAULT NULL COMMENT '首单体验分配规则ID',
  MODIFY COLUMN `freight_template_id` bigint DEFAULT NULL,
  MODIFY COLUMN `grant_role_level_id` bigint DEFAULT NULL COMMENT '购买后授予角色层级ID',
  MODIFY COLUMN `grant_role_type_id` bigint DEFAULT NULL COMMENT '购买后授予角色类型ID',
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `perf_rule_id` bigint DEFAULT NULL COMMENT '绑定购买业绩规则ID',
  MODIFY COLUMN `repurchase_alloc_rule_id` bigint DEFAULT NULL COMMENT '复购分配规则ID',
  MODIFY COLUMN `supplier_id` bigint DEFAULT NULL COMMENT '供应商ID';

UPDATE `shop_user_favorite` SET `ID` = NULL WHERE `ID` = '';
UPDATE `shop_user_favorite` SET `PRODUCT_ID` = NULL WHERE `PRODUCT_ID` = '';
UPDATE `shop_user_favorite` SET `USER_ID` = NULL WHERE `USER_ID` = '';

ALTER TABLE `shop_user_favorite`
  MODIFY COLUMN `ID` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `PRODUCT_ID` bigint DEFAULT NULL COMMENT '商品ID',
  MODIFY COLUMN `USER_ID` bigint DEFAULT NULL COMMENT '用户ID';

UPDATE `shop_user_product_first` SET `id` = NULL WHERE `id` = '';
UPDATE `shop_user_product_first` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `shop_user_product_first` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `shop_user_product_first` SET `user_id` = NULL WHERE `user_id` = '';

ALTER TABLE `shop_user_product_first`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `user_id` bigint NOT NULL;

UPDATE `store_partner_points_log` SET `id` = NULL WHERE `id` = '';
UPDATE `store_partner_points_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `store_partner_points_log` SET `partner_id` = NULL WHERE `partner_id` = '';

ALTER TABLE `store_partner_points_log`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '关联订单ID',
  MODIFY COLUMN `partner_id` bigint NOT NULL COMMENT '合作门店ID';

UPDATE `store_partner` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `store_partner`
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `supplier_account` SET `id` = NULL WHERE `id` = '';
UPDATE `supplier_account` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `supplier_account`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `supplier_id` bigint NOT NULL COMMENT '供应商ID';

UPDATE `supplier_admin` SET `id` = NULL WHERE `id` = '';
UPDATE `supplier_admin` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `supplier_admin`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `supplier_id` bigint NOT NULL COMMENT '所属供应商ID';

UPDATE `supplier_capital_log` SET `extract_id` = NULL WHERE `extract_id` = '';
UPDATE `supplier_capital_log` SET `id` = NULL WHERE `id` = '';
UPDATE `supplier_capital_log` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `supplier_capital_log` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `supplier_capital_log`
  MODIFY COLUMN `extract_id` bigint DEFAULT NULL COMMENT '提现单ID',
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL,
  MODIFY COLUMN `supplier_id` bigint NOT NULL;

UPDATE `supplier_category` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `supplier_category`
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键';

UPDATE `supplier_extract` SET `account_id` = NULL WHERE `account_id` = '';
UPDATE `supplier_extract` SET `id` = NULL WHERE `id` = '';
UPDATE `supplier_extract` SET `supplier_id` = NULL WHERE `supplier_id` = '';

ALTER TABLE `supplier_extract`
  MODIFY COLUMN `account_id` bigint DEFAULT NULL COMMENT '提现账户ID',
  MODIFY COLUMN `id` bigint NOT NULL COMMENT '主键',
  MODIFY COLUMN `supplier_id` bigint NOT NULL COMMENT '供应商ID';

UPDATE `supplier` SET `apply_user_id` = NULL WHERE `apply_user_id` = '';
UPDATE `supplier` SET `id` = NULL WHERE `id` = '';

ALTER TABLE `supplier`
  MODIFY COLUMN `apply_user_id` bigint DEFAULT NULL COMMENT 'C端申请人',
  MODIFY COLUMN `id` bigint NOT NULL;

UPDATE `warehouse_cloud_transfer` SET `id` = NULL WHERE `id` = '';
UPDATE `warehouse_cloud_transfer` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `warehouse_cloud_transfer` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `warehouse_cloud_transfer`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

UPDATE `warehouse_purchase_apply` SET `id` = NULL WHERE `id` = '';
UPDATE `warehouse_purchase_apply` SET `order_id` = NULL WHERE `order_id` = '';
UPDATE `warehouse_purchase_apply` SET `product_id` = NULL WHERE `product_id` = '';
UPDATE `warehouse_purchase_apply` SET `warehouse_id` = NULL WHERE `warehouse_id` = '';

ALTER TABLE `warehouse_purchase_apply`
  MODIFY COLUMN `id` bigint NOT NULL,
  MODIFY COLUMN `order_id` bigint DEFAULT NULL COMMENT '关联水采购订单ID',
  MODIFY COLUMN `product_id` bigint NOT NULL,
  MODIFY COLUMN `warehouse_id` bigint NOT NULL;

SET FOREIGN_KEY_CHECKS = 1;
