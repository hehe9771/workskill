-- ============================================================
-- 分配角色：是否参与平级奖励
-- 日期：2026-07-13
-- mysql --default-character-set=utf8mb4 ql-cloud-ent < 20260713_peer_reward_beneficiary_mysql.sql
-- ============================================================
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

ALTER TABLE `biz_allocation_beneficiary`
    ADD COLUMN `peer_reward` char(1) DEFAULT 'N' COMMENT '是否参与平级奖励 Y/N' AFTER `enabled`;

UPDATE `biz_allocation_beneficiary`
SET `peer_reward` = 'N'
WHERE `peer_reward` IS NULL OR `peer_reward` = '';
