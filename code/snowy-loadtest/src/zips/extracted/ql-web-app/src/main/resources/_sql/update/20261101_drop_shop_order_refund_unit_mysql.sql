-- 退役按件退款。体验单拆成独立订单后每单只有 1 件，按件退等于整单退，这套没有用处了。
-- 发布前测试订单会清空，表里不留数据。

DROP TABLE IF EXISTS `shop_order_refund_unit`;

-- shop_order_refund.refund_quantity 是按件退的标记位，没有代码再读写它
SET @col := (SELECT COUNT(*) FROM information_schema.COLUMNS
             WHERE TABLE_SCHEMA = DATABASE()
               AND TABLE_NAME = 'shop_order_refund'
               AND COLUMN_NAME = 'refund_quantity');
SET @ddl := IF(@col > 0,
               'ALTER TABLE `shop_order_refund` DROP COLUMN `refund_quantity`',
               'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
