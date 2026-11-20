UPDATE `dev_file`
SET `DOWNLOAD_PATH` = REPLACE(
    `DOWNLOAD_PATH`,
    'https://ql.hnukai.cn/api/webapp',
    'https://qltest.juqinglan.com/api/webapp'
)
WHERE `DOWNLOAD_PATH` LIKE 'https://ql.hnukai.cn/api/webapp/%';
