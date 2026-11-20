-- 彻底删除会员等级功能
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- 1) 删表
DROP TABLE IF EXISTS `member_grade`;

-- 2) 删会员扩展表 grade_id 列（幂等）
SET @db := DATABASE();
SET @sql := (
  SELECT IF(
    EXISTS(SELECT 1 FROM information_schema.COLUMNS WHERE TABLE_SCHEMA=@db AND TABLE_NAME='member_user_ext' AND COLUMN_NAME='grade_id'),
    'ALTER TABLE `member_user_ext` DROP COLUMN `grade_id`',
    'SELECT 1'
  )
);
PREPARE stmt FROM @sql; EXECUTE stmt; DEALLOCATE PREPARE stmt;

-- 3) 删菜单授权与资源
DELETE FROM `SYS_RELATION`
WHERE `TARGET_ID` IN ('2067090100000000004')
   OR `TARGET_ID` LIKE '/member/grade%'
   OR `OBJECT_ID` LIKE '/member/grade%'
   OR `TARGET_ID` = '/member/user/changeGrade'
   OR `OBJECT_ID` = '/member/user/changeGrade';

DELETE FROM `SYS_RESOURCE`
WHERE `ID` = '2067090100000000004'
   OR `PARENT_ID` = '2067090100000000004'
   OR `PATH` LIKE '/member/grade%'
   OR `COMPONENT` LIKE 'member/grade%'
   OR `CODE` LIKE 'MemGrade%'
   OR `NAME` = 'memberGrade'
   OR `CODE` = 'memberUserChangeGrade'
   OR `TITLE` = '变更会员等级';
