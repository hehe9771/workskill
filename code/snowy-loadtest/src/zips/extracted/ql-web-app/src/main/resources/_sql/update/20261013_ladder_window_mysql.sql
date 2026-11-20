-- 万桶方案：开始/结束时间，入账方式
ALTER TABLE biz_ladder_plan
  ADD COLUMN start_time datetime NULL COMMENT '方案开始时间',
  ADD COLUMN end_time datetime NULL COMMENT '方案结束时间',
  ADD COLUMN settle_cycle varchar(16) NULL COMMENT '入账方式 IMMEDIATE/DAILY/WEEKLY/MONTHLY/YEARLY';
