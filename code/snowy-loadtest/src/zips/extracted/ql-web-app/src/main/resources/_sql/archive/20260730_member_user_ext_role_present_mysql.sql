-- 会员扩展：加速 beneficiaryCode 按 role_codes_json 筛选，避免全表 LIKE 超时
-- 本地/目标库若已手工加过列与索引，重复执行会报 Duplicate，可忽略

ALTER TABLE `member_user_ext`
    ADD COLUMN `role_codes_present` TINYINT
        GENERATED ALWAYS AS (
            IF(`role_codes_json` IS NOT NULL AND `role_codes_json` <> '' AND `role_codes_json` <> '[]', 1, 0)
        ) STORED COMMENT '是否有业务角色JSON',
    ADD INDEX `idx_member_ext_role_present` (`role_codes_present`);
