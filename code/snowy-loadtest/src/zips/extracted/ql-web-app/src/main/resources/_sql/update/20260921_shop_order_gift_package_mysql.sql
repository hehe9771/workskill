-- 转增套餐
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @db = DATABASE();

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_product' AND COLUMN_NAME = 'is_gift_package'),
    'SELECT 1',
    'ALTER TABLE `shop_product` ADD COLUMN `is_gift_package` varchar(1) NOT NULL DEFAULT ''N'' COMMENT ''转增套餐 Y/N'' AFTER `product_form`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'is_gift_package'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `is_gift_package` varchar(1) NOT NULL DEFAULT ''N'' COMMENT ''转增套餐快照 Y/N'' AFTER `parent_order_id`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'gift_from_user_id'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `gift_from_user_id` bigint DEFAULT NULL COMMENT ''转增转出人'' AFTER `is_gift_package`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND COLUMN_NAME = 'gift_time'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD COLUMN `gift_time` datetime DEFAULT NULL COMMENT ''转增时间'' AFTER `gift_from_user_id`'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    EXISTS(SELECT 1 FROM information_schema.STATISTICS WHERE TABLE_SCHEMA = @db AND TABLE_NAME = 'shop_order' AND INDEX_NAME = 'idx_shop_order_gift_from'),
    'SELECT 1',
    'ALTER TABLE `shop_order` ADD KEY `idx_shop_order_gift_from` (`gift_from_user_id`, `gift_time`)'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS `shop_order_gift_log` (
    `id` bigint NOT NULL COMMENT '主键',
    `tenant_id` varchar(20) DEFAULT NULL,
    `order_id` bigint NOT NULL COMMENT '订单ID',
    `order_no` varchar(64) NOT NULL COMMENT '订单号快照',
    `product_id` bigint DEFAULT NULL COMMENT '第一行商品',
    `product_name` varchar(200) DEFAULT NULL COMMENT '商品名快照',
    `from_user_id` bigint NOT NULL COMMENT '转出人',
    `from_user_name` varchar(128) DEFAULT NULL COMMENT '转出人昵称快照',
    `to_user_id` bigint NOT NULL COMMENT '接收人',
    `to_user_name` varchar(128) DEFAULT NULL COMMENT '接收人昵称快照',
    `remain_sign_times` int DEFAULT NULL COMMENT '转增时剩余签到次数',
    `remain_pool_amount` decimal(12,2) DEFAULT NULL COMMENT '转增时剩余奖池',
    `delete_flag` varchar(32) DEFAULT 'NOT_DELETE',
    `create_time` datetime DEFAULT NULL,
    `create_user` varchar(20) DEFAULT NULL,
    `update_time` datetime DEFAULT NULL,
    `update_user` varchar(20) DEFAULT NULL,
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_gift_log_order` (`order_id`),
    KEY `idx_gift_log_from_time` (`from_user_id`, `create_time`),
    KEY `idx_gift_log_to_time` (`to_user_id`, `create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='订单转增流水';
