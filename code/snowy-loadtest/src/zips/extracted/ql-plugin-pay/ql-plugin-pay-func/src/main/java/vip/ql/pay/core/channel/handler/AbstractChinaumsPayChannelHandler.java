/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.config.PayConfigure;
import vip.ql.pay.core.util.ChinaUmsAuthUtils;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.core.wx.WxPayApiConfigKit;
import vip.ql.pay.modular.wx.service.PayWxService;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 银联商务公共协议：OPEN-BODY-SIG 下单 / 退款 / 关单。CHINAUMS 历史码与 CHINAUMS_YSF 共用。
 *
 * @author lyq
 */
public abstract class AbstractChinaumsPayChannelHandler implements PayChannelHandler {

    static final String PLUGIN_CODE = "CHINAUMS";

    private static final DateTimeFormatter REQ_TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter AUTH_TS = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final Pattern AUTH_FIELD = Pattern.compile(
            "(?i)(AppId|Timestamp|Nonce|Signature)\\s*=\\s*\"([^\"]*)\"");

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

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, PLUGIN_CODE);
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        String payUrl = StrUtil.trim(cfg.getStr("pay_url"));
        String appId = cfg.getStr("appId");
        String appKey = cfg.getStr("appKey");
        if (StrUtil.hasBlank(payUrl, appId, appKey)) {
            throw new CommonException("银联商务未配置 pay_url/appId/appKey");
        }
        String tradeType = resolveTradeType(cfg, platform());
        LocalDateTime now = LocalDateTime.now();
        JSONObject req = JSONUtil.createObj()
                .set("requestTimestamp", now.format(REQ_TS))
                .set("merOrderId", merOrderId(cfg.getStr("sysCode"), payOrder.getOutTradeNo(), payOrder.getId()))
                .set("mid", route.getMerchant().getMchId())
                .set("tid", StrUtil.blankToDefault(cfg.getStr("tid"), route.getMerchant().getMchId()))
                .set("totalAmount", new BigDecimal(payOrder.getOrderAmount()).movePointRight(2).intValue())
                .set("subAppId", cfg.getStr("subAppId"))
                .set("instMid", cfg.getStr("instMid"))
                .set("tradeType", tradeType)
                .set("invokeScene", cfg.getStr("invokeScene"))
                .set("notifyUrl", StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url")));
        String subOpenId = resolveSubOpenId(param, tradeType);
        if (StrUtil.isNotBlank(subOpenId)) {
            req.set("subOpenId", subOpenId);
        }
        String body = req.toString();
        String auth = ChinaUmsAuthUtils.buildAuthorization(appId, appKey, now.format(AUTH_TS),
                ChinaUmsAuthUtils.newNonce(), body);
        String respBody = HttpRequest.post(payUrl)
                .header("Authorization", auth)
                .body(body)
                .contentType("application/json")
                .timeout(20000)
                .execute()
                .body();
        JSONObject resp = JSONUtil.parseObj(respBody);
        String errCode = resp.getStr("errCode");
        if (!StrUtil.equalsAnyIgnoreCase(errCode, "SUCCESS", "0000")) {
            throw new CommonException("银联商务下单失败：{}", resp);
        }
        String seqId = resp.getStr("seqId");
        payOrder.setChannelCode(PLUGIN_CODE);
        payOrder.setFeeRate(route.getFeeRate() == null ? BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(seqId);
        payOrder.setRequestRaw(body);
        payOrder.setPayBody(resp.toString());
        payOrderService.updateById(payOrder);

        JSONObject mini = resp.getJSONObject("miniPayRequest");
        if (mini == null) {
            mini = resp.getJSONObject("jsPayRequest");
        }
        if (mini != null) {
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("JSAPI")
                    .appId(mini.getStr("appId"))
                    .timeStamp(mini.getStr("timeStamp"))
                    .nonceStr(mini.getStr("nonceStr"))
                    .packageValue(mini.getStr("package"))
                    .signType(mini.getStr("signType"))
                    .paySign(mini.getStr("paySign"))
                    .rawBody(resp.toString())
                    .thirdTradeNo(seqId)
                    .channelCode(PLUGIN_CODE)
                    .merchantId(route.getMerchant().getMchId())
                    .build();
        }
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType("RAW")
                .rawBody(resp.toString())
                .thirdTradeNo(seqId)
                .channelCode(PLUGIN_CODE)
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        return parseNotifyInternal(body, null);
    }

    @Override
    public PayChannelNotifyResult parseNotifyWithAuthorization(String body, String authorization) {
        return parseNotifyInternal(body, authorization);
    }

    @Override
    public String notifySuccessResponse() {
        return "SUCCESS";
    }

    @Override
    public void sync(PayOrder payOrder) {
        if (payOrder == null || StrUtil.hasBlank(payOrder.getOutTradeNo(), payOrder.getMerchantId())) {
            return;
        }
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String queryUrl = StrUtil.trim(cfg.getStr("query_url"));
        if (StrUtil.isBlank(queryUrl)) {
            String payUrl = StrUtil.trim(cfg.getStr("pay_url"));
            queryUrl = StrUtil.isBlank(payUrl) ? "" : payUrl.replace("wx/unified-order", "query");
            if (StrUtil.isBlank(queryUrl) || queryUrl.equals(payUrl)) {
                return;
            }
        }
        String appId = cfg.getStr("appId");
        String appKey = cfg.getStr("appKey");
        if (StrUtil.hasBlank(appId, appKey)) {
            return;
        }
        try {
            LocalDateTime now = LocalDateTime.now();
            JSONObject req = JSONUtil.createObj()
                    .set("requestTimestamp", now.format(REQ_TS))
                    .set("merOrderId", merOrderId(cfg.getStr("sysCode"), payOrder.getOutTradeNo(), payOrder.getId()))
                    .set("mid", payOrder.getMerchantId())
                    .set("tid", StrUtil.blankToDefault(cfg.getStr("tid"), payOrder.getMerchantId()))
                    .set("instMid", cfg.getStr("instMid"));
            String reqBody = req.toString();
            String auth = ChinaUmsAuthUtils.buildAuthorization(appId, appKey, now.format(AUTH_TS),
                    ChinaUmsAuthUtils.newNonce(), reqBody);
            String respBody = HttpRequest.post(queryUrl)
                    .header("Authorization", auth)
                    .body(reqBody)
                    .contentType("application/json")
                    .timeout(15000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj();
            if (!"TRADE_SUCCESS".equalsIgnoreCase(resp.getStr("status"))) {
                return;
            }
            String buyerPayAmount = resp.getStr("buyerPayAmount");
            String payAmount = StrUtil.isBlank(buyerPayAmount)
                    ? payOrder.getOrderAmount()
                    : new BigDecimal(buyerPayAmount).movePointLeft(2).toPlainString();
            payOrderService.applyPayNotify(PayChannelNotifyResult.builder()
                    .verified(true)
                    .success(true)
                    .outTradeNo(payOrder.getOutTradeNo())
                    .tradeNo(resp.getStr("targetOrderId"))
                    .thirdTradeNo(StrUtil.blankToDefault(resp.getStr("seqId"), payOrder.getThirdTradeNo()))
                    .merchantId(payOrder.getMerchantId())
                    .channelCode(PLUGIN_CODE)
                    .payPlatform(platform())
                    .payAmount(payAmount)
                    .payStatus("SUCCESS")
                    .payTime(DateUtil.date())
                    .rawBody(respBody)
                    .notifyEventId(StrUtil.blankToDefault(resp.getStr("seqId"), payOrder.getOutTradeNo()) + ":QUERY")
                    .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                    .build());
        } catch (RuntimeException ignored) {
            // 主动查单失败时留给通知重试，不把支付页打成失败
        }
    }

    private PayChannelNotifyResult parseNotifyInternal(String body, String authorization) {
        JSONObject json = parseNotifyBody(body);
        String status = json.getStr("status");
        boolean success = "TRADE_SUCCESS".equalsIgnoreCase(status);
        String seqId = json.getStr("seqId");
        String merOrderId = json.getStr("merOrderId");
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String outTradeNo = resolveNotifyOutTradeNo(merOrderId, cfg.getStr("sysCode"));
        String buyerPayAmount = json.getStr("buyerPayAmount");
        String payAmount = null;
        if (StrUtil.isNotBlank(buyerPayAmount)) {
            payAmount = new BigDecimal(buyerPayAmount).movePointLeft(2).toPlainString();
        }
        NotifyVerification verification = verifyNotify(json, cfg, body, authorization);
        boolean verified = verification.verified();
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(json.getStr("targetOrderId"))
                .thirdTradeNo(seqId)
                .merchantId(json.getStr("mid"))
                .channelCode(PLUGIN_CODE)
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "银联商务回调验签失败")
                .payAmount(payAmount)
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : ("TRADE_CLOSED".equalsIgnoreCase(status) ? "CLOSED" : "PAYERROR"))
                .notifyEventId(seqId + ":" + status)
                .notifyTimestamp(verified ? verification.timestamp() : null)
                .build();
    }

    @Override
    public PayChannelNotifyResult parseRefundNotify(String body) {
        return parseRefundNotifyInternal(body, null);
    }

    @Override
    public PayChannelNotifyResult parseRefundNotifyWithAuthorization(String body, String authorization) {
        return parseRefundNotifyInternal(body, authorization);
    }

    private PayChannelNotifyResult parseRefundNotifyInternal(String body, String authorization) {
        JSONObject json = JSONUtil.parseObj(body);
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String status = StrUtil.blankToDefault(json.getStr("refundStatus"),
                StrUtil.blankToDefault(json.getStr("status"), json.getStr("targetStatus")));
        String seqId = json.getStr("seqId");
        String refundNo = stripSysCode(json.getStr("refundOrderId"), cfg.getStr("sysCode"));
        String refundAmount = json.getStr("refundAmount");
        boolean success = containsSuccess(json.getStr("refundStatus"),
                json.getStr("status"), json.getStr("targetStatus"));
        NotifyVerification verification = verifyNotify(json, cfg, body, authorization);
        boolean verified = verification.verified();
        return PayChannelNotifyResult.builder()
                .outTradeNo(resolveNotifyOutTradeNo(json.getStr("merOrderId"), cfg.getStr("sysCode")))
                .refundNo(refundNo)
                .tradeNo(json.getStr("targetOrderId"))
                .thirdTradeNo(seqId)
                .merchantId(json.getStr("mid"))
                .channelCode(PLUGIN_CODE)
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "银联商务退款回调验签失败")
                .payAmount(StrUtil.isBlank(refundAmount) ? null
                        : new BigDecimal(refundAmount).movePointLeft(2).toPlainString())
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(seqId, refundNo) + ":" + status)
                .notifyTimestamp(verified ? verification.timestamp() : null)
                .build();
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String refundUrl = StrUtil.trim(cfg.getStr("refund_url"));
        String appId = cfg.getStr("appId");
        String appKey = cfg.getStr("appKey");
        if (StrUtil.hasBlank(refundUrl, appId, appKey)) {
            throw new CommonException("银联商务未配置 refund_url/appId/appKey");
        }
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            LocalDateTime now = LocalDateTime.now();
            JSONObject req = buildRefundBody(cfg, payOrder, refundNo, refundAmount,
                    now.format(REQ_TS), ChinaUmsAuthUtils.newNonce());
            String body = req.toString();
            persistReq.accept(body);
            String auth = ChinaUmsAuthUtils.buildAuthorization(appId, appKey, now.format(AUTH_TS),
                    ChinaUmsAuthUtils.newNonce(), body);
            String respBody = HttpRequest.post(refundUrl)
                    .header("Authorization", auth)
                    .body(body)
                    .contentType("application/json")
                    .timeout(20000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody)
                    : JSONUtil.createObj().set("raw", respBody);
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.success = isRefundSuccess(resp);
            result.pending = isRefundPending(resp);
            result.tradeNo = resp.getStr("seqId");
            result.reqRaw = body;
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
        String closeUrl = StrUtil.trim(cfg.getStr("close_url"));
        if (StrUtil.isNotBlank(closeUrl)) {
            String appId = cfg.getStr("appId");
            String appKey = cfg.getStr("appKey");
            if (StrUtil.hasBlank(appId, appKey)) {
                throw new CommonException("银联商务未配置 appId/appKey");
            }
            LocalDateTime now = LocalDateTime.now();
            JSONObject req = buildCloseBody(cfg, payOrder, now.format(REQ_TS));
            String body = req.toString();
            String auth = ChinaUmsAuthUtils.buildAuthorization(appId, appKey, now.format(AUTH_TS),
                    ChinaUmsAuthUtils.newNonce(), body);
            String respBody = HttpRequest.post(closeUrl)
                    .header("Authorization", auth)
                    .body(body)
                    .contentType("application/json")
                    .timeout(15000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj();
            if (!isChannelOk(resp)) {
                throw new CommonException("银联商务关单失败：{}",
                        StrUtil.blankToDefault(resp.getStr("errMsg"), StrUtil.blankToDefault(respBody, resp.toString())));
            }
        }
    }

    /**
     * 小程序只传登录 code。已有 openId 直接作为 subOpenId，否则用 code 向微信换取。
     */
    String resolveSubOpenId(PayPrepareParam param, String tradeType) {
        if (param != null && StrUtil.isNotBlank(param.getOpenId())) {
            return param.getOpenId().trim();
        }
        if (!"MINI".equalsIgnoreCase(tradeType)) {
            return null;
        }
        if (param == null || StrUtil.isBlank(param.getCode())) {
            throw new CommonException("银联商务小程序支付需要 code 或 openId");
        }
        WxPayApiConfigKit.setThreadLocalWxPayConfig(PayConfigure.getWxPayApiConfig());
        return payWxService.resolveMiniProgramOpenId(param.getCode());
    }

    public static String resolveTradeType(JSONObject cfg, String platform) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        if (PayPlatformEnum.CHINAUMS_YSF.getValue().equals(platform)) {
            return StrUtil.blankToDefault(safeCfg.getStr("ysfTradeType"), safeCfg.getStr("tradeType"));
        }
        return StrUtil.blankToDefault(safeCfg.getStr("tradeType"), "MINI");
    }

    public static JSONObject buildRefundBody(JSONObject cfg, PayOrder order, String refundNo,
                                            String refundAmount, String requestTimestamp, String msgId) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        String sysCode = StrUtil.blankToDefault(safeCfg.getStr("sysCode"), "");
        String mid = order == null ? null : order.getMerchantId();
        String targetOrderId = order == null ? null
                : StrUtil.blankToDefault(order.getTradeNo(), order.getThirdTradeNo());
        return JSONUtil.createObj()
                .set("requestTimestamp", requestTimestamp)
                .set("merOrderId", merOrderId(sysCode, order == null ? null : order.getOutTradeNo(),
                        order == null ? null : order.getId()))
                .set("mid", mid)
                .set("tid", StrUtil.blankToDefault(safeCfg.getStr("tid"), mid))
                .set("refundAmount", new BigDecimal(refundAmount).movePointRight(2).intValue())
                .set("msgId", msgId)
                .set("instMid", safeCfg.getStr("instMid"))
                .set("targetOrderId", targetOrderId)
                .set("refundOrderId", sysCode + StrUtil.nullToEmpty(refundNo));
    }

    public static JSONObject buildCloseBody(JSONObject cfg, PayOrder order, String requestTimestamp) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        String sysCode = StrUtil.blankToDefault(safeCfg.getStr("sysCode"), "");
        String mid = order == null ? null : order.getMerchantId();
        return JSONUtil.createObj()
                .set("requestTimestamp", requestTimestamp)
                .set("merOrderId", merOrderId(sysCode, order == null ? null : order.getOutTradeNo(),
                        order == null ? null : order.getId()))
                .set("instMid", safeCfg.getStr("instMid"))
                .set("tid", StrUtil.blankToDefault(safeCfg.getStr("tid"), mid))
                .set("mid", mid);
    }

    public static boolean isRefundSuccess(JSONObject resp) {
        if (!isChannelOk(resp)) {
            return false;
        }
        return containsSuccess(resp.getStr("refundStatus"), resp.getStr("status"), resp.getStr("targetStatus"));
    }

    public static boolean isRefundPending(JSONObject resp) {
        if (!isChannelOk(resp) || isRefundSuccess(resp) || containsFail(
                resp.getStr("refundStatus"), resp.getStr("status"), resp.getStr("targetStatus"))) {
            return false;
        }
        return true;
    }

    public static boolean isRefundFail(JSONObject resp) {
        if (!isChannelOk(resp)) {
            return true;
        }
        return !isRefundSuccess(resp)
                && containsFail(resp.getStr("refundStatus"), resp.getStr("status"), resp.getStr("targetStatus"));
    }

    static boolean isChannelOk(JSONObject resp) {
        if (resp == null) {
            return false;
        }
        return StrUtil.equalsAnyIgnoreCase(resp.getStr("errCode"), "SUCCESS", "0000");
    }

    static boolean containsSuccess(String... values) {
        if (values == null) {
            return false;
        }
        for (String value : values) {
            if (StrUtil.containsIgnoreCase(value, "SUCCESS") && !StrUtil.containsIgnoreCase(value, "FAIL")) {
                return true;
            }
        }
        return false;
    }

    static boolean containsFail(String... values) {
        if (values == null) {
            return false;
        }
        for (String value : values) {
            if (StrUtil.containsIgnoreCase(value, "FAIL")
                    || StrUtil.containsIgnoreCase(value, "CLOSE")
                    || StrUtil.containsIgnoreCase(value, "ERROR")) {
                return true;
            }
        }
        return false;
    }

    static JSONObject parseNotifyBody(String body) {
        String text = StrUtil.trim(body);
        if (StrUtil.isBlank(text)) {
            return JSONUtil.createObj();
        }
        if (JSONUtil.isTypeJSON(text)) {
            return JSONUtil.parseObj(text);
        }
        JSONObject json = JSONUtil.createObj();
        for (String part : text.split("&")) {
            int split = part.indexOf('=');
            if (split <= 0) {
                continue;
            }
            json.set(urlDecode(part.substring(0, split)), urlDecode(part.substring(split + 1)));
        }
        return json;
    }

    private static String urlDecode(String value) {
        try {
            return URLDecoder.decode(value, StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ex) {
            return value;
        }
    }

    private static NotifyVerification verifyNotify(JSONObject json, JSONObject cfg,
                                                   String body, String authorization) {
        String formSign = json.getStr("sign");
        if (StrUtil.isBlank(authorization) && StrUtil.isNotBlank(formSign) && StrUtil.isBlank(json.getStr("nonce"))) {
            Map<String, String> params = new HashMap<>();
            json.forEach((key, value) -> {
                if (value != null) {
                    params.put(String.valueOf(key), String.valueOf(value));
                }
            });
            boolean verified = ChinaUmsAuthUtils.verifyFormSign(params, cfg.getStr("key"), formSign);
            return new NotifyVerification(verified, verified ? resolvePayTime(json.getStr("payTime")) : null);
        }
        String configuredAppId = cfg.getStr("appId");
        String appKey = cfg.getStr("appKey");
        if (StrUtil.isNotBlank(authorization)) {
            Map<String, String> fields = parseAuthorization(authorization);
            String headerAppId = fields.get("appid");
            String timestamp = fields.get("timestamp");
            boolean verified = StrUtil.equals(configuredAppId, headerAppId)
                    && ChinaUmsAuthUtils.verifySignature(configuredAppId, appKey, timestamp,
                    fields.get("nonce"), body, fields.get("signature"));
            return new NotifyVerification(verified, verified ? resolveNotifyTimestamp(timestamp) : null);
        }
        String callbackAppId = json.getStr("appId");
        if (StrUtil.isNotBlank(callbackAppId) && !StrUtil.equals(configuredAppId, callbackAppId)) {
            return new NotifyVerification(false, null);
        }
        String signature = StrUtil.blankToDefault(json.getStr("signature"), json.getStr("sign"));
        String timestamp = json.getStr("timestamp", json.getStr("timeStamp"));
        String nonce = json.getStr("nonce");
        if (StrUtil.hasBlank(configuredAppId, appKey, timestamp, nonce, signature)) {
            return new NotifyVerification(false, null);
        }
        JSONObject unsigned = JSONUtil.parseObj(json.toString());
        unsigned.remove("signature");
        unsigned.remove("sign");
        boolean verified = ChinaUmsAuthUtils.verifySignature(configuredAppId, appKey,
                timestamp, nonce, unsigned.toString(), signature);
        return new NotifyVerification(verified, verified ? resolveNotifyTimestamp(timestamp) : null);
    }

    private static Map<String, String> parseAuthorization(String authorization) {
        Map<String, String> fields = new HashMap<>();
        Matcher matcher = AUTH_FIELD.matcher(authorization);
        while (matcher.find()) {
            fields.put(matcher.group(1).toLowerCase(), matcher.group(2));
        }
        return fields;
    }

    /**
     * 银联商户订单号 6–32 字节，且必须以来源编号开头。
     * 来源编号加业务单号放得下时原样传递，保证已支付单的查询、退款、回调仍能对上。
     * 放不下时改用来源编号加支付单主键，回调再按主键找回业务单号。
     */
    public static String merOrderId(String sysCode, String outTradeNo, Long payOrderId) {
        String prefix = StrUtil.nullToEmpty(sysCode);
        String raw = prefix + StrUtil.nullToEmpty(outTradeNo);
        if (fitsMerOrderId(raw)) {
            return raw;
        }
        String byId = payOrderId == null ? "" : prefix + payOrderId;
        if (fitsMerOrderId(byId)) {
            return byId;
        }
        throw new CommonException("银联商务商户订单号长度必须在6到32字节之间");
    }

    static boolean fitsMerOrderId(String value) {
        if (value == null) {
            return false;
        }
        int bytes = value.getBytes(StandardCharsets.UTF_8).length;
        return bytes >= 6 && bytes <= 32;
    }

    private String resolveNotifyOutTradeNo(String merOrderId, String sysCode) {
        String stripped = stripSysCode(merOrderId, sysCode);
        if (payOrderService == null || !isPayOrderId(stripped)) {
            return stripped;
        }
        PayOrder byId;
        try {
            byId = payOrderService.getById(Long.valueOf(stripped));
        } catch (RuntimeException ex) {
            return stripped;
        }
        if (byId == null || byId.getId() == null) {
            return stripped;
        }
        String prefix = StrUtil.nullToEmpty(sysCode);
        String raw = prefix + StrUtil.nullToEmpty(byId.getOutTradeNo());
        if (fitsMerOrderId(raw) || !StrUtil.equals(merOrderId, prefix + byId.getId())) {
            return stripped;
        }
        return byId.getOutTradeNo();
    }

    private static boolean isPayOrderId(String value) {
        if (StrUtil.isBlank(value) || value.length() < 15) {
            return false;
        }
        for (int i = 0; i < value.length(); i++) {
            if (!Character.isDigit(value.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    private static String stripSysCode(String value, String sysCode) {
        if (StrUtil.isNotBlank(sysCode) && StrUtil.startWith(value, sysCode)) {
            return StrUtil.removePrefix(value, sysCode);
        }
        return value;
    }

    private static Long resolvePayTime(String payTime) {
        if (StrUtil.isBlank(payTime)) {
            return null;
        }
        try {
            return LocalDateTime.parse(payTime.trim(), REQ_TS)
                    .atZone(ZoneId.of("Asia/Shanghai")).toEpochSecond();
        } catch (RuntimeException ex) {
            return resolveNotifyTimestamp(payTime);
        }
    }

    private static Long resolveNotifyTimestamp(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        try {
            long numeric = Long.parseLong(raw);
            return numeric > 10_000_000_000L ? numeric / 1000L : numeric;
        } catch (NumberFormatException ignored) {
            try {
                return LocalDateTime.parse(raw, AUTH_TS)
                        .atZone(ZoneId.of("Asia/Shanghai")).toEpochSecond();
            } catch (RuntimeException ex) {
                return null;
            }
        }
    }

    private record NotifyVerification(boolean verified, Long timestamp) {
    }
}
