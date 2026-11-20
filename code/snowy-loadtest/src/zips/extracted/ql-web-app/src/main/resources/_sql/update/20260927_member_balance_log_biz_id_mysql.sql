ALTER TABLE `member_balance_log`
  ADD COLUMN `biz_id` varchar(64) NULL COMMENT '业务幂等键' AFTER `order_no`,
  ADD UNIQUE INDEX `uk_member_balance_log_scene_biz` (`scene`, `biz_id`);
