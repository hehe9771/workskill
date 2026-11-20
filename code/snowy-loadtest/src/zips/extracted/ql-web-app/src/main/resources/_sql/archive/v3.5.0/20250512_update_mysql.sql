-- ----------------------------
-- 更新几个code为空的菜单
-- ----------------------------
UPDATE `SYS_RESOURCE` SET CODE = 'noten' WHERE NAME = 'gaodeMap';
UPDATE `SYS_RESOURCE` SET CODE = 'noten' WHERE NAME = 'baiduMap';
UPDATE `SYS_RESOURCE` SET CODE = 'vY0Qc3fkcR' WHERE NAME = 'bizIndex';

-- ----------------------------
-- 更新几个code为空的移动端菜单，增加资源
-- ----------------------------
UPDATE `MOBILE_RESOURCE` SET CODE = 'UJ3Iwy3jsW' WHERE TITLE = '机构管理';
UPDATE `MOBILE_RESOURCE` SET CODE = 'sjIY9oGYir' WHERE TITLE = '岗位管理';
UPDATE `MOBILE_RESOURCE` SET CODE = '2ppITl9dMw' WHERE TITLE = '人员管理';
UPDATE `MOBILE_RESOURCE` SET CODE = 'mFVJNzE7gx' WHERE TITLE = '更多';

-- ----------------------------
-- 工作流路由模式情况，增加资源
-- ----------------------------
INSERT INTO `SYS_RESOURCE` VALUES ('1899802384282222593', '-1', '1548901111999773985', '发起流程', 'startProcessContent', 'tS0TbOp9l4', 'MENU', '1548901111999773976', 'MENU', '/flw/newTask/startProcess', 'flw/task/newTask/startProcessContent', 'field-string-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('1899891982832263169', '-1', '1548901111999773992', '已发详情', 'myApplyDetailContent', '8nIs18gx3B', 'MENU', '1548901111999773976', 'MENU', '/flw/myApply/detail', 'flw/task/myApply/myApplyDetailContent', 'exception-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('1901700285245743106', '-1', '1548901111999773993', '待办详情', 'todoProcessContent', 'XqHcxyY3kF', 'MENU', '1548901111999773976', 'MENU', '/flw/todoTask/todoProcess', 'flw/task/todoTask/todoProcessContent', 'edit-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('1901701904960118785', '-1', '1548901111999773994', '已办详情', 'doneDetailContent', 'P6SkIizfNN', 'MENU', '1548901111999773976', 'MENU', '/flw/doneTask/detail', 'flw/task/doneTask/doneDetailContent', 'align-left-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('1901702221982392321', '-1', '1548901111999773995', '抄送详情', 'copyDetailContent', '41bBvTvyMI', 'MENU', '1548901111999773976', 'MENU', '/flw/copyTask/detail', 'flw/task/copyTask/copyDetailContent', 'align-left-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RESOURCE` VALUES ('1901719148779855874', '-1', '1548901111999773982', '流程详情', 'processDetailContent', 'oVviZ7FYHu', 'MENU', '1548901111999773976', 'MENU', '/flw/processMonitor/detail', 'flw/process/processDetailContent', 'align-left-outlined', NULL, 'FALSE', 1, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 工作流路由模式情况，增加对应授权
-- ----------------------------
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869518', '-1', '1570687866138206208', '1899802384282222593', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1899802384282222593\",\"buttonInfo\":[]}');
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869519', '-1', '1570687866138206208', '1899891982832263169', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1899891982832263169\",\"buttonInfo\":[]}');
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869520', '-1', '1570687866138206208', '1901700285245743106', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1901700285245743106\",\"buttonInfo\":[]}');
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869521', '-1', '1570687866138206208', '1901701904960118785', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1901701904960118785\",\"buttonInfo\":[]}');
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869522', '-1', '1570687866138206208', '1901702221982392321', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1901702221982392321\",\"buttonInfo\":[]}');
INSERT INTO `SYS_RELATION` VALUES ('1901719286910869523', '-1', '1570687866138206208', '1901719148779855874', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1901719148779855874\",\"buttonInfo\":[]}');

-- ----------------------------
-- 新增消息推送表，支持钉钉飞书和企业微信
-- ----------------------------
CREATE TABLE `DEV_PUSH` (
    `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
    `ENGINE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '消息引擎',
    `TYPE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '消息类别',
    `TITLE` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '消息标题',
    `CONTENT` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '消息内容',
    `RECEIPT_INFO` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '回执信息',
    `EXT_JSON` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '扩展信息',
    `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
    `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
    `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
    `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
    `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
    PRIMARY KEY (`ID`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci ROW_FORMAT=DYNAMIC COMMENT='消息推送';

-- ----------------------------
-- 增加默认消息推送引擎配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755202', '-1', 'QL_SYS_DEFAULT_PUSH_ENGINE', 'DINGTALK', 'SYS_BASE', '默认消息推送引擎', 85, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加消息推送引擎内容项配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755208', '-1', 'QL_PUSH_DINGTALK_SIGN', '钉钉消息推送签名', 'PUSH_DINGTALK', '钉钉消息推送签名', 91, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755209', '-1', 'QL_PUSH_DINGTALK_TOKEN_ID', '钉钉消息推送TOKENID', 'PUSH_DINGTALK', '钉钉消息推送TOKENID', 92, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755210', '-1', 'QL_PUSH_FEISHU_TOKEN_ID', '飞书消息推送TOKENID', 'PUSH_FEISHU', '飞书消息推送TOKENID', 93, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755211', '-1', 'QL_PUSH_WORKWECHAT_TOKEN_ID', '企业微信消息推送TOKENID', 'PUSH_WORKWECHAT', '企业微信消息推送TOKENID', 94, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加消息推送菜单和授权
-- ----------------------------
INSERT INTO `SYS_RESOURCE` VALUES ('1548901111999771927', '-1', '1548901111999771626', '消息推送', 'devPush', 'ECKjtnzE9A', 'MENU', '1548901111999770525', 'MENU', '/dev/push/index', 'dev/push/index', 'appstore-outlined', NULL, NULL, 16, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RELATION` VALUES ('1909233948956041233', '-1', '1570687866138206208', '1548901111999771927', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1548901111999771927\",\"buttonInfo\":[]}');

-- ----------------------------
-- 阿里云短信去除endpoint配置，腾讯云短信去除regionId配置
-- ----------------------------
DELETE FROM `DEV_CONFIG` WHERE CONFIG_KEY = 'QL_SMS_ALIYUN_END_POINT';
DELETE FROM `DEV_CONFIG` WHERE CONFIG_KEY = 'QL_SMS_TENCENT_REGION_ID';

-- ----------------------------
-- 增加默认短信发送引擎配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755203', '-1', 'QL_SYS_DEFAULT_SMS_ENGINE', 'XIAONUO', 'SYS_BASE', '默认短信发送引擎', 86, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 阿里云邮件去除regionId配置，改为默认发送账号，腾讯云邮件去除regionId配置，改为默认发送账号
-- ----------------------------
UPDATE `DEV_CONFIG` SET CONFIG_KEY = 'QL_EMAIL_ALIYUN_FROM', CONFIG_VALUE = '默认发送账号', REMARK='默认发送账号' WHERE CONFIG_KEY = 'QL_EMAIL_ALIYUN_REGION_ID';
UPDATE `DEV_CONFIG` SET CONFIG_KEY = 'QL_EMAIL_TENCENT_FROM', CONFIG_VALUE = '默认发送账号', REMARK='默认发送账号' WHERE CONFIG_KEY = 'QL_EMAIL_TENCENT_REGION_ID';

-- ----------------------------
-- 增加默认邮件发送引擎配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755204', '-1', 'QL_SYS_DEFAULT_EMAIL_ENGINE', 'LOCAL', 'SYS_BASE', '默认邮件发送引擎', 87, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加邮件通知模板内容配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755212', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_B', '{\"subject\":\"注册账号成功提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的账号注册成功，感谢您加入{sysName}。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端注册账号成功邮件消息模板内容', 95, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755213', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_B', '{\"subject\":\"登录系统验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在登录系统, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端登录系统验证码邮件消息模板内容', 96, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755214', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_B', '{\"subject\":\"修改密码验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在修改密码, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端修改密码验证码邮件消息模板内容', 97, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755215', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_B', '{\"subject\":\"重置密码验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在重置密码, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端重置密码验证码邮件消息模板内容', 98, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755216', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_B', '{\"subject\":\"重置密码成功提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的密码已经重置，重置后的密码为：<font style=\\\"color: #1677FF\\\">{userNewPassword}</font>，如非本人操作请立即修账户密码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端重置密码成功邮件消息模板内容', 99, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755217', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_B', '{\"subject\":\"密码即将到期提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的密码即将过期，请尽快修改密码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端密码即将到期邮件消息模板内容', 100, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755218', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_BINDING_EMAIL_FOR_B', '{\"subject\":\"绑定邮箱验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在绑定邮箱, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端绑定邮箱验证码邮件消息模板内容', 101, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755219', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_BINDING_EMAIL_FOR_B', '{\"subject\":\"修改绑定邮箱验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在修改绑定邮箱, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_B', 'B端修改绑定邮箱验证码邮件消息模板内容', 102, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755220', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C', '{\"subject\":\"注册账号成功提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的账号注册成功，感谢您加入{sysName}。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端注册账号成功邮件消息模板内容', 103, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755221', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_LOGIN_FOR_C', '{\"subject\":\"登录系统验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在登录系统, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端登录系统验证码邮件消息模板内容', 104, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755222', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C', '{\"subject\":\"修改密码验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在修改密码, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端修改密码验证码邮件消息模板内容', 105, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755223', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C', '{\"subject\":\"重置密码验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在重置密码, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端重置密码验证码邮件消息模板内容', 106, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755224', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C', '{\"subject\":\"重置密码成功提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的密码已经重置，重置后的密码为：<font style=\\\"color: #1677FF\\\">{userNewPassword}</font>，如非本人操作请立即修账户密码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端重置密码成功邮件消息模板内容', 107, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755225', '-1', 'QL_EMAIL_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C', '{\"subject\":\"密码即将到期提醒\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您的密码即将过期，请尽快修改密码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端密码即将到期邮件消息模板内容', 108, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755226', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_BINDING_EMAIL_FOR_C', '{\"subject\":\"绑定邮箱验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在绑定邮箱, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端绑定邮箱验证码邮件消息模板内容', 109, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755227', '-1', 'QL_EMAIL_TEMPLATE_VALID_CODE_UPDATE_BINDING_EMAIL_FOR_C', '{\"subject\":\"修改绑定邮箱验证码\",\"content\":\"<div style=\\\"padding: 35px;\\\">\\n    <table cellpadding=\\\"0\\\" align=\\\"center\\\"\\n           style=\\\"width: 600px; margin: 0 auto; text-align: left; position: relative; border-radius: 5px;font-size: 18px; font-family:-apple-system, BlinkMacSystemFont, \'Segoe UI\', Roboto, \'Helvetica Neue\', Arial, \'Noto Sans\', sans-serif, \'Apple Color Emoji\', \'Segoe UI Emoji\', \'Segoe UI Symbol\', \'Noto Color Emoji\'; line-height: 1.5; box-shadow: rgb(153, 153, 153) 0 0 5px; border-collapse: collapse; background: #fff initial initial initial initial;\\\">\\n        <tbody>\\n        <tr>\\n            <th valign=\\\"middle\\\"\\n                style=\\\"height: 25px; line-height: 25px; padding: 15px 35px; border-bottom-width: 1px; border-bottom-style: solid; border-bottom-color: rgba(18, 24, 37, 0.87); background-color: #1677FF; border-radius: 5px 5px 0 0;\\\">\\n                <font size=\\\"5\\\" style=\\\"color: rgb(255, 255, 255); \\\">{sysName}</font>\\n            </th>\\n        </tr>\\n        <tr>\\n            <td>\\n                <div style=\\\"padding:25px 35px 40px; background-color:#fff;\\\">\\n                    <h2 style=\\\"margin: 5px 0; \\\">\\n                        <font color=\\\"#333333\\\" style=\\\"line-height: 20px; \\\">\\n                            <font style=\\\"line-height: 22px; \\\" size=\\\"4\\\">亲爱的用户：{userEmail}</font>\\n                        </font>\\n                    </h2>\\n                    <p>您正在修改绑定邮箱, 您的验证码为：<font style=\\\"color: #1677FF\\\">{validCode}</font>，该验证码{validTime}分钟内有效，请尽快验证并保管好验证码。</p>\\n                    <p align=\\\"right\\\">{sysName}</p>\\n                    <p align=\\\"right\\\">{sysNowTime}</p>\\n                </div>\\n            </td>\\n        </tr>\\n        </tbody>\\n    </table>\\n</div>\"}', 'EMAIL_TEMPLATE_FOR_C', 'C端修改绑定邮箱验证码邮件消息模板内容', 110, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加短信通知模板编码配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755228', '-1', 'QL_SMS_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_B', '{\"code\":\"\",\"content\":\"您的账号注册成功，感谢您加入${sysName}。\"}', 'SMS_TEMPLATE_FOR_B', 'B端注册账号成功短信消息模板编码', 111, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755229', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_B', '{\"code\":\"\",\"content\":\"您正在登录系统, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端登录系统验证码短信消息模板编码', 112, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755230', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_B', '{\"code\":\"\",\"content\":\"您正在修改密码, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端修改密码验证码短信消息模板编码', 113, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755231', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_B', '{\"code\":\"\",\"content\":\"您正在重置密码, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端重置密码验证码短信消息模板编码', 114, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755232', '-1', 'QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_B', '{\"code\":\"\",\"content\":\"您的密码已经重置，重置后的密码为：${userNewPassword}，如非本人操作请立即修账户密码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端重置密码成功短信消息模板编码', 115, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755233', '-1', 'QL_SMS_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_B', '{\"code\":\"\",\"content\":\"您的密码即将过期，请尽快修改密码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端密码即将到期短信消息模板编码', 116, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755234', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_BINDING_PHONE_FOR_B', '{\"code\":\"\",\"content\":\"您正在绑定手机, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端绑定手机验证码短信消息模板编码', 117, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755235', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_UPDATE_BINDING_PHONE_FOR_B', '{\"code\":\"\",\"content\":\"您正在修改绑定手机, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_B', 'B端修改绑定手机验证码短信消息模板编码', 118, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755236', '-1', 'QL_SMS_TEMPLATE_NOTICE_REGISTER_SUCCESS_FOR_C', '{\"code\":\"\",\"content\":\"您的账号注册成功，感谢您加入${sysName}。\"}', 'SMS_TEMPLATE_FOR_C', 'C端注册账号成功短信消息模板编码', 119, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755237', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_LOGIN_FOR_C', '{\"code\":\"\",\"content\":\"您正在登录系统, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端登录系统验证码短信消息模板编码', 120, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755238', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_UPDATE_PASSWORD_FOR_C', '{\"code\":\"\",\"content\":\"您正在修改密码, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端修改密码验证码短信消息模板编码', 121, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755239', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_RESET_PASSWORD_FOR_C', '{\"code\":\"\",\"content\":\"您正在重置密码, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端重置密码验证码短信消息模板编码', 122, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755240', '-1', 'QL_SMS_TEMPLATE_NOTICE_PASSWORD_RESET_SUCCESS_FOR_C', '{\"code\":\"\",\"content\":\"您的密码已经重置，重置后的密码为：${userNewPassword}，如非本人操作请立即修账户密码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端重置密码成功短信消息模板编码', 123, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755241', '-1', 'QL_SMS_TEMPLATE_NOTICE_PASSWORD_EXPIRED_FOR_C', '{\"code\":\"\",\"content\":\"您的密码即将过期，请尽快修改密码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端密码即将到期短信消息模板编码', 124, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755242', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_BINDING_PHONE_FOR_C', '{\"code\":\"\",\"content\":\"您正在绑定手机, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端绑定手机验证码短信消息模板编码', 125, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755243', '-1', 'QL_SMS_TEMPLATE_VALID_CODE_UPDATE_BINDING_PHONE_FOR_C', '{\"code\":\"\",\"content\":\"您正在修改绑定手机, 您的验证码为：${validCode}，该验证码${validTime}分钟内有效，请尽快验证并保管好验证码。\"}', 'SMS_TEMPLATE_FOR_C', 'C端修改绑定手机验证码短信消息模板编码', 126, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 修改验证码开关为B端，并增加C端验证码开关
-- ----------------------------
UPDATE `DEV_CONFIG` SET CONFIG_KEY = 'QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_B', CONFIG_VALUE = 'true', REMARK='B端全局验证码开关' WHERE CONFIG_KEY = 'QL_SYS_DEFAULT_CAPTCHA_OPEN';
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755205', '-1', 'QL_SYS_DEFAULT_CAPTCHA_OPEN_FLAG_FOR_C', 'true', 'SYS_BASE', 'C端全局验证码开关', 88, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加验证码失效时间
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755206', '-1', 'QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_B', '5', 'SYS_BASE', 'B端验证码失效时间', 89, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755207', '-1', 'QL_SYS_DEFAULT_CAPTCHA_EXPIRED_DURATION_FOR_C', '5', 'SYS_BASE', 'C端验证码失效时间', 90, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加登录策略相关配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755244', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_B', '5', 'LOGIN_STRATEGY_FOR_B', 'B端连续登录失败持续时间', 127, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755245', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_B', '5', 'LOGIN_STRATEGY_FOR_B', 'B端连续登录失败次数', 128, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755246', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_B', '5', 'LOGIN_STRATEGY_FOR_B', 'B端连续登录失败锁定时间', 129, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755247', '-1', 'QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_B', 'true', 'LOGIN_STRATEGY_FOR_B', 'B端是否允许手机号登录', 130, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755248', '-1', 'QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_B', 'NOT_ALLOW_LOGIN', 'LOGIN_STRATEGY_FOR_B', 'B端手机号无对应用户时策略', 131, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755249', '-1', 'QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_B', 'true', 'LOGIN_STRATEGY_FOR_B', 'B端是否允许邮箱登录', 132, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755250', '-1', 'QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_B', 'NOT_ALLOW_LOGIN', 'LOGIN_STRATEGY_FOR_B', 'B端邮箱无对应用户时策略', 133, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755254', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_DURATION_FOR_C', '5', 'LOGIN_STRATEGY_FOR_C', 'C端连续登录失败持续时间', 134, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755255', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_TIMES_FOR_C', '5', 'LOGIN_STRATEGY_FOR_C', 'C端连续登录失败次数', 135, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755256', '-1', 'QL_SYS_DEFAULT_CONTINUOUS_LOGIN_FAIL_LOCK_DURATION_FOR_C', '5', 'LOGIN_STRATEGY_FOR_C', 'C端连续登录失败锁定时间', 136, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755257', '-1', 'QL_SYS_DEFAULT_ALLOW_PHONE_LOGIN_FLAG_FOR_C', 'true', 'LOGIN_STRATEGY_FOR_C', 'C端是否允许手机号登录', 137, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755258', '-1', 'QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_PHONE_FOR_C', 'NOT_ALLOW_LOGIN', 'LOGIN_STRATEGY_FOR_C', 'C端手机号无对应用户时策略', 138, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755259', '-1', 'QL_SYS_DEFAULT_ALLOW_EMAIL_LOGIN_FLAG_FOR_C', 'true', 'LOGIN_STRATEGY_FOR_C', 'C端是否允许邮箱登录', 139, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755260', '-1', 'QL_SYS_DEFAULT_STRATEGY_WHEN_NO_USER_WITH_EMAIL_FOR_C', 'NOT_ALLOW_LOGIN', 'LOGIN_STRATEGY_FOR_C', 'C端邮箱无对应用户时策略', 140, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加注册策略相关配置
-- ----------------------------
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755261', '-1', 'QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_B', 'true', 'REGISTER_STRATEGY_FOR_B', 'B端是否允许注册', 141, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755262', '-1', 'QL_SYS_DEFAULT_REGISTER_NEED_BIND_PHONE_FOR_B', 'false', 'REGISTER_STRATEGY_FOR_B', 'B端注册后是否需要绑定手机号', 142, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755263', '-1', 'QL_SYS_DEFAULT_REGISTER_NEED_BIND_EMAIL_FOR_B', 'false', 'REGISTER_STRATEGY_FOR_B', 'B端注册后是否需要绑定邮箱', 143, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755251', '-1', 'QL_SYS_DEFAULT_NEW_USER_ORG_FOR_B', '1543842934270394368', 'REGISTER_STRATEGY_FOR_B', 'B端新用户默认机构', 144, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755252', '-1', 'QL_SYS_DEFAULT_NEW_USER_POSITION_FOR_B', '1543899639134019583', 'REGISTER_STRATEGY_FOR_B', 'B端新用户默认职位', 145, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755253', '-1', 'QL_SYS_DEFAULT_NEW_USER_ROLE_FOR_B', '1570687866138206208', 'REGISTER_STRATEGY_FOR_B', 'B端新用户默认角色', 146, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755264', '-1', 'QL_SYS_DEFAULT_ALLOW_REGISTER_FLAG_FOR_C', 'true', 'REGISTER_STRATEGY_FOR_C', 'C端是否允许注册', 147, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755265', '-1', 'QL_SYS_DEFAULT_REGISTER_NEED_BIND_PHONE_FOR_C', 'false', 'REGISTER_STRATEGY_FOR_C', 'C端注册后是否需要绑定手机号', 148, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755266', '-1', 'QL_SYS_DEFAULT_REGISTER_NEED_BIND_EMAIL_FOR_C', 'false', 'REGISTER_STRATEGY_FOR_C', 'C端注册后是否需要绑定邮箱', 149, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 增加密码策略相关配置
-- ----------------------------
UPDATE `DEV_CONFIG` SET CONFIG_KEY = 'QL_SYS_DEFAULT_PASSWORD_FOR_B', CONFIG_VALUE = '123456', CATEGORY = 'PASSWORD_STRATEGY_FOR_B', REMARK='B端默认用户密码' WHERE CONFIG_KEY = 'QL_SYS_DEFAULT_PASSWORD';
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755267', '-1', 'QL_SYS_DEFAULT_PASSWORD_UPDATE_VALID_TYPE_FOR_B', 'OLD', 'PASSWORD_STRATEGY_FOR_B', 'B端密码修改验证方式', 150, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755268', '-1', 'QL_SYS_DEFAULT_PASSWORD_MIN_LENGTH_FOR_B', '6', 'PASSWORD_STRATEGY_FOR_B', 'B端密码最小长度', 151, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755269', '-1', 'QL_SYS_DEFAULT_PASSWORD_MAX_LENGTH_FOR_B', '20', 'PASSWORD_STRATEGY_FOR_B', 'B端密码最大长度', 152, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755270', '-1', 'QL_SYS_DEFAULT_PASSWORD_COMPLEXITY_FOR_B', 'REG0', 'PASSWORD_STRATEGY_FOR_B', 'B端密码复杂度', 153, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755271', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_CONTINUOUS_SAME_CHARACTER_LENGTH_FOR_B', '3', 'PASSWORD_STRATEGY_FOR_B', 'B端密码不能连续存在相同字符个数', 154, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755272', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_CONTAINS_USER_INFO_FLAG_FOR_B', 'true', 'PASSWORD_STRATEGY_FOR_B', 'B端密码不能包含用户信息开关', 155, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755273', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_HISTORY_FLAG_FOR_B', 'true', 'PASSWORD_STRATEGY_FOR_B', 'B端密码不能使用历史密码开关', 156, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755274', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_HISTORY_COUNT_FOR_B', '3', 'PASSWORD_STRATEGY_FOR_B', 'B端密码不能使用历史密码范围个数', 157, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755275', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_WEAK_FLAG_FOR_B', 'true', 'PASSWORD_STRATEGY_FOR_B', 'B端密码不能使用弱密码库中密码开关', 158, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755276', '-1', 'QL_SYS_DEFAULT_PASSWORD_DEFINE_WEAK_DATABASE_FOR_B', 'xiaonuo,xiaonuoark', 'PASSWORD_STRATEGY_FOR_B', 'B端密码自定义额外弱密码库', 159, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755277', '-1', 'QL_SYS_DEFAULT_PASSWORD_EXPIRED_DAYS_FOR_B', '30', 'PASSWORD_STRATEGY_FOR_B', 'B端密码有效期天数', 160, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755278', '-1', 'QL_SYS_DEFAULT_PASSWORD_EXPIRED_NOTICE_DAYS_FOR_B', '3', 'PASSWORD_STRATEGY_FOR_B', 'B端密码过期前提醒天数', 161, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755279', '-1', 'QL_SYS_DEFAULT_PASSWORD_FOR_C', '123456', 'PASSWORD_STRATEGY_FOR_C', 'C端密码默认密码', 162, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755280', '-1', 'QL_SYS_DEFAULT_PASSWORD_UPDATE_VALID_TYPE_FOR_C', 'OLD', 'PASSWORD_STRATEGY_FOR_C', 'C端密码修改验证方式', 163, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755281', '-1', 'QL_SYS_DEFAULT_PASSWORD_MIN_LENGTH_FOR_C', '6', 'PASSWORD_STRATEGY_FOR_C', 'C端密码最小长度', 164, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755282', '-1', 'QL_SYS_DEFAULT_PASSWORD_MAX_LENGTH_FOR_C', '20', 'PASSWORD_STRATEGY_FOR_C', 'C端密码最大长度', 165, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755283', '-1', 'QL_SYS_DEFAULT_PASSWORD_COMPLEXITY_FOR_C', 'REG0', 'PASSWORD_STRATEGY_FOR_C', 'C端密码复杂度', 166, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755284', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_CONTINUOUS_SAME_CHARACTER_LENGTH_FOR_C', '3', 'PASSWORD_STRATEGY_FOR_C', 'C端密码不能连续存在相同字符个数', 167, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755285', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_CONTAINS_USER_INFO_FLAG_FOR_C', 'true', 'PASSWORD_STRATEGY_FOR_C', 'C端密码不能包含用户信息开关', 168, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755286', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_HISTORY_FLAG_FOR_C', 'true', 'PASSWORD_STRATEGY_FOR_C', 'C端密码不能使用历史密码开关', 169, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755287', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_HISTORY_COUNT_FOR_C', '3', 'PASSWORD_STRATEGY_FOR_C', 'C端密码不能使用历史密码范围个数', 170, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755288', '-1', 'QL_SYS_DEFAULT_PASSWORD_NOT_ALLOW_USE_WEAK_FLAG_FOR_C', 'true', 'PASSWORD_STRATEGY_FOR_C', 'C端密码不能使用弱密码库中密码开关', 171, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755289', '-1', 'QL_SYS_DEFAULT_PASSWORD_DEFINE_WEAK_DATABASE_FOR_C', 'xiaonuo,xiaonuoark', 'PASSWORD_STRATEGY_FOR_C', 'C端密码自定义额外弱密码库', 172, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755290', '-1', 'QL_SYS_DEFAULT_PASSWORD_EXPIRED_DAYS_FOR_C', '30', 'PASSWORD_STRATEGY_FOR_C', 'C端密码有效期天数', 173, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_CONFIG` VALUES ('1908870094824755291', '-1', 'QL_SYS_DEFAULT_PASSWORD_EXPIRED_NOTICE_DAYS_FOR_C', '3', 'PASSWORD_STRATEGY_FOR_C', 'C端密码过期前提醒天数', 174, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 新增C端用户扩展表，用于记录来源类别、密码修改日期等，后续可继续扩展
-- ----------------------------
CREATE TABLE `CLIENT_USER_EXT` (
   `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
   `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
   `USER_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
   `SOURCE_FROM_TYPE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源类别',
   `PASSWORD_UPDATE_TIME` datetime DEFAULT NULL COMMENT '密码修改日期',
   `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
   `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
   `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
   `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
   `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
   PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='C端用户扩展';

-- ----------------------------
-- 新增C端用户密码表，用于记录历史密码
-- ----------------------------
CREATE TABLE `CLIENT_USER_PASSWORD` (
    `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
    `USER_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户id',
    `PASSWORD` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '密码',
    `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
    `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
    `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
    `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
    `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
    PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='C端用户密码';

-- ----------------------------
-- 新增B端组织扩展表，用于记录来源类别等，后续可继续扩展
-- ----------------------------
CREATE TABLE `SYS_ORG_EXT` (
   `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
   `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
   `ORG_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '组织id',
   `SOURCE_FROM_TYPE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源类别',
   `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
   `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
   `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
   `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
   `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
   PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='组织扩展';

-- ----------------------------
-- 新增B端用户扩展表，用于记录来源类别、密码修改日期等，后续可继续扩展
-- ----------------------------
CREATE TABLE `SYS_USER_EXT` (
    `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
    `USER_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '用户id',
    `SOURCE_FROM_TYPE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL COMMENT '来源类别',
    `PASSWORD_UPDATE_TIME` datetime DEFAULT NULL COMMENT '密码修改日期',
    `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
    `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
    `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
    `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
    `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
    PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户扩展';

-- ----------------------------
-- 新增B端用户密码表，用于记录历史密码
-- ----------------------------
CREATE TABLE `SYS_USER_PASSWORD` (
     `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
     `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
     `USER_ID` varchar(20) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '用户id',
     `PASSWORD` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '密码',
     `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
     `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
     `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
     `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
     `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
     PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户密码';

-- ----------------------------
-- 新增弱密码表，用于存储系统弱密码
-- ----------------------------
CREATE TABLE `DEV_WEAK_PASSWORD` (
     `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
     `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
     `PASSWORD` varchar(255) COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '弱密码',
     `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
     `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
     `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
     `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
     `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
     PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='弱密码库';

-- ----------------------------
-- 新增的字典
-- ----------------------------
INSERT INTO `DEV_DICT` VALUES ('1556319786349166594', '-1', '0', '消息推送引擎', 'PUSH_ENGINE', 'FRM', 13, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166595', '-1', '1556319786349166594', '钉钉', 'DINGTALK', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166596', '-1', '1556319786349166594', '飞书', 'FEISHU', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166597', '-1', '1556319786349166594', '企业微信', 'WORKWECHAT', 'FRM', 30, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166598', '-1', '0', '改密验证方式', 'UPDATE_PASSWORD_VALID_TYPE', 'FRM', 13, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166599', '-1', '1556319786349166598', '旧密码', 'OLD', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166600', '-1', '1556319786349166598', '手机号', 'PHONE', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166601', '-1', '1556319786349166598', '邮箱', 'EMAIL', 'FRM', 30, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166602', '-1', '0', '密码复杂策略', 'PASSWORD_COMPLEXITY_TYPE', 'FRM', 13, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166603', '-1', '1556319786349166602', '无限制', 'REG0', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166604', '-1', '1556319786349166602', '必须包含数字和字母', 'REG1', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166605', '-1', '1556319786349166602', '必须包含数字和大写字母', 'REG2', 'FRM', 30, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166606', '-1', '1556319786349166602', '必须包含数字、大写字母、小写字母和特殊字符', 'REG3', 'FRM', 40, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166607', '-1', '1556319786349166602', '至少包含数字、字母和特殊字符中的两种', 'REG4', 'FRM', 50, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166608', '-1', '1556319786349166602', '至少包含数字、大写字母、小写字母和特殊字符的三种', 'REG5', 'FRM', 60, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166609', '-1', '0', '无用户时策略', 'NO_USER_STRATEGY', 'FRM', 13, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166610', '-1', '1556319786349166609', '不允许登录', 'NOT_ALLOW_LOGIN', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1556319786349166611', '-1', '1556319786349166609', '自动创建用户', 'AUTO_CREATE_USER', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1920072218240614401', '-1', '0', '租户生效方式', 'TEN_EFFECTIVE_TYPE', 'FRM', 49, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1920072372817494018', '-1', '1920072218240614401', '永久有效', 'ALWAYS', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1920072465067016193', '-1', '1920072218240614401', '时间范围有效', 'RANGE', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 调整租户表
-- ----------------------------
ALTER TABLE `EXT_TENANT`
DROP COLUMN `DOMAIN`,
ADD COLUMN `CONTACTS_USER` varchar(255) NULL COMMENT '联系人' AFTER `SORT_CODE`,
ADD COLUMN `CONTACTS_PHONE` varchar(255) NULL COMMENT '联系电话' AFTER `CONTACTS_USER`,
ADD COLUMN `CONTACTS_ADDRESS` varchar(255) NULL COMMENT '联系地址' AFTER `CONTACTS_PHONE`,
ADD COLUMN `SYS_NAME` varchar(255) NULL COMMENT '系统名称' AFTER `CONTACTS_ADDRESS`,
ADD COLUMN `SUPER_ADMIN_ACCOUNT` varchar(255) NULL COMMENT '超管账号' AFTER `SYS_NAME`,
ADD COLUMN `SUPER_ADMIN_PASSWORD` varchar(255) NULL COMMENT '超管密码' AFTER `SUPER_ADMIN_ACCOUNT`,
ADD COLUMN `EFFECTIVE_TYPE` varchar(255) NULL COMMENT '有效类别' AFTER `SUPER_ADMIN_PASSWORD`,
ADD COLUMN `EFFECTIVE_TIME` datetime(0) NULL DEFAULT NULL COMMENT '生效时间' AFTER `EFFECTIVE_TYPE`,
ADD COLUMN `EXPIRE_TIME` datetime(0) NULL DEFAULT NULL COMMENT '失效时间' AFTER `EFFECTIVE_TIME`,
ADD COLUMN `TENANT_STATUS` varchar(255) NULL COMMENT '租户状态' AFTER `EXPIRE_TIME`;

-- ----------------------------
-- 新增租户套餐表
-- ----------------------------
CREATE TABLE `EXT_TENANT_PLAN` (
       `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
       `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
       `NAME` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '名称',
       `CODE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '编码',
       `SORT_CODE` int DEFAULT NULL COMMENT '排序码',
       `REMARK` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '备注',
       `EXT_JSON` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '扩展信息',
       `DELETE_FLAG` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '删除标志',
       `CREATE_TIME` datetime DEFAULT NULL COMMENT '创建时间',
       `CREATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '创建用户',
       `UPDATE_TIME` datetime DEFAULT NULL COMMENT '修改时间',
       `UPDATE_USER` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '修改用户',
       PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租户套餐';

-- ----------------------------
-- 新增租户关系表
-- ----------------------------
CREATE TABLE `EXT_TENANT_RELATION` (
       `ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
       `TENANT_ID` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '租户id',
       `OBJECT_ID` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '对象ID',
       `TARGET_ID` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '目标ID',
       `CATEGORY` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci DEFAULT NULL COMMENT '分类',
       `EXT_JSON` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci COMMENT '扩展信息',
       PRIMARY KEY (`ID`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='租户关系';

-- ----------------------------
-- 新增租户套餐菜单
-- ----------------------------
INSERT INTO `SYS_RESOURCE` VALUES ('1920084352513155073', '-1', '1548901111999773233', '套餐管理', 'tenplan', 'noten', 'MENU', '1548901111999770525', 'MENU', '/ten/tenplan', 'tenplan/index', 'appstore-outlined', NULL, NULL, 99, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `SYS_RELATION` VALUES ('1909233948956041231', '-1', '1570687866138206208', '1920084352513155073', 'SYS_ROLE_HAS_RESOURCE', '{\"menuId\":\"1920084352513155073\",\"buttonInfo\":[]}');

-- ----------------------------
-- 新增租户有效类型字典
-- ----------------------------
INSERT INTO `DEV_DICT` VALUES ('1920452793523802113', '-1', '0', '租户有效方式', 'TEN_EFFECTIVE_TYPE', 'FRM', 49, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1920452883093164034', '-1', '1920452793523802113', '永久有效', 'ALWAYS', 'FRM', 10, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);
INSERT INTO `DEV_DICT` VALUES ('1920452956925497345', '-1', '1920452793523802113', '时间范围有效', 'RANGE', 'FRM', 20, NULL, 'NOT_DELETE', NULL, NULL, NULL, NULL);

-- ----------------------------
-- 更新字典表，增加Code编码，【特别注意：需要给现有字典表中所有数据设置不同的code编码，可以使用RandomUtil.randomString(10)代码循环生成后更新到数据库】
-- ----------------------------
ALTER TABLE `DEV_DICT` ADD COLUMN `CODE` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '编码' AFTER `DICT_VALUE`;

-- ----------------------------
-- 文件表增加key
-- ----------------------------
ALTER TABLE `DEV_FILE` ADD COLUMN `FILE_KEY` varchar(255) NULL COMMENT '文件KEY' AFTER `BUCKET`;
