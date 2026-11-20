-- ============================================================
-- 商品首单签到规则槽位 + 补贴券账户/流水 + 发包快照列
-- 日期：2026-08-20
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260820_first_sign_rule_subsidy_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4 COLLATE utf8mb4_general_ci;

CREATE TABLE IF NOT EXISTS `shop_product_first_sign_rule` (
  `id` varchar(20) NOT NULL,
  `tenant_id` varchar(20) DEFAULT NULL,
  `product_id` varchar(20) NOT NULL,
  `experience_seq` int NOT NULL COMMENT '体验序号从1',
  `sign_times` int DEFAULT NULL,
  `subsidy_ratio` int DEFAULT NULL COMMENT '奖池比例%',
  `lottery_account` varchar(16) NOT NULL DEFAULT 'BALANCE' COMMENT 'BALANCE/SUBSIDY/COMMISSION',
  `fallback_account` varchar(16) DEFAULT NULL COMMENT '佣金时普通用户回退',
  `sort_code` int DEFAULT 0,
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
  `create_time` datetime DEFAULT NULL,
  `create_user` varchar(20) DEFAULT NULL,
  `update_time` datetime DEFAULT NULL,
  `update_user` varchar(20) DEFAULT NULL,
  PRIMARY KEY (`id`),
  KEY `idx_product_seq` (`product_id`,`experience_seq`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='商品首单签到规则槽位';

-- 已存在表对齐 shop_product 排序规则，避免迁移 JOIN 混用 collation
ALTER TABLE `shop_product_first_sign_rule` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

-- 若表已存在但缺普通索引（保存时先按 product_id 逻辑删再插入，不用含 delete_flag 的 UNIQUE）
SET @idx_exists := (
    SELECT COUNT(*) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'shop_product_first_sign_rule'
      AND INDEX_NAME = 'idx_product_seq'
);
SET @sql := IF(@idx_exists = 0,
    'ALTER TABLE `shop_product_first_sign_rule` ADD INDEX `idx_product_seq` (`product_id`, `experience_seq`)',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `member_subsidy_log` (
  `id` varchar(20) NOT NULL COMMENT '主键',
  `tenant_id` varchar(20) NOT NULL DEFAULT '-1' COMMENT '租户ID',
  `user_id` varchar(20) NOT NULL COMMENT '用户ID',
  `cid` int NOT NULL DEFAULT 0 COMMENT '用户编号',
  `scene` varchar(32) NOT NULL COMMENT '场景 LOTTERY_GRANT/ORDER_PAY/ORDER_REFUND',
  `amount` decimal(12,2) NOT NULL COMMENT '变动金额，入账正、支出负',
  `after_subsidy_balance` decimal(12,2) NOT NULL COMMENT '变动后补贴券余额',
  `description` varchar(256) DEFAULT NULL COMMENT '描述',
  `remark` varchar(512) DEFAULT NULL COMMENT '备注',
  `pay_method` varchar(32) DEFAULT NULL COMMENT 'PAY_METHOD',
  `order_id` varchar(20) DEFAULT NULL COMMENT '订单ID',
  `order_no` varchar(64) DEFAULT NULL COMMENT '订单号',
  `product_id` varchar(20) DEFAULT NULL COMMENT '商品ID（发券）',
  `refund_id` varchar(20) DEFAULT NULL COMMENT '退款单ID（扣回幂等）',
  `sign_package_id` varchar(20) DEFAULT NULL COMMENT '签到包ID（日限按包统计）',
  `delete_flag` varchar(32) DEFAULT 'NOT_DELETE' COMMENT '删除标志',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `create_user` varchar(20) DEFAULT NULL COMMENT '创建人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  `update_user` varchar(20) DEFAULT NULL COMMENT '更新人',
  PRIMARY KEY (`id`),
  KEY `idx_msl_user_ctime` (`user_id`,`create_time`,`id`),
  KEY `idx_msl_cid_ctime` (`cid`,`create_time`,`id`),
  KEY `idx_msl_tenant_user_del_ctime` (`tenant_id`,`user_id`,`delete_flag`,`create_time`,`id`),
  KEY `idx_msl_order` (`order_id`),
  KEY `idx_msl_refund` (`refund_id`),
  KEY `idx_msl_sign_package` (`sign_package_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员补贴券流水';

ALTER TABLE `member_subsidy_log` CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;
DELIMITER $$
CREATE PROCEDURE `ql_add_column_if_missing`(
    IN p_table VARCHAR(64),
    IN p_column VARCHAR(64),
    IN p_definition TEXT
)
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.COLUMNS
        WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = p_table AND COLUMN_NAME = p_column
    ) THEN
        SET @sql = CONCAT('ALTER TABLE `', p_table, '` ADD COLUMN `', p_column, '` ', p_definition);
        PREPARE stmt FROM @sql;
        EXECUTE stmt;
        DEALLOCATE PREPARE stmt;
    END IF;
END$$
DELIMITER ;

-- shop_product
CALL ql_add_column_if_missing('shop_product', 'first_sign_unified',
    "varchar(8) DEFAULT 'Y' COMMENT '是否统一签到规则 Y/N' AFTER `first_order_red_packet`");
CALL ql_add_column_if_missing('shop_product', 'allow_subsidy_deduct',
    "varchar(1) DEFAULT 'N' COMMENT '是否允许补贴券抵扣Y/N' AFTER `max_voucher_deduct_ratio`");
CALL ql_add_column_if_missing('shop_product', 'max_subsidy_deduct_ratio',
    "int DEFAULT 0 COMMENT '最大补贴券抵扣比例%(0-100)' AFTER `allow_subsidy_deduct`");

-- member_user_ext
CALL ql_add_column_if_missing('member_user_ext', 'subsidy_balance',
    "decimal(12,2) DEFAULT 0.00 COMMENT '补贴券余额' AFTER `voucher_balance`");

-- shop_order（与抵扣券 voucher_amount / voucher_qty 并列；AFTER 列因库版本可能缺失，动态挂靠）
SET @after_subsidy_amount := (
    SELECT CASE
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'voucher_qty') THEN 'voucher_qty'
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'voucher_amount') THEN 'voucher_amount'
        WHEN EXISTS (SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'coupon_amount') THEN 'coupon_amount'
        ELSE NULL
    END
);
SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'subsidy_amount');
SET @sql := IF(@col_exists = 0,
    CONCAT('ALTER TABLE `shop_order` ADD COLUMN `subsidy_amount` decimal(18,2) NOT NULL DEFAULT 0.00 COMMENT ''补贴券实扣人民币金额快照''',
           IF(@after_subsidy_amount IS NULL, '', CONCAT(' AFTER `', @after_subsidy_amount, '`'))),
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

SET @col_exists := (SELECT COUNT(*) FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'subsidy_qty');
SET @sql := IF(@col_exists = 0,
    'ALTER TABLE `shop_order` ADD COLUMN `subsidy_qty` decimal(24,8) NULL DEFAULT NULL COMMENT ''补贴券实扣数量快照'' AFTER `subsidy_amount`',
    'SELECT 1');
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- member_first_order_sign 发包快照
CALL ql_add_column_if_missing('member_first_order_sign', 'experience_seq',
    "int DEFAULT NULL COMMENT '本包对应第几次体验' AFTER `product_id`");
CALL ql_add_column_if_missing('member_first_order_sign', 'sign_times_snapshot',
    "int DEFAULT NULL COMMENT '规则签到次数快照' AFTER `granted_voucher`");
CALL ql_add_column_if_missing('member_first_order_sign', 'subsidy_ratio_snapshot',
    "int DEFAULT NULL COMMENT '补贴比例快照' AFTER `sign_times_snapshot`");
CALL ql_add_column_if_missing('member_first_order_sign', 'lottery_account',
    "varchar(16) DEFAULT NULL COMMENT '规则入账账户 BALANCE/SUBSIDY/COMMISSION' AFTER `subsidy_ratio_snapshot`");
CALL ql_add_column_if_missing('member_first_order_sign', 'fallback_account',
    "varchar(16) DEFAULT NULL COMMENT '规则回退账户' AFTER `lottery_account`");
CALL ql_add_column_if_missing('member_first_order_sign', 'actual_account',
    "varchar(16) DEFAULT NULL COMMENT '落地入账账户' AFTER `fallback_account`");
CALL ql_add_column_if_missing('member_first_order_sign', 'unit_pay_amount',
    "decimal(12,2) DEFAULT NULL COMMENT '该件实付' AFTER `actual_account`");
CALL ql_add_column_if_missing('member_first_order_sign', 'rule_source',
    "varchar(32) DEFAULT NULL COMMENT 'PRODUCT/GLOBAL_DEFAULT' AFTER `unit_pay_amount`");
CALL ql_add_column_if_missing('member_first_order_sign', 'identity_tag_snapshot',
    "varchar(32) DEFAULT NULL COMMENT '发包时买家身份' AFTER `rule_source`");
CALL ql_add_column_if_missing('member_first_order_sign', 'granted_subsidy',
    "decimal(12,2) DEFAULT 0.00 COMMENT '已发放补贴券' AFTER `identity_tag_snapshot`");
CALL ql_add_column_if_missing('member_first_order_sign', 'granted_commission',
    "decimal(12,2) DEFAULT 0.00 COMMENT '已发放佣金' AFTER `granted_subsidy`");

-- member_balance_log：日限按包统计
CALL ql_add_column_if_missing('member_balance_log', 'sign_package_id',
    "varchar(20) DEFAULT NULL COMMENT '签到包ID（日限按包统计）' AFTER `order_no`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

-- 已开启首单红包的商品：统一规则、插入 seq=1 槽位（余额入账、比例/次数沿用现网）
UPDATE `shop_product`
SET `first_sign_unified` = 'Y'
WHERE `first_order_red_packet` = 'Y'
  AND (`first_sign_unified` IS NULL OR `first_sign_unified` = '');

INSERT INTO `shop_product_first_sign_rule` (
  `id`, `tenant_id`, `product_id`, `experience_seq`, `sign_times`, `subsidy_ratio`,
  `lottery_account`, `fallback_account`, `sort_code`, `delete_flag`, `create_time`
)
SELECT
  CONCAT('F', RIGHT(p.`id`, 19)),
  IFNULL(p.`tenant_id`, '-1'),
  p.`id`,
  1,
  p.`sign_times`,
  p.`balance_ratio`,
  'BALANCE',
  NULL,
  0,
  'NOT_DELETE',
  NOW()
FROM `shop_product` p
WHERE p.`first_order_red_packet` = 'Y'
  AND IFNULL(p.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  AND NOT EXISTS (
    SELECT 1 FROM `shop_product_first_sign_rule` r
    WHERE r.`product_id` = p.`id`
      AND r.`experience_seq` = 1
      AND IFNULL(r.`delete_flag`, 'NOT_DELETE') = 'NOT_DELETE'
  );

-- 商品禁支付方式字典增加补贴券（与现有 PRODUCT_BAN / PAY_METHOD 一致）
SET @CU = '1543837863788879871';
INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068202000000000214', '-1', '2068121200000000200', '补贴券', 'SUBSIDY', 'orange', 'PayMtSb01', 'BIZ', 105,
       '{"group":"asset","rollup":"internal","provider":null,"pluginCode":null,"payPlatformCodes":["SUBSIDY"],"financeCountable":false,"enabled":true,"legacyAliases":["SUBSIDY"]}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE NOT EXISTS (
    SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = '2068121200000000200' AND `DICT_VALUE` = 'SUBSIDY'
);

-- PAY_SCENE：商品禁支付/订单筛选 allowedMethods 增加 SUBSIDY（紧挨 VOUCHER，幂等）
UPDATE `DEV_DICT`
SET `EXT_JSON` = REPLACE(`EXT_JSON`, '"VOUCHER"', '"VOUCHER","SUBSIDY"'),
    `UPDATE_TIME` = NOW(),
    `UPDATE_USER` = @CU
WHERE `PARENT_ID` = '2068121200000000100'
  AND `DICT_VALUE` IN ('PRODUCT_BAN', 'ORDER_FILTER')
  AND IFNULL(`DELETE_FLAG`, 'NOT_DELETE') = 'NOT_DELETE'
  AND `EXT_JSON` LIKE '%"VOUCHER"%'
  AND `EXT_JSON` NOT LIKE '%"SUBSIDY"%';
