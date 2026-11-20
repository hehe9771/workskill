-- ============================================================
-- Batch G: 体检抵用券账户 + 体检商品标记（实物券表留给 G3）
-- 日期：2026-07-23
-- Spec §7.3 / 待确认#3：独立 health_voucher_balance，仅复购可扣
--
-- 商品标记选择：shop_product.health_consume Y/N
--   - 无现成「体检」场景码/品类字段可复用；product_type 为 WATER/NON_WATER/SPECIAL，语义不符
--   - 独立 Y/N 开关与 first_order_red_packet / proxy_pay_lottery 风格一致，运营可按商品勾选
--
-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < this_file
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- helper: 列不存在则 ALTER（可重复执行）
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

-- 体检专用抵用券余额（与 voucher_balance 签到 7% 分账户）
CALL ql_add_column_if_missing('member_user_ext', 'health_voucher_balance',
    "decimal(12,2) DEFAULT 0.00 COMMENT '体检抵用券余额(仅复购可扣)' AFTER `voucher_balance`");

-- 体检消费商品标记：支付成功后非红包应付部分入 health_voucher_balance
CALL ql_add_column_if_missing('shop_product', 'health_consume',
    "varchar(1) DEFAULT 'N' COMMENT '体检消费Y/N：非红包应付入体检抵用券' AFTER `first_order_red_packet`");

DROP PROCEDURE IF EXISTS `ql_add_column_if_missing`;

-- G3 实物券模板/持仓/转赠/核销表：见 20260723_physical_coupon_domain_mysql.sql
