-- 匿名下载只放行 is_download_auth = 0 的文件。NULL 和 1 都要登录后走 authDownload。
-- 商品图如果今天靠空值匿名访问，上线前另写 UPDATE，只改确认是公开图片的行。
-- 本文件不执行任何 UPDATE，避免把合同和证件一起放出去。
SELECT 1;
