/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.config;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.spring.SpringUtil;
import cn.hutool.json.JSONUtil;
import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayConstants;
import com.github.binarywang.wxpay.config.WxPayConfig;
import com.ijpay.alipay.AliPayApiConfig;
import com.ijpay.alipay.AliPayApiConfigKit;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.lang.NonNull;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import vip.ql.common.exception.CommonException;
import vip.ql.dev.api.DevConfigApi;
import vip.ql.pay.core.wx.WxPayApi;
import vip.ql.pay.core.wx.WxPayApiConfigKit;

/**
 * 支付相关配置
 *
 * @author xuyuxiang
 **/
@Configuration
public class PayConfigure implements WebMvcConfigurer{

    /** 支付宝支付相关配置，公钥证书模式 */
    // 应用编号
    private static final String QL_PAY_ALI_APP_ID_KEY = "QL_PAY_ALI_APP_ID";
    // 应用私钥
    private static final String QL_PAY_ALI_PRIVATE_KEY_KEY = "QL_PAY_ALI_PRIVATE_KEY";
    // 商家用户id
    private static final String QL_API_ALI_MCH_USER_ID_KEY = "QL_PAY_ALI_MCH_USER_ID";
    // 支付宝公钥证书
    private static final String QL_PAY_ALI_CERT_PATH_KEY = "QL_PAY_ALI_CERT_PATH";
    // 支付宝根证书路径
    private static final String QL_PAY_ALI_ROOT_CERT_PATH_KEY = "QL_PAY_ALI_ROOT_CERT_PATH";
    // 应用公钥证书路径
    private static final String QL_PAY_ALI_APP_CERT_PATH_KEY = "QL_PAY_ALI_APP_CERT_PATH";
    // 支付宝支付网关
    private static final String QL_PAY_ALI_SERVER_URL_KEY = "QL_PAY_ALI_SERVER_URL";
    // 支付回调地址
    private static final String QL_PAY_ALI_NOTIFY_URL_KEY = "QL_PAY_ALI_NOTIFY_URL";

    /** 微信相关配置 */
    // 应用编号
    private static final String QL_PAY_WX_APP_ID_KEY = "QL_PAY_WX_APP_ID";
    // 公众号AppSecret
    private static final String QL_PAY_WX_APP_SECRET_KEY = "QL_PAY_WX_APP_SECRET";
    // 商户号
    private static final String QL_PAY_WX_MCH_ID_KEY = "QL_PAY_WX_MCH_ID";
    // 商户V2密钥
    private static final String QL_PAY_WX_MCH_KEY_KEY = "QL_PAY_WX_MCH_KEY";
    // p12证书
    private static final String QL_PAY_WX_KEY_PATH_KEY = "QL_PAY_WX_KEY_PATH";
    // pub_key.pem证书
    private static final String QL_PAY_WX_PUB_KEY_PATH_KEY = "QL_PAY_WX_PUB_KEY_PATH";
    // 公钥ID
    private static final String QL_PAY_WX_PUB_KEY_ID_KEY = "QL_PAY_WX_PUB_KEY_ID";
    // apiclient_key.pem证书
    private static final String QL_PAY_WX_PRIVATE_KEY_PATH_KEY = "QL_PAY_WX_PRIVATE_KEY_PATH";
    // apiclient_cert.pem证书
    private static final String QL_PAY_WX_PRIVATE_CERT_PATH_KEY = "QL_PAY_WX_PRIVATE_CERT_PATH";
    // API V3证书序列号值
    private static final String QL_PAY_WX_CERT_SERIAL_NO_KEY = "QL_PAY_WX_CERT_SERIAL_NO";
    // API V3秘钥值
    private static final String QL_PAY_WX_API_V3_KEY_KEY = "QL_PAY_WX_API_V3_KEY";
    // 支付回调地址
    private static final String QL_PAY_WX_NOTIFY_URL_KEY = "QL_PAY_WX_NOTIFY_URL";
    // 退款回调地址
    private static final String QL_PAY_WX_REFUND_NOTIFY_URL_KEY = "QL_PAY_WX_REFUND_NOTIFY_URL";

    private static final String ALI_DEFAULT_SERVER_URL = "https://openapi.alipay.com/gateway.do";

    private static final String WX_NOTIFY_PATH_SUFFIX = "/notifyUrl";

    private static final String WX_REFUND_NOTIFY_PATH_SUFFIX = "/refundNotifyUrl";

    /**
     * 添加支付拦截器
     *
     * @author xuyuxiang
     * @date 2026/7/7 10:27
     **/
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest httpServletRequest,
                                     @NonNull HttpServletResponse httpServletResponse,
                                     @NonNull Object handler) {
                if (HandlerMethod.class.equals(handler.getClass())) {
                    // 缓存支付宝支付配置
                    AliPayApiConfig aliPayApiConfig = getAliPayApiConfig();
                    AliPayApiConfigKit.setThreadLocalAliPayApiConfig(aliPayApiConfig);
                    return true;
                }
                return false;
            }
        }).addPathPatterns("/pay/ali/**");
        registry.addInterceptor(new HandlerInterceptor() {
            @Override
            public boolean preHandle(@NonNull HttpServletRequest httpServletRequest,
                                     @NonNull HttpServletResponse httpServletResponse,
                                     @NonNull Object handler) {
                if (HandlerMethod.class.equals(handler.getClass())) {
                    // 缓存微信支付配置
                    WxPayConfig wxPayApiConfig = getWxPayApiConfig();
                    WxPayApiConfigKit.setThreadLocalWxPayConfig(wxPayApiConfig);
                    return true;
                }
                return false;
            }
        }).addPathPatterns("/pay/wx/**");
    }

    /**
     * 获取支付宝支付配置
     *
     * @author xuyuxiang
     * @date 2026/8/16 10:12
     **/
    public static AliPayApiConfig getAliPayApiConfig() {
        DevConfigApi devConfigApi = SpringUtil.getBean(DevConfigApi.class);
        String appId = devConfigApi.getValueByKey(QL_PAY_ALI_APP_ID_KEY);
        if(ObjectUtil.isEmpty(appId)) {
            throw new CommonException("支付宝支付参数未正确配置：应用ID为空");
        }
        String privateKey = devConfigApi.getValueByKey(QL_PAY_ALI_PRIVATE_KEY_KEY);
        if(ObjectUtil.isEmpty(privateKey)) {
            throw new CommonException("支付宝支付参数未正确配置：应用私钥为空");
        }
        // 仅商家账户余额查询使用，非必填
        String mchUserId = devConfigApi.getValueByKey(QL_API_ALI_MCH_USER_ID_KEY);
        String appCertPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_ALI_APP_CERT_PATH_KEY), ".crt");
        if(ObjectUtil.isEmpty(appCertPath)) {
            throw new CommonException("支付宝支付参数未正确配置：未上传应用公钥证书");
        }
        String certPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_ALI_CERT_PATH_KEY), ".crt");
        if(ObjectUtil.isEmpty(certPath)) {
            throw new CommonException("支付宝支付参数未正确配置：未上传支付宝公钥证书");
        }
        String rootCertPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_ALI_ROOT_CERT_PATH_KEY), ".crt");
        if(ObjectUtil.isEmpty(rootCertPath)) {
            throw new CommonException("支付宝支付参数未正确配置：未上传支付宝根证书");
        }
        String serverUrl = StrUtil.blankToDefault(devConfigApi.getValueByKey(QL_PAY_ALI_SERVER_URL_KEY), ALI_DEFAULT_SERVER_URL);
        String notifyUrl = devConfigApi.getValueByKey(QL_PAY_ALI_NOTIFY_URL_KEY);
        if(ObjectUtil.isEmpty(notifyUrl)) {
            throw new CommonException("支付宝支付参数未正确配置：支付回调地址为空");
        }
        try {
            return AliPayApiConfig.builder().setAppId(StrUtil.trim(appId))
                    .setPrivateKey(StrUtil.cleanBlank(privateKey.replaceAll("-----(BEGIN|END)[A-Z ]*-----", "")))
                    .setAliPayCertPath(certPath)
                    .setAliPayRootCertPath(rootCertPath)
                    .setAppCertPath(appCertPath)
                    .setCharset(CharsetUtil.UTF_8)
                    .setServiceUrl(serverUrl)
                    .setSignType(AlipayConstants.SIGN_TYPE_RSA2)
                    .setExParams(JSONUtil.createObj().set("mchUserId", mchUserId).set("notifyUrl", notifyUrl))
                    .buildByCert();
        } catch (AlipayApiException alipayApiException) {
            throw new CommonException("支付宝支付参数配置存在错误，原因：{}", alipayApiException.getMessage());
        }
    }

    /**
     * 只读微信 AppID，供扫码富等通道下单使用，不校验证书和密钥。
     */
    public static String getWxAppId() {
        DevConfigApi devConfigApi = SpringUtil.getBean(DevConfigApi.class);
        return StrUtil.trim(devConfigApi.getValueByKey(QL_PAY_WX_APP_ID_KEY));
    }

    /**
     * 获取微信支付配置
     *
     * @author xuyuxiang
     * @date 2026/7/29 18:36
     **/
    public static WxPayConfig getWxPayApiConfig() {
        DevConfigApi devConfigApi = SpringUtil.getBean(DevConfigApi.class);
        String appId = devConfigApi.getValueByKey(QL_PAY_WX_APP_ID_KEY);
        if(ObjectUtil.isEmpty(appId)) {
            throw new CommonException("微信支付参数未正确配置：AppID为空");
        }
        String appSecret = devConfigApi.getValueByKey(QL_PAY_WX_APP_SECRET_KEY);
        if(ObjectUtil.isEmpty(appSecret)) {
            throw new CommonException("微信支付参数未正确配置：AppSecret为空");
        }
        String mchId = devConfigApi.getValueByKey(QL_PAY_WX_MCH_ID_KEY);
        if(ObjectUtil.isEmpty(mchId)) {
            throw new CommonException("微信支付参数未正确配置：商户号为空");
        }
        String apiV3Key = devConfigApi.getValueByKey(QL_PAY_WX_API_V3_KEY_KEY);
        if(ObjectUtil.isEmpty(apiV3Key)) {
            throw new CommonException("微信支付参数未正确配置：APIv3密钥为空");
        }
        String privateKeyPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_WX_PRIVATE_KEY_PATH_KEY), ".pem");
        if(ObjectUtil.isEmpty(privateKeyPath)) {
            throw new CommonException("微信支付参数未正确配置：未上传商户私钥 apiclient_key.pem");
        }
        String privateCertPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_WX_PRIVATE_CERT_PATH_KEY), ".pem");
        if(ObjectUtil.isEmpty(privateCertPath)) {
            throw new CommonException("微信支付参数未正确配置：未上传商户证书 apiclient_cert.pem");
        }
        String certSerialNo = devConfigApi.getValueByKey(QL_PAY_WX_CERT_SERIAL_NO_KEY);
        if(ObjectUtil.isEmpty(certSerialNo)) {
            certSerialNo = PayCertFileResolver.readCertSerialNo(privateCertPath);
        }
        // 微信支付公钥模式；未上传时由 SDK 用 APIv3 密钥自动下载平台证书
        String pubKeyPath = PayCertFileResolver.toLocalPath(devConfigApi.getValueByKey(QL_PAY_WX_PUB_KEY_PATH_KEY), ".pem");
        String pubKeyId = devConfigApi.getValueByKey(QL_PAY_WX_PUB_KEY_ID_KEY);
        if(ObjectUtil.isNotEmpty(pubKeyPath) && ObjectUtil.isEmpty(pubKeyId)) {
            throw new CommonException("微信支付参数未正确配置：已上传微信支付公钥，但公钥ID为空");
        }
        String notifyUrl = devConfigApi.getValueByKey(QL_PAY_WX_NOTIFY_URL_KEY);
        if(ObjectUtil.isEmpty(notifyUrl)) {
            throw new CommonException("微信支付参数未正确配置：支付回调地址为空");
        }
        String refundNotifyUrl = devConfigApi.getValueByKey(QL_PAY_WX_REFUND_NOTIFY_URL_KEY);
        if(ObjectUtil.isEmpty(refundNotifyUrl)) {
            refundNotifyUrl = StrUtil.removeSuffix(StrUtil.trim(notifyUrl), WX_NOTIFY_PATH_SUFFIX) + WX_REFUND_NOTIFY_PATH_SUFFIX;
        }
        // V2 密钥与 p12 证书仅旧版付款码接口使用，非必填
        String mchKey = devConfigApi.getValueByKey(QL_PAY_WX_MCH_KEY_KEY);
        String keyPath = devConfigApi.getValueByKey(QL_PAY_WX_KEY_PATH_KEY);
        try {
            WxPayConfig wxPayConfig = new WxPayConfig();
            wxPayConfig.setAppId(StrUtil.trim(appId));
            wxPayConfig.setMchId(StrUtil.trim(mchId));
            wxPayConfig.setApiV3Key(StrUtil.trim(apiV3Key));
            wxPayConfig.setPrivateKeyPath(privateKeyPath);
            wxPayConfig.setPrivateCertPath(privateCertPath);
            wxPayConfig.setCertSerialNo(StrUtil.trim(certSerialNo));
            if(ObjectUtil.isNotEmpty(pubKeyPath)) {
                wxPayConfig.setPublicKeyPath(pubKeyPath);
                wxPayConfig.setPublicKeyId(StrUtil.trim(pubKeyId));
            }
            if(ObjectUtil.isNotEmpty(mchKey)) {
                wxPayConfig.setMchKey(StrUtil.trim(mchKey));
            }
            if(ObjectUtil.isNotEmpty(keyPath)) {
                wxPayConfig.setKeyPath(StrUtil.trim(keyPath));
            }
            wxPayConfig.setNotifyUrl(StrUtil.trim(notifyUrl));
            // 微信配置微信公众号AppSecret，此处设置到WxPayApi的属性
            WxPayApi.WX_WP_APP_SECRET = appSecret;
            // 微信配置无退款回调地址，此处设置到WxPayApi的属性
            WxPayApi.REFUND_NOTIFY_URL = refundNotifyUrl;
            return wxPayConfig;
        } catch (Exception exception) {
            throw new CommonException("微信支付参数配置存在错误，原因：{}", exception.getMessage());
        }
    }

}
