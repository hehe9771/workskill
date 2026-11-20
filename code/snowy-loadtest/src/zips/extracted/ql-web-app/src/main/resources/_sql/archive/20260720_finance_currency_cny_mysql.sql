-- Ensure CNY currency for C-end balance pay (wallet + /order/client/pay)
INSERT INTO `finance_currency_config` (`id`, `tenant_id`, `currency_code`, `currency_name`, `currency_symbol`, `conversion_rate`, `doc_precision`, `allow_overdraft`, `category`, `sort_code`, `status`, `delete_flag`, `create_time`, `create_user`, `update_time`, `update_user`)
SELECT '2067110200000000002', '-1', 'CNY', '余额', '¥', 1.0000, 2, 'N', 'CASH', 0, 'ENABLE', 'NOT_DELETE', NOW(), '1543837863788879871', NOW(), '1543837863788879871'
FROM DUAL WHERE NOT EXISTS (SELECT 1 FROM `finance_currency_config` WHERE `currency_code` = 'CNY');
