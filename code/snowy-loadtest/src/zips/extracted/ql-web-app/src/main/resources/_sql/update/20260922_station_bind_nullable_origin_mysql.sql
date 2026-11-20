-- 未绑定仓储的配送站可以申请首次挂靠，原仓储为空，直接由目标仓储审核
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `delivery_station_warehouse_change`
    MODIFY COLUMN `original_warehouse_id` bigint NULL COMMENT '原仓储ID，首次绑定为空';
