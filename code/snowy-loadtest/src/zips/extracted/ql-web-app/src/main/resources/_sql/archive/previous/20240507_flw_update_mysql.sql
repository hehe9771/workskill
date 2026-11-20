-- ----------------------------
-- 2024.05.07，升级3.0更新act新增的内容，ACT_RU_TASK表新增LAST_UPDATED_，因为camunda7.20.0升级增加了这一字段
-- ----------------------------
ALTER TABLE `ACT_RU_TASK`
ADD COLUMN `LAST_UPDATED_` datetime(0) NULL DEFAULT NULL AFTER `CREATE_TIME_`;