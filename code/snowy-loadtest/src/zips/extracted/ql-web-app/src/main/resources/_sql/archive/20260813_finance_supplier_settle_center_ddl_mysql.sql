-- ============================================================
-- 供应商结算财务管理：T+N 账期结算 + 结算中心
-- 1) finance_order_settled 加结算状态/计划结算日/实际结算时间
-- 2) 新增 finance_order_settled_item 供应商拆分明细表
-- 3) 新增 finance_settle_batch 结算批次表
-- 4) supplier 加 settle_days 账期天数
-- ============================================================
SET NAMES utf8mb4;

-- ---------- 1. finance_order_settled 加列（幂等） ----------
SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_order_settled'
      AND COLUMN_NAME = 'settle_status'
);
SET @ddl := IF(@col_exists = 0,
'ALTER TABLE `finance_order_settled` ADD COLUMN `settle_status` varchar(20) NOT NULL DEFAULT ''SETTLED'' COMMENT ''结算状态 PENDING待结算/SETTLED已结算/REFUNDED已冲销(预留)'' AFTER `agent_money`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_order_settled'
      AND COLUMN_NAME = 'settle_at'
);
SET @ddl := IF(@col_exists = 0,
'ALTER TABLE `finance_order_settled` ADD COLUMN `settle_at` datetime NULL COMMENT ''计划结算时间(确认收货+N天账期)'' AFTER `settle_status`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_order_settled'
      AND COLUMN_NAME = 'settle_time'
);
SET @ddl := IF(@col_exists = 0,
'ALTER TABLE `finance_order_settled` ADD COLUMN `settle_time` datetime NULL COMMENT ''实际结算时间'' AFTER `settle_at`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- 2. 供应商拆分明细表 ----------
CREATE TABLE IF NOT EXISTS `finance_order_settled_item` (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `tenant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `settled_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '结算快照ID',
  `order_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '订单ID',
  `supplier_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '供应商ID',
  `amount` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '供应商应结金额',
  `delete_flag` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime NULL DEFAULT NULL,
  `create_user` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `update_user` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_settled_item_settled`(`settled_id`) USING BTREE,
  INDEX `idx_settled_item_order`(`order_id`) USING BTREE,
  INDEX `idx_settled_item_supplier`(`supplier_id`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '订单结算供应商拆分明细' ROW_FORMAT = DYNAMIC;

-- ---------- 3. 结算批次表 ----------
CREATE TABLE IF NOT EXISTS `finance_settle_batch` (
  `id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL,
  `tenant_id` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `batch_no` varchar(64) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '批次号',
  `settle_date` datetime NULL DEFAULT NULL COMMENT '结算日期',
  `order_count` int NULL DEFAULT 0 COMMENT '结算订单数',
  `supplier_count` int NULL DEFAULT 0 COMMENT '涉及供应商数',
  `supplier_money` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '供应商应结总额',
  `sys_money` decimal(12, 2) NULL DEFAULT 0.00 COMMENT '平台应结总额',
  `remark` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '备注',
  `delete_flag` varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'NOT_DELETE',
  `create_time` datetime NULL DEFAULT NULL,
  `create_user` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  `update_time` datetime NULL DEFAULT NULL,
  `update_user` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_settle_batch_date`(`settle_date`) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '供应商结算批次' ROW_FORMAT = DYNAMIC;

-- ---------- 4. supplier 加 settle_days 账期天数（幂等） ----------
SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'supplier'
      AND COLUMN_NAME = 'settle_days'
);
SET @ddl := IF(@col_exists = 0,
'ALTER TABLE `supplier` ADD COLUMN `settle_days` int NULL COMMENT ''结算账期天数(为空走全局配置)'' AFTER `settle_mode`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- ---------- 4.1 finance_settle_batch.settle_date 改 datetime（幂等，显示到具体时间） ----------
SET @col_type := (
    SELECT COLUMN_TYPE FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'finance_settle_batch'
      AND COLUMN_NAME = 'settle_date'
);
SET @ddl := IF(@col_type = 'date',
'ALTER TABLE `finance_settle_batch` MODIFY COLUMN `settle_date` datetime NULL DEFAULT NULL COMMENT ''结算日期''',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- 存量批次回填结算时间（date 截断为 00:00:00 的历史数据用创建时间补全）
UPDATE `finance_settle_batch`
SET `settle_date` = `create_time`
WHERE `settle_date` IS NOT NULL
  AND TIME(`settle_date`) = '00:00:00'
  AND `create_time` IS NOT NULL;

-- ---------- 5. 存量迁移 ----------
-- 存量结算快照均为确认收货即结算的历史数据，视为已结算且已生效
UPDATE `finance_order_settled`
SET `settle_status` = 'SETTLED',
    `settle_at` = COALESCE(`settle_at`, `create_time`),
    `settle_time` = COALESCE(`settle_time`, `create_time`)
WHERE `settle_status` IS NULL OR `settle_status` = '';
