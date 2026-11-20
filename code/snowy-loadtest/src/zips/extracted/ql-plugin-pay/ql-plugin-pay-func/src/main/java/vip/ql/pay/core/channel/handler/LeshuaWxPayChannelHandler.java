/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.channel.client.LeshuaPayClient;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 乐刷微信支付
 *
 * @author lyq
 */
@Component
public class LeshuaWxPayChannelHandler implements PayChannelHandler {

    @Resource
    private PayChannelRoutingService routingService;

    @Resource
    private LeshuaPayClient leshuaPayClient;

    @Lazy
    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayRefundApplyHelper payRefundApplyHelper;

    @Override
    public String platform() {
        return PayPlatformEnum.LESHUA_WX.getValue();
    }

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, "LESHUA");
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        String key = cfg.getStr("key");
        String payUrl = cfg.getStr("pay_url");
        String notifyUrl = StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url"));

        Map<String, String> biz = new HashMap<>();
        biz.put("third_order", payOrder.getOutTradeNo());
        biz.put("amount", new BigDecimal(payOrder.getOrderAmount()).movePointRight(2).toBigInteger().toString());
        if (StrUtil.isNotBlank(notifyUrl)) {
            biz.put("notify_url", notifyUrl);
        }
        if (StrUtil.isNotBlank(cfg.getStr("shop_no"))) {
            biz.put("shop_no", cfg.getStr("shop_no"));
        }
        if (StrUtil.isNotBlank(cfg.getStr("pay_way"))) {
            biz.put("pay_way", cfg.getStr("pay_way"));
        } else {
            biz.put("pay_way", "WXZF");
        }
        if (param != null && StrUtil.isNotBlank(param.getOpenId())) {
            biz.put("sub_openid", param.getOpenId());
        }

        JSONObject resp = leshuaPayClient.pay(payUrl, route.getMerchant().getMchId(), key, biz);
        String preOrder = resp.getStr("pre_order");
        payOrder.setChannelCode("LESHUA");
        payOrder.setFeeRate(route.getFeeRate() == null ? java.math.BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(preOrder);
        payOrder.setRequestRaw(JSONUtil.toJsonStr(biz));
        payOrder.setPayBody(resp.toString());
        if (param != null) {
            payOrder.setPaySource(param.getPaySource());
            payOrder.setClientIp(param.getClientIp());
            if (StrUtil.isNotBlank(param.getOpenId())) {
                payOrder.setPayUserId(param.getOpenId());
            }
        }
        payOrderService.updateById(payOrder);

        JSONObject jspayInfo = resp.getJSONObject("jspay_info");
        if (jspayInfo == null && resp.containsKey("pay_info")) {
            Object payInfo = resp.get("pay_info");
            if (payInfo instanceof JSONObject) {
                jspayInfo = (JSONObject) payInfo;
            } else if (payInfo != null && JSONUtil.isTypeJSON(payInfo.toString())) {
                jspayInfo = JSONUtil.parseObj(payInfo.toString());
            }
        }
        if (jspayInfo != null) {
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("JSAPI")
                    .appId(jspayInfo.getStr("appId", jspayInfo.getStr("appid")))
                    .timeStamp(jspayInfo.getStr("timeStamp", jspayInfo.getStr("timestamp")))
                    .nonceStr(jspayInfo.getStr("nonceStr", jspayInfo.getStr("noncestr")))
                    .packageValue(jspayInfo.getStr("package"))
                    .signType(jspayInfo.getStr("signType", "MD5"))
                    .paySign(jspayInfo.getStr("paySign", jspayInfo.getStr("sign")))
                    .rawBody(resp.toString())
                    .thirdTradeNo(preOrder)
                    .channelCode("LESHUA")
                    .merchantId(route.getMerchant().getMchId())
                    .build();
        }
        String payUrlResult = resp.getStr("pay_url", resp.getStr("code_url"));
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType(StrUtil.isNotBlank(payUrlResult) ? "REDIRECT" : "RAW")
                .payUrl(payUrlResult)
                .rawBody(resp.toString())
                .thirdTradeNo(preOrder)
                .channelCode("LESHUA")
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        return parseNotify(body, "2");
    }

    private PayChannelNotifyResult parseNotify(String body, String successStatus) {
        JSONObject json = parseBody(body);
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig("LESHUA"));
        String key = cfg.getStr("key");
        Map<String, String> signMap = vip.ql.pay.core.util.PayNotifySecurityUtils.jsonToSignMap(json);
        String sign = json.getStr("sign");
        boolean verified = vip.ql.pay.core.util.PayMd5SignUtils.verifySign(signMap, key, sign);
        String status = json.getStr("status");
        boolean success = successStatus.equals(status);
        String outTradeNo = json.getStr("third_order", json.getStr("third_order_id"));
        String thirdTradeNo = json.getStr("leshua_order_id", json.getStr("pre_order"));
        String merchantId = json.getStr("merchant_id", json.getStr("merchantId"));
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .refundNo(json.getStr("third_refund_order", json.getStr("third_refund_order_id")))
                .tradeNo(json.getStr("channel_order_id"))
                .thirdTradeNo(thirdTradeNo)
                .merchantId(merchantId)
                .channelCode("LESHUA")
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "乐刷回调验签失败")
                .payAmount(fenToYuan(json.getStr("amount")))
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(thirdTradeNo, outTradeNo) + ":" + status)
                .notifyTimestamp(verified ? PayNotifySecurityUtils.nowEpochSeconds() : null)
                .build();
    }

    @Override
    public PayChannelNotifyResult parseRefundNotify(String body) {
        return parseNotify(body, "11");
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig("LESHUA"));
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            Map<String, String> biz = new HashMap<>();
            biz.put("pre_order", payOrder.getThirdTradeNo());
            biz.put("third_refund_order", refundNo);
            biz.put("refund_amount", new BigDecimal(refundAmount).movePointRight(2).toBigInteger().toString());
            if (StrUtil.isNotBlank(cfg.getStr("shop_no"))) {
                biz.put("shop_no", cfg.getStr("shop_no"));
            }
            if (StrUtil.isNotBlank(cfg.getStr("refund_notify_url"))) {
                biz.put("notify_url", cfg.getStr("refund_notify_url"));
            }
            persistReq.accept(JSONUtil.toJsonStr(biz));
            JSONObject resp = leshuaPayClient.refund(cfg.getStr("refund_url"), payOrder.getMerchantId(), cfg.getStr("key"), biz);
            String status = resp.getStr("status");
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.pending = "10".equals(status);
            result.success = "11".equals(status);
            result.tradeNo = resp.getStr("leshua_refund_id", resp.getStr("refund_id"));
            result.reqRaw = JSONUtil.toJsonStr(biz);
            result.respRaw = resp.toString();
            return result;
        });
    }

    @Override
    public void close(PayOrder payOrder) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig("LESHUA"));
        leshuaPayClient.close(cfg.getStr("close_url"), payOrder.getMerchantId(), cfg.getStr("key"), payOrder.getThirdTradeNo());
    }

    @Override
    public void sync(PayOrder payOrder) {
        if (StrUtil.isBlank(payOrder.getThirdTradeNo()) || StrUtil.isBlank(payOrder.getMerchantId())) {
            return;
        }
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig("LESHUA"));
        String queryUrl = StrUtil.blankToDefault(cfg.getStr("query_url"), cfg.getStr("pay_url"));
        if (StrUtil.isBlank(queryUrl)) {
            return;
        }
        JSONObject resp = leshuaPayClient.query(queryUrl, payOrder.getMerchantId(), cfg.getStr("key"), payOrder.getThirdTradeNo());
        String status = resp.getStr("status", resp.getStr("result_code"));
        boolean success = "2".equals(status) || "SUCCESS".equalsIgnoreCase(status);
        if (!success) {
            return;
        }
        PayChannelNotifyResult notify = PayChannelNotifyResult.builder()
                .verified(true)
                .success(true)
                .outTradeNo(payOrder.getOutTradeNo())
                .tradeNo(resp.getStr("channel_order_id", payOrder.getTradeNo()))
                .thirdTradeNo(payOrder.getThirdTradeNo())
                .merchantId(payOrder.getMerchantId())
                .channelCode("LESHUA")
                .payPlatform(platform())
                .payAmount(fenToYuan(resp.getStr("amount", resp.getStr("settlement_amount"))))
                .payStatus("SUCCESS")
                .payTime(DateUtil.date())
                .rawBody(resp.toString())
                .notifyEventId(payOrder.getThirdTradeNo() + ":QUERY")
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .build();
        if (StrUtil.isBlank(notify.getPayAmount())) {
            notify = PayChannelNotifyResult.builder()
                    .verified(true).success(true)
                    .outTradeNo(payOrder.getOutTradeNo())
                    .tradeNo(notify.getTradeNo())
                    .thirdTradeNo(payOrder.getThirdTradeNo())
                    .merchantId(payOrder.getMerchantId())
                    .channelCode("LESHUA")
                    .payPlatform(platform())
                    .payAmount(payOrder.getOrderAmount())
                    .payStatus("SUCCESS")
                    .payTime(DateUtil.date())
                    .rawBody(resp.toString())
                    .notifyEventId(payOrder.getThirdTradeNo() + ":QUERY")
                    .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                    .build();
        }
        payOrderService.applyPayNotify(notify);
    }

    @Override
    public String notifySuccessResponse() {
        return "000000";
    }

    private JSONObject parseBody(String body) {
        if (JSONUtil.isTypeJSON(body)) {
            return JSONUtil.parseObj(body);
        }
        // form body
        JSONObject obj = JSONUtil.createObj();
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                obj.set(kv[0], kv[1]);
            }
        }
        return obj;
    }

    private String fenToYuan(String fen) {
        if (StrUtil.isBlank(fen)) {
            return null;
        }
        try {
            return new BigDecimal(fen).movePointLeft(2).toPlainString();
        } catch (Exception e) {
            return fen;
        }
    }
}
