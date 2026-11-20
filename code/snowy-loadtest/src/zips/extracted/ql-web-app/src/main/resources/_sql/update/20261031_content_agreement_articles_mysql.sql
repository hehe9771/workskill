-- 协议文章种子：用户服务协议 / 隐私政策 写入内容中心文章（「协议」分类）
-- 运营通过 商城 > 内容中心 > 文章列表（按「协议」分类筛选）维护这两篇协议；
-- 用户端 H5 按「协议」分类名 + 文章标题名称匹配读取，标题即锚定键，请勿改名。
-- 本脚本不新增菜单、不调整菜单结构；API 权限复用现有超管授权
-- （/content/article/*、/content/articlecategory/*，见 archive/20260623_content_article_mysql.sql）。
-- 幂等：分类按名称判存；文章按 ID 与标题双重判存，避免与逻辑删除行主键冲突。
-- 日期：2026-10-31
USE `ql-cloud-ent`;
SET NAMES utf8mb4;

-- ============================================================
-- 「协议」分类（已存在则跳过；与 archive/20260819_gift_identity_claim_agreements_mysql.sql 同源）
-- ============================================================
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

-- ============================================================
-- 用户服务协议（正文迁移自 water agreement.data.ts user 文档，标题为用户端锚定键，不可改名）
-- ============================================================
INSERT INTO content_article (
  id, tenant_id, category_id, title, author, intro, content,
  view_count, banner_show, hot_show, publish_status, sort_code,
  delete_flag, create_time
)
SELECT '2069103100000001003', '-1', @protocol_cat, '用户服务协议', '青蓝平台',
  '青蓝山泉用户服务协议，使用服务前请阅读并理解。',
  '<p><strong>一、服务说明</strong></p><p>本服务用于商品浏览、下单、配送、支付及账户管理。使用服务前，请确认已阅读并理解本协议。</p><p><strong>二、账户与安全</strong></p><p>用户应妥善保管登录凭证，不得将账号用于违法活动。发现异常登录时，请及时修改密码并联系客服。</p><p><strong>三、个人信息保护</strong></p><p>我们遵循合法、正当、必要原则处理个人信息，并采取访问控制、加密和脱敏等保护措施。</p><p><strong>四、联系我们</strong></p><p>如对本协议或个人信息处理有疑问，可通过应用内客服渠道联系我们。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 90, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM content_article WHERE id = '2069103100000001003'
)
AND NOT EXISTS (
  SELECT 1 FROM content_article
  WHERE title IN ('用户服务协议', '《用户服务协议》')
    AND category_id = @protocol_cat
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
);

-- ============================================================
-- 隐私政策（正文迁移自 water agreement.data.ts privacy 文档，标题为用户端锚定键，不可改名）
-- ============================================================
INSERT INTO content_article (
  id, tenant_id, category_id, title, author, intro, content,
  view_count, banner_show, hot_show, publish_status, sort_code,
  delete_flag, create_time
)
SELECT '2069103100000001004', '-1', @protocol_cat, '隐私政策', '青蓝平台',
  '青蓝山泉隐私政策，说明个人信息处理方式与第三方 SDK 披露。',
  '<p><strong>一、服务说明</strong></p><p>本服务用于商品浏览、下单、配送、支付及账户管理。使用服务前，请确认已阅读并理解本协议。</p><p><strong>二、账户与安全</strong></p><p>用户应妥善保管登录凭证，不得将账号用于违法活动。发现异常登录时，请及时修改密码并联系客服。</p><p><strong>三、个人信息保护</strong></p><p>我们遵循合法、正当、必要原则处理个人信息，并采取访问控制、加密和脱敏等保护措施。</p><p><strong>四、账户注册信息及手机号码</strong></p><p>当您使用手机号验证码登录、注册账号功能时，我们收集您主动输入的手机号码用于账号注册、身份核验、登录鉴权、订单消息通知、售后联系。账号存续期间保存，账号注销后按法规要求删除或匿名化处理。</p><p><strong>五、联系我们</strong></p><p>如对本协议或个人信息处理有疑问，可通过应用内客服渠道联系我们。</p><p><strong>六、设备标识与网络信息</strong></p><p>青蓝山泉 App 及集成的消息推送服务会处理以下设备标识与网络信息：MAC 地址、IMEI、ANDROID ID（Android ID，安卓设备标识符）、SSID（Wi-Fi 网络名称）和 BSSID（Wi-Fi 接入点标识）。下面分别说明其用途、收集方式及使用场景。</p><p>MAC 地址、IMEI、ANDROID ID：在 Android 系统允许读取的情况下，应用及集成服务通过系统接口自动获取，用于设备识别、生成或关联设备及推送目标标识，确保订单、配送等业务消息准确发送到相应设备。上述信息的可获取范围受操作系统版本、设备厂商限制及授权状态影响。</p><p>SSID、BSSID：通过系统网络接口由集成服务自动获取，用于识别 Wi-Fi 连接状态及其变化、建立和维护消息推送连接，保障业务消息投递的稳定性。SSID 是网络名称，BSSID 是 Wi-Fi 接入点的标识。</p><p>收集场景：在您同意隐私政策后，应用及相关服务初始化、建立推送通道、连接恢复或网络状态变化时处理上述信息。推送服务运行时，应用处于前台或后台均可能处理维持通知投递所需的设备与网络信息；实际读取受系统接口可用性及授权状态限制。各第三方服务处理的信息在下方对应 SDK 条目中直接列明。</p><p>登录后，应用服务端将设备推送标识（CID）、随机生成的安装标识、设备平台、应用标识及推送环境与当前账号绑定，用于向该账号投递业务通知。随机生成的安装标识保存在本机，不等同于 MAC 地址、IMEI 或 ANDROID ID。</p><p><strong>七、权限使用说明</strong></p><p>相机权限：当您主动使用扫码、拍摄或上传图片等功能时，用于扫描商品、订单和业务二维码，或拍摄您选择提交的图片；通过系统相机接口按需调用，拒绝后对应相机功能不可用。</p><p>通知权限：用于显示订单、配送、转单审批和补货等业务通知。您可以在系统设置中关闭通知权限，关闭后仍可在应用消息中心查看业务通知。关闭通知展示权限不等同于撤回隐私政策同意，也不保证推送 SDK 立即停止运行。</p><p>照片与相册访问：在您主动选择头像、资质、售后等图片，或保存分享海报时，通过系统图片选择、保存接口处理您选中的图片或保存目标文件；需要系统授权时按需申请，拒绝后相应选图或保存功能不可用。</p><p>位置信息：在提供定位的客户端中，仅在您主动使用附近配送站、地图选点等功能并授权后，通过系统定位或地图接口处理经纬度及选定位置，用于查找附近站点、地址选点和配送范围匹配。当前 App 已隐藏地图选点入口，收货地址支持手动选择省市区及填写详细地址。</p><p>设备标识与 Wi-Fi 信息的读取受系统及授权限制。我们不会为取得设备标识而要求您开启与所用功能无关的权限；在未获相应系统授权时，不获取需要该授权的信息。</p><p><strong>八、App 消息通知</strong></p><p>App 使用 DCloud UniApp 与 UniPush 消息推送服务。同意隐私政策后，推送服务使用设备推送标识及运行所需的设备信息建立通知通道；登录后，应用服务端将推送标识、安装标识、设备平台与当前账号绑定，用于发送订单、配送、转单审批和补货通知。</p><p>退出登录时应用解除当前会话的设备绑定。你可以在系统设置中关闭通知权限，关闭后仍可在应用消息中心查看业务通知。推送标识用于通知投递，不作为业务用户编号。</p><p>UniPush 推送功能涉及的 DCloud App 引擎与个推推送 SDK，其提供方、个人信息类型、用途和收集方式分别披露如下。</p><p><strong>九、第三方 SDK：DCloud App 引擎（UniApp）</strong></p><p>提供方：数字天堂（北京）网络技术有限公司。使用目的：提供 App 跨平台运行环境、功能接口支持，以及运行性能和故障排查。</p><p>处理的信息：设备品牌及型号、CPU 类型、屏幕参数、操作系统名称及版本、网络类型、IP 地址、User Agent、设备语言、时区、设备是否为模拟器或已被 root、随机生成的匿名设备标识符；应用名称、包名、版本、AppId、包含的 SDK 信息；报错堆栈、引擎启动时间及内存消耗。</p><p>收集方式及场景：在您同意隐私政策后，App 引擎在启动、运行及出现故障时，通过引擎及系统接口自动处理上述信息，用于运行支持和排查不同设备环境下的性能与故障。DCloud App 引擎的随机匿名设备标识符不等同于 IMEI 或 ANDROID ID。</p><p>隐私政策：https://dcloud.io/license/appprivacy.html。</p><p><strong>十、第三方 SDK：个推推送 SDK（通过 UniPush 集成）</strong></p><p>提供方：每日互动股份有限公司。使用目的：建立和维护消息推送通道，为您投递订单、配送、转单审批和补货等业务通知。</p><p>收集的个人信息：SSID（Wi-Fi 网络名称）、BSSID（Wi-Fi 接入点标识）、ANDROID ID（Android ID，安卓设备标识符）、推送客户端标识（CID）、设备平台、厂商、品牌、型号及系统版本、Wi-Fi 连接信息、运营商信息。在系统接口允许且满足相应授权条件时，推送服务还可能获取 MAC 地址、IMEI，用于设备及推送目标识别。</p><p>信息用途：设备标识及设备信息用于生成、关联和识别推送目标，确保通知准确下发；SSID、BSSID 及 Wi-Fi 连接信息用于识别网络连接与变化、维护推送通道，提升通知投递的稳定性。</p><p>收集方式及场景：在您同意隐私政策后，SDK 在初始化、注册推送标识、建立或恢复连接及网络状态变化时，通过系统设备和网络接口自动获取相关信息，并通过网络传输给推送服务提供方处理。为接收业务通知，推送服务可能在 App 前台或后台运行，信息读取仍受操作系统和授权限制。</p><p>通知及账号关联：App 登录后将 CID、安装标识及设备平台与当前账号绑定；退出登录时解除当前会话的设备绑定。您可以在系统设置中管理通知展示权限，并通过应用内客服渠道提出个人信息处理相关请求。</p><p>隐私政策：https://www.getui.com/privacy。</p><p><strong>十一、第三方 SDK：支付宝支付</strong></p><p>在 App 中选择支付宝并确认付款后，我们通过支付宝支付 SDK 提交该笔交易的订单信息，用于完成付款和查询支付结果。支付宝按其隐私政策处理支付过程中所需的交易及设备信息。</p><p>应用以服务端确认的支付结果更新订单状态。支付宝支付 SDK 的个人信息处理说明请参阅：https://render.alipay.com/p/c/k2cx0tg8。</p>',
  0, 'NO', 'NO', 'PUBLISHED', 91, 'NOT_DELETE', NOW()
WHERE NOT EXISTS (
  SELECT 1 FROM content_article WHERE id = '2069103100000001004'
)
AND NOT EXISTS (
  SELECT 1 FROM content_article
  WHERE title IN ('隐私政策', '《隐私政策》')
    AND category_id = @protocol_cat
    AND IFNULL(delete_flag, 'NOT_DELETE') = 'NOT_DELETE'
);
