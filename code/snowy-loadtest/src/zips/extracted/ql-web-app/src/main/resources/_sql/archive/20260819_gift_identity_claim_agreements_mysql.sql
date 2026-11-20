-- 赠送身份领取协议：分类「协议」+ 盟主/配送站合作协议
SET @protocol_cat := (
  SELECT id FROM content_article_category
  WHERE category_name = '协议'
    AND status = 'SHOW'
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
  ORDER BY create_time ASC LIMIT 1
);
SET @protocol_cat := IFNULL(@protocol_cat, '2067060200000000101');

INSERT INTO content_article_category (
  id, tenant_id, parent_id, category_name, category_intro, category_image,
  sort_code, status, delete_flag, create_time
)
SELECT @protocol_cat, '-1', '0', '协议', '用户协议与合作协议', NULL,
  20, 'SHOW', 'NOT_DELETE', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM content_article_category
  WHERE category_name = '协议'
    AND status = 'SHOW'
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
);

INSERT INTO content_article (
  id, tenant_id, category_id, title, author, intro, content,
  view_count, banner_show, hot_show, publish_status, sort_code,
  delete_flag, create_time
)
SELECT '2067060300000000101', '-1', @protocol_cat, '盟主合作协议', '青蓝平台',
  '领取盟主身份前请阅读本协议。',
  '<p>一、领取与开通</p><p>服务商向您赠送盟主名额后，业务单处于待确认。您阅读并同意本协议后点击领取，身份即时启用。</p><p>二、拒绝领取</p><p>您可拒绝领取。拒绝后该业务单取消，名额退回服务商，您不会获得盟主身份。</p><p>三、权利与义务</p><p>领取后应遵守平台盟主相关规则，合法开展推广与履约。平台可在规则允许范围内调整权益。</p><p>四、其他</p><p>本协议由平台发布，运营可更新正文，标题保持不变。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 1, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM content_article
  WHERE title IN ('盟主合作协议', '《盟主合作协议》')
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
);

INSERT INTO content_article (
  id, tenant_id, category_id, title, author, intro, content,
  view_count, banner_show, hot_show, publish_status, sort_code,
  delete_flag, create_time
)
SELECT '2067060300000000102', '-1', @protocol_cat, '配送站合作协议', '青蓝平台',
  '领取配送站身份前请阅读本协议。',
  '<p>一、领取与开通</p><p>服务商向您赠送配送站名额后，业务单处于待确认。您阅读并同意本协议后点击领取，身份与站点即时启用。</p><p>二、拒绝领取</p><p>您可拒绝领取。拒绝后该业务单取消，名额退回服务商，不会开通配送站。</p><p>三、权利与义务</p><p>领取后应遵守配送、库存与售后相关规则，保证履约能力。</p><p>四、其他</p><p>本协议由平台发布，运营可更新正文，标题保持不变。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 2, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM content_article
  WHERE title IN ('配送站合作协议', '《配送站合作协议》')
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
);
