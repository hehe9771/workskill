-- 青元宝兑换现金：PAY_METHOD 字典(QINGYUANBAO) + 货币比例配置 + 广告现金账户/流水/兑换表
-- mysql -uroot -p --default-character-set=utf8mb4 ql-cloud-ent < 20261002_finance_qingyuanbao_currency_mysql.sql
USE `ql-cloud-ent`;
SET NAMES utf8mb4;
SET @CU = '1543837863788879871';
SET @PAY_METHOD_ROOT = (SELECT `ID` FROM `DEV_DICT` WHERE `DICT_VALUE` = 'PAY_METHOD' AND `PARENT_ID` = '0' AND `CATEGORY` = 'BIZ' LIMIT 1);

-- QINGYUANBAO：插入在已有 YUANBAO 旁边，绝不更新/覆盖 YUANBAO 那一行
INSERT INTO `DEV_DICT` (`ID`, `TENANT_ID`, `PARENT_ID`, `DICT_LABEL`, `DICT_VALUE`, `DICT_COLOR`, `CODE`, `CATEGORY`, `SORT_CODE`, `EXT_JSON`, `DELETE_FLAG`, `CREATE_TIME`, `CREATE_USER`, `UPDATE_TIME`, `UPDATE_USER`)
SELECT '2068121200000000216', '-1', @PAY_METHOD_ROOT, '青元宝兑现金', 'QINGYUANBAO', 'gold', 'PayMtQyb01', 'BIZ', 117,
       '{"group":"asset","enabled":true}',
       'NOT_DELETE', NOW(), @CU, NULL, NULL
FROM DUAL WHERE @PAY_METHOD_ROOT IS NOT NULL
  AND NOT EXISTS (SELECT 1 FROM `DEV_DICT` WHERE `PARENT_ID` = @PAY_METHOD_ROOT AND `DICT_VALUE` = 'QINGYUANBAO');

-- finance_currency_config：仅在编码不存在时插入；若已存在（含管理员已改过比例的行）绝不覆盖
INSERT INTO `finance_currency_config`
(`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`,
 `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`,
 `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2068121200000000302', '-1', 'QINGYUANBAO', '青元宝', '¥', 0.0001, 0, 'N', 'ASSET', 0, 'ENABLE', 'NOT_DELETE',
       NOW(), @CU, NOW(), @CU
FROM DUAL WHERE NOT EXISTS (
  SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = 'QINGYUANBAO' AND `delete_flag` = 'NOT_DELETE'
);

-- 广告侧现金账户（与 finance_user_currency_account 完全分离，不混用）
CREATE TABLE IF NOT EXISTS advertise_cash_account (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  available decimal(18,4) NOT NULL DEFAULT 0,
  UNIQUE KEY uk_cash_account_0 (tenant_id,user_id),
  KEY ix_cash_account_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 广告侧现金流水
CREATE TABLE IF NOT EXISTS advertise_cash_log (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  scene varchar(32) NOT NULL,
  amount decimal(18,4) NOT NULL,
  balance_after decimal(18,4) NOT NULL,
  biz_no varchar(128) NOT NULL,
  remark varchar(255),
  UNIQUE KEY uk_cash_log_0 (biz_no),
  KEY ix_cash_log_page (tenant_id,create_time,id),
  KEY ix_cash_log_user (tenant_id,user_id,create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;

-- 青元宝兑换现金的兑换单：幂等号 client_request_id 与 (tenant_id,user_id) 联合唯一
CREATE TABLE IF NOT EXISTS advertise_exchange (
  id bigint NOT NULL PRIMARY KEY,
  tenant_id varchar(64) NOT NULL,
  delete_flag varchar(255) NOT NULL DEFAULT 'NOT_DELETE',
  create_time datetime(3) NOT NULL,
  create_user varchar(255),
  update_time datetime(3) NOT NULL,
  update_user varchar(255),
  version int NOT NULL DEFAULT 0,
  payload_json json,
  user_id bigint NOT NULL,
  client_request_id varchar(128) NOT NULL,
  yuanbao_amount int NOT NULL,
  rate decimal(18,8) NOT NULL,
  cash_amount decimal(18,4) NOT NULL,
  status varchar(32) NOT NULL,
  biz_no varchar(128) NOT NULL,
  UNIQUE KEY uk_exchange_0 (tenant_id,user_id,client_request_id),
  UNIQUE KEY uk_exchange_1 (biz_no),
  KEY ix_exchange_page (tenant_id,create_time,id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci;
