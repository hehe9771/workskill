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
import vip.ql.pay.core.util.JoinPaySignUtils;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 汇聚支付公共协议：下单 / 退款 / 关单。JOINPAY 历史码与 JOINPAY_WX、JOINPAY_ALI 共用。
 *
 * @author lyq
 */
public abstract class AbstractJoinpayPayChannelHandler implements PayChannelHandler {

    static final String PLUGIN_CODE = "JOINPAY";

    private static final String[] PAY_SIGN_KEYS = {
            "p0_Version", "p1_MerchantNo", "p2_OrderNo", "p3_Amount", "p4_Cur", "p5_ProductName",
            "p8_ReturnUrl", "p9_NotifyUrl", "q1_FrpCode", "q5_OpenId", "q7_AppId", "q8_TerminalNo",
            "q9_TransactionModel"
    };

    private static final String[] PAY_NOTIFY_SIGN_KEYS = {
            "r0_Version", "r1_MerchantNo", "r2_OrderNo", "r3_Amount", "r4_Cur", "r5_Mp",
            "r6_Status", "r7_TrxNo", "r8_BankCode", "r9_BankTrxNo"
    };

    private static final String[] REFUND_NOTIFY_SIGN_KEYS = {
            "r0_Version", "r1_MerchantNo", "r2_OrderNo", "r3_RefundOrderNo", "r4_RefundAmount",
            "r5_RefundTrxNo", "r6_RefundCompleteTime", "r7_RefundWay", "r8_ReceiveAccountNo",
            "ra_Status", "rb_Code", "rc_CodeMsg", "rd_MarketRefAmount", "re_FundsAccount"
    };

    @Resource
    protected PayChannelRoutingService routingService;
    @Lazy
    @Resource
    protected PayOrderService payOrderService;
    @Resource
    protected PayRefundApplyHelper payRefundApplyHelper;

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, PLUGIN_CODE);
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        String payUrl = cfg.getStr("pay_url");
        String apiKey = apiKey(cfg);
        if (StrUtil.hasBlank(payUrl, apiKey)) {
            throw new CommonException("汇聚支付未配置 pay_url/apiKey");
        }
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("p0_Version", "2.6");
        form.put("p1_MerchantNo", route.getMerchant().getMchId());
        form.put("qa_TradeMerchantNo", StrUtil.blankToDefault(cfg.getStr("tradeMerchantNo"), route.getMerchant().getMchId()));
        form.put("p2_OrderNo", payOrder.getOutTradeNo());
        form.put("p3_Amount", payOrder.getOrderAmount());
        form.put("p4_Cur", StrUtil.blankToDefault(cfg.getStr("p4_Cur"), "1"));
        form.put("p5_ProductName", StrUtil.blankToDefault(payOrder.getSubject(), "订单支付"));
        String returnUrl = cfg.getStr("return_url");
        if (param != null && StrUtil.isNotBlank(param.getReturnUrl())) {
            returnUrl = param.getReturnUrl();
        }
        form.put("p8_ReturnUrl", returnUrl);
        form.put("p9_NotifyUrl", StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url")));
        form.put("q1_FrpCode", resolveFrpCode(cfg, platform()));
        form.put("q7_AppId", cfg.getStr("AppId"));
        form.put("q8_TerminalNo", cfg.getStr("TerminalNo"));
        form.put("q9_TransactionModel", cfg.getStr("TransactionModel"));
        if (param != null && StrUtil.isNotBlank(param.getOpenId())) {
            form.put("q5_OpenId", param.getOpenId());
        }
        form.put("hmac", JoinPaySignUtils.sign(concat(form, PAY_SIGN_KEYS), apiKey));

        String respBody = HttpRequest.post(payUrl)
                .form(form)
                .timeout(20000)
                .execute()
                .body();
        JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj().set("raw", respBody);
        if (!"100".equals(resp.getStr("ra_Code"))) {
            throw new CommonException("汇聚下单失败：{}", resp.getStr("rb_CodeMsg", resp.toString()));
        }
        String trxNo = resp.getStr("r7_TrxNo");
        payOrder.setChannelCode(PLUGIN_CODE);
        payOrder.setFeeRate(route.getFeeRate() == null ? BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(trxNo);
        payOrder.setRequestRaw(JSONUtil.toJsonStr(form));
        payOrder.setPayBody(resp.toString());
        payOrderService.updateById(payOrder);

        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType(StrUtil.isNotBlank(resp.getStr("rc_Result")) ? "REDIRECT" : "RAW")
                .payUrl(resp.getStr("rc_Result"))
                .rawBody(resp.toString())
                .thirdTradeNo(trxNo)
                .channelCode(PLUGIN_CODE)
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String apiKey = apiKey(cfg);
        JSONObject json = JSONUtil.isTypeJSON(body) ? JSONUtil.parseObj(body) : formToJson(body);
        String trxNo = first(json, "r7_TrxNo");
        String status = first(json, "r6_Status");
        String hmac = first(json, "hmac");
        String amount = first(json, "r3_Amount");
        String outTradeNo = first(json, "r2_OrderNo");
        String bankTrx = first(json, "r9_BankTrxNo");
        boolean verified = JoinPaySignUtils.verify(concatNotify(json, PAY_NOTIFY_SIGN_KEYS), apiKey, hmac);
        boolean success = "100".equals(status);
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(bankTrx)
                .thirdTradeNo(trxNo)
                .merchantId(first(json, "r1_MerchantNo"))
                .channelCode(PLUGIN_CODE)
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "汇聚回调验签失败")
                .payAmount(amount)
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(trxNo, outTradeNo) + ":" + status)
                .notifyTimestamp(verified ? PayNotifySecurityUtils.nowEpochSeconds() : null)
                .build();
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String refundUrl = cfg.getStr("refund_url");
        if (StrUtil.isBlank(refundUrl)) {
            throw new CommonException("汇聚未配置 refund_url");
        }
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            Map<String, Object> form = buildRefundForm(
                    payOrder.getMerchantId(), payOrder.getOutTradeNo(), refundNo, refundAmount, cfg);
            persistReq.accept(JSONUtil.toJsonStr(form));
            String respBody = HttpRequest.post(refundUrl)
                    .form(form)
                    .timeout(20000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj().set("raw", respBody);
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.success = isRefundSuccess(resp);
            result.pending = isRefundPending(resp);
            result.tradeNo = first(resp, "r5_RefundTrxNo");
            result.reqRaw = JSONUtil.toJsonStr(form);
            result.respRaw = respBody;
            return result;
        });
    }

    @Override
    public PayChannelNotifyResult parseRefundNotify(String body) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String apiKey = apiKey(cfg);
        JSONObject json = JSONUtil.isTypeJSON(body) ? JSONUtil.parseObj(body) : formToJson(body);
        String outTradeNo = first(json, "r2_OrderNo");
        String refundTrxNo = first(json, "r5_RefundTrxNo");
        String status = first(json, "ra_Status");
        String hmac = first(json, "hmac");
        boolean verified = JoinPaySignUtils.verify(concatNotify(json, REFUND_NOTIFY_SIGN_KEYS), apiKey, hmac);
        boolean success = "100".equals(status);
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .refundNo(first(json, "r3_RefundOrderNo"))
                .tradeNo(refundTrxNo)
                .thirdTradeNo(refundTrxNo)
                .merchantId(first(json, "r1_MerchantNo"))
                .channelCode(PLUGIN_CODE)
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "汇聚退款回调验签失败")
                .payAmount(first(json, "r4_RefundAmount"))
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(refundTrxNo, outTradeNo) + ":" + status)
                .notifyTimestamp(verified ? PayNotifySecurityUtils.nowEpochSeconds() : null)
                .build();
    }

    @Override
    public void close(PayOrder payOrder) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(PLUGIN_CODE));
        String closeUrl = cfg.getStr("close_url");
        if (StrUtil.isNotBlank(closeUrl)) {
            String apiKey = apiKey(cfg);
            Map<String, Object> form = buildCloseForm(payOrder.getMerchantId(), payOrder.getOutTradeNo(), apiKey);
            String respBody = HttpRequest.post(closeUrl)
                    .form(form)
                    .timeout(15000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj();
            if (!isCloseSuccess(resp)) {
                throw new CommonException("汇聚关单失败：{}",
                        StrUtil.blankToDefault(first(resp, "rb_CodeMsg"), StrUtil.blankToDefault(respBody, resp.toString())));
            }
        }
    }

    public static String resolveFrpCode(JSONObject cfg, String platform) {
        String frp = cfg == null ? null : cfg.getStr("FrpCode");
        if (StrUtil.isNotBlank(frp)) {
            return frp;
        }
        if (PayPlatformEnum.JOINPAY_WX.getValue().equals(platform)) {
            frp = cfg == null ? null : cfg.getStr("defaultWxFrpCode");
        } else if (PayPlatformEnum.JOINPAY_ALI.getValue().equals(platform)) {
            frp = cfg == null ? null : cfg.getStr("defaultAliFrpCode");
        } else {
            return StrUtil.nullToEmpty(frp);
        }
        if (StrUtil.isBlank(frp)) {
            throw new CommonException("汇聚未配置 FrpCode");
        }
        return frp;
    }

    public static Map<String, Object> buildRefundForm(String merchantNo, String outTradeNo,
                                                      String refundNo, String refundAmount, JSONObject cfg) {
        JSONObject safeCfg = cfg == null ? JSONUtil.createObj() : cfg;
        String apiKey = apiKey(safeCfg);
        String notifyUrl = StrUtil.blankToDefault(safeCfg.getStr("RefundNotifyUrl"), safeCfg.getStr("refund_notify_url"));
        String fundsAccount = safeCfg.getStr("FundsAccount");
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("p0_Version", "2.3");
        form.put("p1_MerchantNo", merchantNo);
        form.put("p2_OrderNo", outTradeNo);
        form.put("p3_RefundOrderNo", refundNo);
        form.put("p4_RefundAmount", refundAmount);
        if (StrUtil.isNotBlank(notifyUrl)) {
            form.put("p6_NotifyUrl", notifyUrl);
        }
        if (StrUtil.isNotBlank(fundsAccount)) {
            form.put("pa_FundsAccount", fundsAccount);
        }
        String signStr = "2.3" + nvl(merchantNo) + nvl(outTradeNo) + nvl(refundNo) + nvl(refundAmount)
                + "" + nvl(notifyUrl) + nvl(fundsAccount);
        form.put("hmac", JoinPaySignUtils.sign(signStr, apiKey));
        return form;
    }

    public static Map<String, Object> buildCloseForm(String merchantNo, String outTradeNo, String apiKey) {
        Map<String, Object> form = new LinkedHashMap<>();
        form.put("p0_Version", "2.0");
        form.put("p1_MerchantNo", merchantNo);
        form.put("p2_OrderNo", outTradeNo);
        form.put("hmac", JoinPaySignUtils.sign("2.0" + nvl(merchantNo) + nvl(outTradeNo), apiKey));
        return form;
    }

    public static boolean isCloseSuccess(JSONObject resp) {
        if (!"100".equals(first(resp, "ra_Status"))) {
            return false;
        }
        String rbCode = first(resp, "rb_Code");
        return StrUtil.isBlank(rbCode) || "100".equals(rbCode);
    }

    public static boolean isRefundSuccess(JSONObject resp) {
        return "100".equals(first(resp, "ra_Status")) && "100".equals(first(resp, "rb_Code"));
    }

    public static boolean isRefundPending(JSONObject resp) {
        return "100".equals(first(resp, "ra_Status")) && !"100".equals(first(resp, "rb_Code"));
    }

    static String apiKey(JSONObject cfg) {
        return cfg.getStr("apiKey", cfg.getStr("key"));
    }

    static String concat(Map<String, Object> form, String[] keys) {
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            Object value = form.get(key);
            sb.append(value == null ? "" : String.valueOf(value));
        }
        return sb.toString();
    }

    static String concatNotify(JSONObject json, String[] keys) {
        StringBuilder sb = new StringBuilder();
        for (String key : keys) {
            sb.append(StrUtil.nullToEmpty(first(json, key)));
        }
        return sb.toString();
    }

    static String first(JSONObject json, String key) {
        if (json == null) {
            return null;
        }
        Object value = json.get(key);
        if (value == null) {
            return null;
        }
        if (value instanceof cn.hutool.json.JSONArray arr) {
            return arr.isEmpty() ? null : String.valueOf(arr.get(0));
        }
        return String.valueOf(value);
    }

    static JSONObject formToJson(String body) {
        JSONObject obj = JSONUtil.createObj();
        if (StrUtil.isBlank(body)) {
            return obj;
        }
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                obj.set(kv[0], urlDecode(kv[1]));
            }
        }
        return obj;
    }

    private static String nvl(String value) {
        return StrUtil.nullToEmpty(value);
    }

    private static String urlDecode(String value) {
        try {
            return java.net.URLDecoder.decode(value, java.nio.charset.StandardCharsets.UTF_8);
        } catch (IllegalArgumentException ignored) {
            return value;
        }
    }
}
