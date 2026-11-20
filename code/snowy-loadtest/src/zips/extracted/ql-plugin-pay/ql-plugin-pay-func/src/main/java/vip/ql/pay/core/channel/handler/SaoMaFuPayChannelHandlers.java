/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.config.PayConfigure;
import vip.ql.pay.core.util.SaoMaFuCryptoUtils;
import vip.ql.pay.core.wx.WxPayApiConfigKit;
import vip.ql.pay.modular.wx.service.PayWxService;
import vip.ql.pay.core.util.SaoMaFuNotifyParser;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * 扫码富（DES+SHA256），对齐线上 SaoMaFu 协议
 *
 * @author lyq
 */
abstract class AbstractSaoMaFuPayChannelHandler implements PayChannelHandler {

    static final String PLUGIN_CODE = "SAOMAFU";

    @Resource
    protected PayChannelRoutingService routingService;
    @Lazy
    @Resource
    protected PayOrderService payOrderService;
    @Resource
    protected PayRefundApplyHelper payRefundApplyHelper;
    @Lazy
    @Resource
    protected PayWxService payWxService;

    protected abstract String productCapability();

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, PLUGIN_CODE);
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        String payUrl = StrUtil.blankToDefault(cfg.getStr("pay_url"), "https://smf.jingweitech.cn:8443/api/trade/cashierOrder.html");
        String msgKey = msgKey(cfg);
        String signKey = signKey(cfg);
        if (StrUtil.hasBlank(msgKey, signKey)) {
            throw new CommonException("扫码富未配置 msgKey/signKey");
        }
        JSONObject biz = JSONUtil.createObj()
                .set("mercCode", StrUtil.blankToDefault(cfg.getStr("mercCode"), route.getMerchant().getMchId()))
                .set("outTradeNo", payOrder.getOutTradeNo())
                .set("orderAmount", payOrder.getOrderAmount())
                .set("termIp", param == null ? null : param.getClientIp())
                .set("notifyUrl", StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url")))
                .set("tradeDesc", StrUtil.blankToDefault(payOrder.getSubject(), "订单支付"))
                .set("productCapability", productCapability())
                .set("clientType", resolveClientType(cfg, param));
        if (StrUtil.isBlank(biz.getStr("termIp"))) {
            throw new CommonException("终端IP不能为空");
        }
        String openId = resolveOpenId(param, productCapability());
        if (StrUtil.isNotBlank(openId)) {
            biz.set("openId", openId);
        }
        if ("WECHAT_JS_PAY".equals(productCapability())) {
            String appId = resolveWechatAppId(cfg, PayConfigure.getWxAppId());
            if (StrUtil.isBlank(appId)) {
                throw new CommonException("扫码富微信支付未配置 appId");
            }
            biz.set("appId", appId);
        }

        String plain = biz.toString();
        Map<String, String> envelope = buildSignedEnvelope(cfg,
                StrUtil.blankToDefault(cfg.getStr("platformMercCode"), route.getMerchant().getMchId()),
                plain, IdUtil.fastSimpleUUID(), signKey, msgKey);

        String respBody = HttpRequest.post(payUrl)
                .body(JSONUtil.toJsonStr(envelope))
                .contentType("application/json")
                .timeout(20000)
                .execute()
                .body();
        JSONObject resp = decryptResponse(respBody, msgKey, signKey);
        assertCashierAccepted(resp);

        String thirdNo = StrUtil.blankToDefault(resp.getStr("orderNo"), resp.getStr("thirdTradeNo"));
        if (StrUtil.isBlank(thirdNo)) {
            thirdNo = payOrder.getOutTradeNo();
        }
        payOrder.setChannelCode(PLUGIN_CODE);
        payOrder.setFeeRate(route.getFeeRate() == null ? java.math.BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(thirdNo);
        payOrder.setRequestRaw(plain);
        payOrder.setPayBody(resp.toString());
        payOrderService.updateById(payOrder);

        String attach = resp.getStr("attach");
        JSONObject js = null;
        if (StrUtil.isNotBlank(attach) && JSONUtil.isTypeJSON(attach)) {
            js = JSONUtil.parseObj(attach);
        }
        if (js != null) {
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("JSAPI")
                    .appId(js.getStr("appId"))
                    .timeStamp(js.getStr("timeStamp"))
                    .nonceStr(js.getStr("nonceStr"))
                    .packageValue(js.getStr("package"))
                    .signType(js.getStr("signType", "MD5"))
                    .paySign(js.getStr("paySign"))
                    .rawBody(resp.toString())
                    .thirdTradeNo(thirdNo)
                    .channelCode(PLUGIN_CODE)
                    .merchantId(route.getMerchant().getMchId())
                    .build();
        }
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType("RAW")
                .rawBody(resp.toString())
                .payUrl(resp.getStr("payUrl", attach))
                .thirdTradeNo(thirdNo)
                .channelCode(PLUGIN_CODE)
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        return SaoMaFuNotifyParser.parse(body, msgKey(cfg), signKey(cfg), platform());
    }

    @Override
    public PayChannelNotifyResult parseRefundNotify(String body) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        return SaoMaFuNotifyParser.parseRefund(body, msgKey(cfg), signKey(cfg), platform());
    }

    /**
     * 退款。URL 只读 cfg.refund_url，不要硬编码生产 jingwei 域名。
     * 2.0 jingwei cashierRefund 路径：api/trade/cashierRefund.html（历史亦见 api/trade/refund.html），
     * 完整地址写入 plugin_config.refund_url。
     */
    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String refundUrl = cfg.getStr("refund_url");
        if (StrUtil.isBlank(refundUrl)) {
            throw new CommonException("扫码富未配置 refund_url");
        }
        String msgKey = msgKey(cfg);
        String signKey = signKey(cfg);
        if (StrUtil.hasBlank(msgKey, signKey)) {
            throw new CommonException("扫码富未配置 msgKey/signKey");
        }
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            String plain = buildRefundPlain(payOrder, refundNo, refundAmount, cfg).toString();
            Map<String, String> envelope = buildSignedEnvelope(cfg,
                    StrUtil.blankToDefault(cfg.getStr("platformMercCode"), payOrder.getMerchantId()),
                    plain, IdUtil.fastSimpleUUID(), signKey, msgKey);
            persistReq.accept(JSONUtil.toJsonStr(envelope));
            String respBody = HttpRequest.post(refundUrl)
                    .body(JSONUtil.toJsonStr(envelope))
                    .contentType("application/json")
                    .timeout(20000)
                    .execute()
                    .body();
            JSONObject resp = decryptResponse(respBody, msgKey, signKey);
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.success = isRefundSuccess(resp);
            result.pending = isRefundPending(resp);
            result.tradeNo = resp.getStr("refundNo", resp.getStr("orderNo", refundNo));
            result.reqRaw = JSONUtil.toJsonStr(envelope);
            result.respRaw = respBody;
            return result;
        });
    }

    @Override
    public void close(PayOrder payOrder) {
        if (!PayOrderPayStatusEnum.isPendingPayStatus(payOrder.getPayStatus())) {
            return;
        }
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String closeUrl = cfg.getStr("close_url");
        if (StrUtil.isNotBlank(closeUrl)) {
            String msgKey = msgKey(cfg);
            String signKey = signKey(cfg);
            if (StrUtil.hasBlank(msgKey, signKey)) {
                throw new CommonException("扫码富未配置 msgKey/signKey");
            }
            JSONObject plainObj = JSONUtil.createObj()
                    .set("mercCode", StrUtil.blankToDefault(cfg.getStr("mercCode"), payOrder.getMerchantId()))
                    .set("outTradeNo", payOrder.getOutTradeNo());
            if (StrUtil.isNotBlank(payOrder.getThirdTradeNo())) {
                plainObj.set("payOrderNo", payOrder.getThirdTradeNo());
            }
            Map<String, String> envelope = buildSignedEnvelope(cfg,
                    StrUtil.blankToDefault(cfg.getStr("platformMercCode"), payOrder.getMerchantId()),
                    plainObj.toString(), IdUtil.fastSimpleUUID(), signKey, msgKey);
            String respBody = HttpRequest.post(closeUrl)
                    .body(JSONUtil.toJsonStr(envelope))
                    .contentType("application/json")
                    .timeout(15000)
                    .execute()
                    .body();
            JSONObject resp = decryptResponse(respBody, msgKey, signKey);
            if (!isCloseSuccess(resp)) {
                throw new CommonException("扫码富关单失败：{}",
                        StrUtil.blankToDefault(resp.getStr("respMsg"),
                                StrUtil.blankToDefault(respBody, resp.toString())));
            }
        }
    }

    @Override
    public String notifySuccessResponse() {
        return "{\"code\":\"0000\",\"msg\":\"成功\"}";
    }

    @Override
    public String notifyFailResponse() {
        return "{\"code\":\"9999\",\"msg\":\"失败\"}";
    }

    public static JSONObject buildRefundPlain(PayOrder order, String refundNo, String refundAmount, JSONObject cfg) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        String mercCode = StrUtil.blankToDefault(safeCfg.getStr("mercCode"),
                order == null ? null : order.getMerchantId());
        JSONObject biz = JSONUtil.createObj()
                .set("mercCode", mercCode)
                .set("payOrderNo", order == null ? null : order.getOutTradeNo())
                .set("outTradeNo", refundNo)
                .set("refundAmount", refundAmount);
        String notifyUrl = StrUtil.blankToDefault(safeCfg.getStr("refund_notify_url"), safeCfg.getStr("notify_url"));
        if (StrUtil.isNotBlank(notifyUrl)) {
            biz.set("notifyUrl", notifyUrl);
        }
        return biz;
    }

    /**
     * 与下单同一套信封：先用明文 reqData 做 SHA256 签名，再 DES 加密 reqData。
     */
    public static Map<String, String> buildSignedEnvelope(JSONObject cfg, String platformMercCode,
                                                          String plain, String nonce, String signKey, String msgKey) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        Map<String, String> envelope = new HashMap<>();
        envelope.put("charset", "UTF-8");
        envelope.put("version", StrUtil.blankToDefault(safeCfg.getStr("version"), "1.0"));
        // 扫码富校验签名算法、加密算法长度不超过 2 位：01=SHA256，01=DES
        envelope.put("signType", "01");
        envelope.put("encType", "01");
        envelope.put("platformMercCode", platformMercCode);
        envelope.put("nonce", nonce);
        envelope.put("reqData", plain);
        envelope.put("sign", SaoMaFuCryptoUtils.signEnvelope(envelope, signKey));
        envelope.put("reqData", SaoMaFuCryptoUtils.desEncryptBase64(plain, msgKey));
        return envelope;
    }

    public static boolean isRefundSuccess(JSONObject resp) {
        String status = refundStatus(resp);
        return "REQUEST_SUCCESS".equalsIgnoreCase(status)
                || "SUCCESS".equalsIgnoreCase(status)
                || "0000".equals(status);
    }

    public static boolean isRefundPending(JSONObject resp) {
        if (isRefundSuccess(resp)) {
            return false;
        }
        String status = refundStatus(resp);
        return "PROCESSING".equalsIgnoreCase(status)
                || "REQUEST_ACCEPT".equalsIgnoreCase(status)
                || "PENDING".equalsIgnoreCase(status);
    }

    static boolean isCloseSuccess(JSONObject resp) {
        String status = refundStatus(resp);
        return "SUCCESS".equalsIgnoreCase(status)
                || "REQUEST_SUCCESS".equalsIgnoreCase(status)
                || "0000".equals(status)
                || "CLOSED".equalsIgnoreCase(status);
    }

    static JSONObject decryptResponse(String respBody, String msgKey, String signKey) {
        JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody)
                : JSONUtil.createObj().set("raw", respBody);
        String respSign = resp.getStr("sign");
        String dataField = StrUtil.isNotBlank(resp.getStr("respData")) ? "respData" : "reqData";
        String respDataCipher = resp.getStr(dataField);
        if (StrUtil.isBlank(respDataCipher) || StrUtil.isBlank(msgKey)) {
            return resp;
        }
        String decrypted = SaoMaFuCryptoUtils.desDecryptBase64(respDataCipher, msgKey);
        Map<String, String> respEnv = new HashMap<>();
        resp.forEach((k, v) -> {
            if (v != null) {
                respEnv.put(k, String.valueOf(v));
            }
        });
        respEnv.put(dataField, decrypted);
        if (StrUtil.isNotBlank(signKey)) {
            boolean verified;
            try {
                verified = SaoMaFuCryptoUtils.verifyEnvelope(respEnv, signKey, respSign);
            } catch (RuntimeException ex) {
                throw new CommonException("扫码富响应验签失败");
            }
            if (!verified) {
                throw new CommonException("扫码富响应验签失败");
            }
        }
        return JSONUtil.isTypeJSON(decrypted) ? JSONUtil.parseObj(decrypted) : resp;
    }

    /**
     * 小程序只传登录 code。已有 openId 直接用，否则用 code 向微信换 openId。
     */
    private String resolveOpenId(PayPrepareParam param, String productCapability) {
        if (param != null && StrUtil.isNotBlank(param.getOpenId())) {
            return param.getOpenId().trim();
        }
        if (!"WECHAT_JS_PAY".equals(productCapability)) {
            return null;
        }
        if (param == null || StrUtil.isBlank(param.getCode())) {
            throw new CommonException("扫码富小程序支付需要 code 或 openId");
        }
        WxPayApiConfigKit.setThreadLocalWxPayConfig(PayConfigure.getWxPayApiConfig());
        return payWxService.resolveMiniProgramOpenId(param.getCode());
    }

    /**
     * 通道配置里的 appId 优先；没有则用微信支付配置的 AppID。
     */
    static String resolveWechatAppId(JSONObject cfg, String wxAppId) {
        String fromChannel = cfg == null ? null : cfg.getStr("appId");
        return StrUtil.blankToDefault(fromChannel, StrUtil.trim(wxAppId));
    }

    /**
     * 公众号 mp 用 PUBLIC，小程序 wx 用 MINI。通道配置里的 clientType 优先。
     */
    static String resolveClientType(JSONObject cfg, PayPrepareParam param) {
        if (cfg != null && StrUtil.isNotBlank(cfg.getStr("clientType"))) {
            return cfg.getStr("clientType");
        }
        String source = param == null ? "wx" : StrUtil.blankToDefault(param.getPaySource(), "wx");
        if ("mp".equalsIgnoreCase(source)) {
            return "PUBLIC";
        }
        return "MINI";
    }

    /**
     * 通道明确拒绝时不能当成调起成功。没有 attach 的 PAY* 错误会让前端拿不到支付参数。
     */
    static void assertCashierAccepted(JSONObject resp) {
        if (resp == null) {
            throw new CommonException("扫码富下单失败");
        }
        String code = resp.getStr("respCode");
        if (StrUtil.isBlank(code) || isAcceptedRespCode(code) || StrUtil.isNotBlank(resp.getStr("attach"))) {
            return;
        }
        throw new CommonException(StrUtil.blankToDefault(resp.getStr("respMsg"), "扫码富下单失败"));
    }

    static boolean isAcceptedRespCode(String code) {
        return "0000".equals(code)
                || "SUCCESS".equalsIgnoreCase(code)
                || "REQUEST_SUCCESS".equalsIgnoreCase(code);
    }

    static String msgKey(JSONObject cfg) {
        return cfg.getStr("msgKey", cfg.getStr("smfMessageKey"));
    }

    static String signKey(JSONObject cfg) {
        return cfg.getStr("signKey", cfg.getStr("smfSignKey"));
    }

    private static String refundStatus(JSONObject resp) {
        if (resp == null) {
            return null;
        }
        return StrUtil.blankToDefault(resp.getStr("refundStatus"),
                StrUtil.blankToDefault(resp.getStr("respCode"),
                        StrUtil.blankToDefault(resp.getStr("code"), resp.getStr("payStatus"))));
    }
}

@Component
class SaoMaFuPayChannelHandler extends AbstractSaoMaFuPayChannelHandler {
    @Override
    public String platform() {
        return PayPlatformEnum.SAOMAFU.getValue();
    }

    @Override
    protected String productCapability() {
        return "WECHAT_JS_PAY";
    }
}

@Component
class SaoMaFuAliPayChannelHandler extends AbstractSaoMaFuPayChannelHandler {
    @Override
    public String platform() {
        return PayPlatformEnum.SAOMAFU_ALI.getValue();
    }

    @Override
    protected String productCapability() {
        return "ALIPAY_JS_PAY";
    }
}
