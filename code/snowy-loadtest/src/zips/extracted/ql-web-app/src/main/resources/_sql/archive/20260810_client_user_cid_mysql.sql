-- C端用户对外编号 CID（后台查询用；主键 ID 仍为雪花）
-- 1) 加可空列
ALTER TABLE `CLIENT_USER`
    ADD COLUMN `CID` int NULL COMMENT '用户编号' AFTER `ID`;

-- 2) 存量回填：按注册时间升序从 1 起分配
SET @cid_seq := 0;
UPDATE `CLIENT_USER` cu
    INNER JOIN (
        SELECT `ID`, (@cid_seq := @cid_seq + 1) AS `NEW_CID`
        FROM `CLIENT_USER`, (SELECT @cid_seq := 0) AS _init
        WHERE `CID` IS NULL
        ORDER BY `CREATE_TIME` ASC, `ID` ASC
    ) AS seq ON cu.`ID` = seq.`ID`
SET cu.`CID` = seq.`NEW_CID`;

-- 3) 非空 + 唯一索引
ALTER TABLE `CLIENT_USER`
    MODIFY COLUMN `CID` int NOT NULL COMMENT '用户编号',
    ADD UNIQUE INDEX `uk_client_user_cid` (`CID`);
