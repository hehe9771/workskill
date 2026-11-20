-- mysql -uroot -p123456 --default-character-set=utf8mb4 ql-cloud-ent < 20260819_role_tutorial_articles_mysql.sql

SET @col_exists := (
    SELECT COUNT(1) FROM information_schema.COLUMNS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'content_article'
      AND COLUMN_NAME = 'bind_role_code'
);
SET @ddl := IF(@col_exists = 0,
    'ALTER TABLE `content_article` ADD COLUMN `bind_role_code` varchar(64) DEFAULT NULL COMMENT ''绑定角色规范码，空=普通资讯'' AFTER `category_id`',
    'SELECT 1');
PREPARE stmt FROM @ddl;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @idx_exists := (
    SELECT COUNT(1) FROM information_schema.STATISTICS
    WHERE TABLE_SCHEMA = DATABASE()
      AND TABLE_NAME = 'content_article'
      AND INDEX_NAME = 'idx_bind_role_code'
);
SET @idx_ddl := IF(@idx_exists = 0,
    'ALTER TABLE `content_article` ADD INDEX `idx_bind_role_code` (`bind_role_code`)',
    'SELECT 1');
PREPARE idx_stmt FROM @idx_ddl;
EXECUTE idx_stmt;
DEALLOCATE PREPARE idx_stmt;

INSERT INTO content_article_category (
  id, tenant_id, parent_id, category_name, category_intro, category_image,
  sort_code, status, delete_flag, create_time
)
SELECT '2067060200000000301', '-1', '0', '操作手册', '各角色操作手册，C端按身份展示', NULL,
  30, 'HIDE', 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article_category WHERE id = '2067060200000000301');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000201', '-1', '2067060200000000301', 'shareholder', '股东操作指南', '青蓝平台',
  '股东是平台的最高决策层，享有分红池收益、股东基金、业绩查看等核心权限。',
  '<h2>查看分红池明细</h2><p>登录系统后，在首页找到“分红池”入口，进入详情页查看当前分红池总金额、资金来源和每笔入账记录，并可按日期范围筛选分红池变动。</p><h2>查看我的业绩</h2><p>在底部导航栏点击“业绩”或“我的”进入个人中心，选择“我的业绩”，查看总业绩、本月业绩、今日业绩及业绩趋势图表。</p><h2>查看股东基金</h2><p>在首页或“我的”页面找到“股东基金”，查看基金总规模、当前余额、使用记录、计提比例和分配机制。</p><h2>查看分红记录</h2><p>在“分红池”页面点击“分红记录”，查看历史分红时间、金额和计算依据，并支持按年份筛选。</p><h2>查看收益明细</h2><p>在“我的”页面点击“收益明细”或“我的收益”，查看总收益、可提现收益、待结算收益及每笔收益的来源、时间和金额，可按收益类型筛选。</p><h2>提现操作</h2><p>在“我的”页面点击“提现”，输入可提现额度内的金额，选择银行卡或添加新银行卡，确认信息并输入支付密码提交申请，在“提现记录”查看进度。</p><h2>转出操作</h2><p>在“我的”页面找到“转出”，选择目标账户，输入金额并完成身份验证，可在转账记录中查看状态和详情。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 1, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000201');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000202', '-1', '2067060200000000301', 'cofounder', '联创操作指南', '青蓝平台',
  '联创是平台的联合创始人，可查看收益明细、业绩、分红池、股东基金，并提现或转出。',
  '<h2>收益明细</h2><p>在底部导航栏点击“我的”，进入个人中心，打开“收益明细”，查看总收益、可提现收益、待结算收益和每笔收益来源，并按日期或收益类型筛选。</p><h2>业绩查看</h2><p>在首页或“我的”页面点击“我的业绩”，查看累计总业绩、本月业绩、今日业绩、趋势图和业绩明细列表。</p><h2>分红池</h2><p>在首页进入“分红池”，查看当前总金额、资金构成、入账明细、分配规则和个人权益比例。</p><h2>股东基金</h2><p>在“我的”页面打开“股东基金”，查看基金总规模、余额、使用记录、资金流向、计提规则和分配政策。</p><h2>提现</h2><p>在“我的”页面点击“提现”，查看余额并输入金额，选择绑定银行卡，确认后输入支付密码提交，在提现记录中跟踪审核进度。</p><h2>转出</h2><p>在“我的”页面打开“转出”，选择目标账户，输入系统显示额度内的金额并完成身份验证，成功后可查看转账记录。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 2, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000202');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000203', '-1', '2067060200000000301', 'branch', '省分公司操作指南', '青蓝平台',
  '省分公司是省级运营机构，负责招商中心、订单收益、区域概览和提现转出。',
  '<h2>招商中心管理</h2><p>在首页或导航栏找到“招商中心”，查看所辖招商中心列表，维护信息和状态，查看业绩，并可新增招商中心提交审核。</p><h2>订单收益</h2><p>在“收益”或“财务”模块打开订单收益，查看总收益、本月收益及每笔订单的编号、金额、时间，支持筛选和报表导出。</p><h2>招商收益</h2><p>在“收益”模块打开招商收益，查看总额、收益构成、招商中心排名、来源明细和趋势。</p><h2>区域概览</h2><p>在首页或“数据”模块进入区域概览，查看招商中心数量、活跃度、订单总量、交易总额和区域分布。</p><h2>区县GMV</h2><p>在“数据”模块进入区县GMV，查看排名、占比和趋势，可下钻区县详情并导出数据。</p><h2>提现/转出</h2><p>在“我的”页面选择提现或转出，查看余额，选择银行卡或目标账户，确认金额并验证身份，在记录中跟踪处理进度。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 3, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000203');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000204', '-1', '2067060200000000301', 'citycompany', '市分公司操作指南', '青蓝平台',
  '市分公司是市级运营机构，查看市级区域、仓储覆盖和经营分配。',
  '<h2>招商中心管理</h2><p>从底部导航栏进入招商中心，查看招商活动、项目进度、报名情况、审核和签约状态，并按时间、状态、区域筛选。</p><h2>订单收益明细</h2><p>进入收益中心的订单收益明细，查看订单编号、商品、金额和收益计算明细，支持日期筛选对账。</p><h2>招商收益明细</h2><p>切换招商收益明细，查看项目、签约方、收益金额、来源层级和结算状态。</p><h2>区域概览</h2><p>查看全市订单、交易额、活跃区县和用户数，按区县下钻查看运营数据和趋势。</p><h2>区县GMV</h2><p>查看区县排名、GMV、订单量和增长率，按时间维度筛选并查看商城与招商GMV构成。</p><h2>提现/转出</h2><p>在收益中心进入提现/转出，查看余额和冻结金额，选择方式提交申请，并在记录中跟踪到账或转出状态。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 4, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000204');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000205', '-1', '2067060200000000301', 'agentProvince', '省代理操作指南', '青蓝平台',
  '省级代理负责省内市场推广与渠道建设，统筹业绩对赌及收益分配。',
  '<h2>区域分配收益明细</h2><p>在底部导航栏进入收益中心，打开区域分配收益明细，查看各区域的周期、比例、金额和结算状态，并按区域或时间筛选。</p><h2>区域概览（省GMV）</h2><p>进入区域概览，查看全省GMV、订单数、活跃城市和用户数，查看城市排名、趋势及城市下钻详情。</p><h2>业绩对赌</h2><p>进入业绩对赌，查看商城GMV目标100万、招商GMV目标100万及完成进度，分别查看两类对赌、奖励和历史记录。</p><h2>提现/转出</h2><p>在收益中心打开提现/转出，查看可提现余额和冻结金额，选择到账方式提交申请；如需转出，填写金额和目标账户并在记录中跟踪。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 5, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000205');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000206', '-1', '2067060200000000301', 'agentCity', '市代理操作指南', '青蓝平台',
  '市代理负责市级区域经营和区县代理管理。',
  '<h2>区域分配收益明细</h2><p>进入收益中心的区域分配收益明细，查看各区县分配周期、比例、金额和结算状态，并按区县及时间筛选。</p><h2>区域概览</h2><p>打开区域概览，查看全市GMV、订单、活跃区县和用户数，按区县下钻查看运营和渠道数据。</p><h2>市GMV</h2><p>在区域概览进入市GMV，查看商城GMV与招商GMV，切换时间范围查看趋势并导出数据。</p><h2>业绩对赌</h2><p>进入业绩对赌，查看商城GMV目标50万、招商GMV目标50万、完成比例、剩余时间和奖励，并查看历史成果。</p><h2>提现/转出</h2><p>在收益中心进入提现/转出，查看余额，选择银行卡、支付宝或微信提交申请，也可填写上级账户完成转出。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 6, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000206');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000207', '-1', '2067060200000000301', 'agentDistrict', '区县代理操作指南', '青蓝平台',
  '区县级代理，负责区域内推广商管理与配送监督。',
  '<h2>区县收益明细</h2><p>在首页或导航栏进入区县收益，查看订单佣金、管理奖励和本月总览，可按日期查询并导出Excel。</p><h2>区县GMV</h2><p>进入区县GMV看板，查看昨日、本月及累计GMV和趋势，按日、周、月切换并查看服务商或推广商排名。</p><h2>区域概览</h2><p>打开区域概览，查看服务商、盟主数量和覆盖率，在地图及列表中查看分布，并按层级下钻。</p><h2>债务管理</h2><p>进入债务管理，查看未结清债务、金额和到期日，查看详情、上传凭证核销，并按状态筛选或发起催收。</p><h2>提现/转出</h2><p>在“我的”或首页进入提现/转出，查看收益余额和保证金，选择到账方式提交提现；转出时填写上级账户信息，并在记录中跟踪。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 7, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000207');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000208', '-1', '2067060200000000301', 'investment', '招商服务中心操作指南', '青蓝平台',
  '招商服务中心负责区域招商和客户咨询接待。',
  '<h2>区县收益</h2><p>从底部导航或首页进入区县收益，查看累计收益、待结算金额和招商佣金、服务费、奖励等来源，支持筛选和报表导出。</p><h2>区域概览</h2><p>进入区域概览，查看服务商、盟主和覆盖区域，通过地图或列表搜索筛选区域。</p><h2>区县GMV</h2><p>打开区县GMV看板，查看昨日、本月、累计GMV及增长率，按日、周、月查看趋势并下钻区县贡献。</p><h2>招商收益明细</h2><p>查看新商户入驻佣金和续约服务费，按收益类型、时间范围筛选并导出明细。</p><h2>订单查询</h2><p>查看订单号、商户、金额、状态和时间，支持按订单号、商户或手机号检索，进入订单详情处理售后。</p><h2>招商推广</h2><p>打开招商推广，分享专属二维码或链接，查看扫码、访问、转化数据，生成海报并核对推广收益。</p><h2>提现/转出</h2><p>在“我的”页面进入资金操作，查看余额和冻结金额，提交提现或转出，并在资金记录中跟踪。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 8, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000208');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000209', '-1', '2067060200000000301', 'providerB', '服务商操作指南', '青蓝平台',
  '平台运营服务提供方，负责后台管理与订单处理。',
  '<h2>盟主管理</h2><p>进入盟主列表，查看签约盟主资料和业绩，新增盟主提交审核，按区域或状态筛选，并维护结算比例和权限。</p><h2>盟主业绩</h2><p>打开业绩看板，查看订单、销售额和新增盟主，按销售额、订单量或增长率排序，查看趋势并导出报表。</p><h2>业务推广</h2><p>进入业务推广，分享专属二维码和邀请链接，查看浏览、扫码、注册及签约转化，创建活动并核对佣金。</p><h2>商城推广</h2><p>浏览可推广商品，查看售价和佣金比例，生成链接或海报分享，并在推广统计查看曝光、点击和成交。</p><h2>订单查询</h2><p>查看订单及商品、金额、状态，按订单号、盟主或手机号检索，处理备注、退款和售后。</p><h2>权益管理</h2><p>配置配送补贴、优惠和折扣等权益，设置规则和有效期，查看领取、使用及核销数据。</p><h2>提现/转出</h2><p>在“我的”页面查看收益余额、冻结金额和保证金，选择提现方式提交，或转至上级/指定账户，并在资金记录查看进度。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 9, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000209');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000210', '-1', '2067060200000000301', 'custom_car', '承运商操作指南', '青蓝平台',
  '负责采购订单和补货任务的运输配送。',
  '<h2>运输订单管理</h2><p>进入运输订单查看待运输任务，核对订单编号、地址、商品和预计时间，点击开始运输更新状态，到达后完成运输并在标签页分类查看。</p><h2>运输统计</h2><p>查看本月运输单数、里程和时长，查看每日或每周趋势，并按日、周、月筛选。</p><h2>司机管理</h2><p>查看司机姓名、电话、车牌和状态，添加司机时填写身份、驾驶证及车辆信息，并支持编辑、启用或禁用。</p><h2>车型管理</h2><p>维护车型名称、核定载重和车厢体积，支持新增、编辑和删除车型。</p><h2>通知消息</h2><p>进入通知消息查看订单通知和系统公告，按类型筛选，未读消息会显示提醒。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 10, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000210');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000211', '-1', '2067060200000000301', 'deliveryWarehouse', '仓储中心操作指南', '青蓝平台',
  '商品仓储与库存管理，负责采购入库和配送出库。',
  '<h2>仓储收入</h2><p>进入仓储收入查看本月、今日和待结算金额，查看每笔订单收入及月度趋势。</p><h2>库存管理</h2><p>查看本地库存和云仓库存，按商品、分类或正常/预警/缺货状态筛选。</p><h2>出入库记录</h2><p>查看入库、出库流水，按类型、时间或商品筛选，并查看操作人、关联单号和数量变更。</p><h2>配送站统计与库存</h2><p>查看配送站名称、地址和负责人，进入站点查看库存及出库量、配送完成率，支持导出报表。</p><h2>补货管理</h2><p>通过普通采购或采购池创建和确认采购需求，跟踪待审核、审核通过、已入库和已取消状态。</p><h2>库存预警</h2><p>查看低于安全库存的商品，设置预警阈值，并从预警列表快速发起补货。</p><h2>收货地址管理</h2><p>新增、编辑和删除收货地址，维护联系人、电话及详细地址，可设置默认地址。</p><h2>提现/转出</h2><p>查看可提现金额，选择银行卡或支付宝提交提现；使用转出功能填写目标账户，提交后在提现记录中查看状态。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 11, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000211');

INSERT INTO content_article (id, tenant_id, category_id, bind_role_code, title, author, intro, content, view_count, banner_show, hot_show, publish_status, sort_code, delete_flag, create_time)
SELECT '2067060300000000212', '-1', '2067060200000000301', 'custom_stationmaster', '盟主操作指南', '青蓝平台',
  '一线推广与配送服务，负责订单配送和客户维护。',
  '<h2>我的收益</h2><p>进入我的收益查看累计、本月和可提现金额，按推广佣金或配送收入筛选，并查看月度趋势。</p><h2>商城订单</h2><p>查看推广链接产生的订单，进入详情查看商品、地址和物流，并按全部、待付款、已付款、已发货和已完成筛选。</p><h2>配送订单</h2><p>查看待配送订单并确认配送，切换配送中查看路线和收货人，送达后确认完成，历史订单可用于核对收入。</p><h2>配送站库存</h2><p>查看站点商品库存，按名称或分类查询，定期盘点并处理库存差异。</p><h2>出入库记录</h2><p>查看站点出入库流水，按类型、时间和商品筛选，进入详情核对操作人、数量和关联单号。</p><h2>推广用户管理</h2><p>查看推广注册用户、注册时间和订单数，打开用户详情核对消费，并查看推广人数和活跃用户统计。</p><h2>提现/转出</h2><p>查看可提现金额，首次提现先绑定银行卡或支付宝，提交申请后在提现记录查看处理中、已到账或已驳回状态。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 12, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (SELECT 1 FROM content_article WHERE id = '2067060300000000212');
