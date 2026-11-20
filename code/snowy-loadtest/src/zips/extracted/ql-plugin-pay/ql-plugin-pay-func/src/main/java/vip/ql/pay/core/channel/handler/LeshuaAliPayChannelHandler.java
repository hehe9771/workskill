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
 * 乐刷支付宝
 *
 * @author lyq
 */
@Component
public class LeshuaAliPayChannelHandler implements PayChannelHandler {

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
        return PayPlatformEnum.LESHUA_ALI.getValue();
    }

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, "LESHUA");
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        Map<String, String> biz = new HashMap<>();
        biz.put("third_order", payOrder.getOutTradeNo());
        biz.put("amount", new BigDecimal(payOrder.getOrderAmount()).movePointRight(2).toBigInteger().toString());
        String notifyUrl = StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url"));
        if (StrUtil.isNotBlank(notifyUrl)) {
            biz.put("notify_url", notifyUrl);
        }
        biz.put("pay_way", StrUtil.blankToDefault(cfg.getStr("pay_way"), "ZFBZF"));
        if (StrUtil.isNotBlank(cfg.getStr("shop_no"))) {
            biz.put("shop_no", cfg.getStr("shop_no"));
        }
        if (param != null && StrUtil.isNotBlank(param.getOpenId())) {
            biz.put("buyer_id", param.getOpenId());
        }
        JSONObject resp = leshuaPayClient.pay(cfg.getStr("pay_url"), route.getMerchant().getMchId(), cfg.getStr("key"), biz);
        payOrder.setChannelCode("LESHUA");
        payOrder.setFeeRate(route.getFeeRate() == null ? java.math.BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(resp.getStr("pre_order"));
        payOrder.setRequestRaw(JSONUtil.toJsonStr(biz));
        payOrder.setPayBody(resp.toString());
        payOrderService.updateById(payOrder);
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType("RAW")
                .rawBody(resp.toString())
                .payUrl(resp.getStr("pay_url", resp.getStr("trade_no")))
                .thirdTradeNo(resp.getStr("pre_order"))
                .channelCode("LESHUA")
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        return parseNotify(body, "2");
    }

    private PayChannelNotifyResult parseNotify(String body, String successStatus) {
        JSONObject json = JSONUtil.isTypeJSON(body) ? JSONUtil.parseObj(body) : formToJson(body);
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig("LESHUA"));
        String key = cfg.getStr("key");
        Map<String, String> signMap = vip.ql.pay.core.util.PayNotifySecurityUtils.jsonToSignMap(json);
        String sign = json.getStr("sign");
        boolean verified = vip.ql.pay.core.util.PayMd5SignUtils.verifySign(signMap, key, sign);
        String status = json.getStr("status");
        boolean success = successStatus.equals(status);
        String outTradeNo = json.getStr("third_order", json.getStr("third_order_id"));
        String thirdTradeNo = json.getStr("pre_order", json.getStr("leshua_order_id"));
        String amountFen = json.getStr("amount");
        String payAmount = null;
        if (StrUtil.isNotBlank(amountFen)) {
            payAmount = new BigDecimal(amountFen).movePointLeft(2).toPlainString();
        }
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .refundNo(json.getStr("third_refund_order", json.getStr("third_refund_order_id")))
                .tradeNo(json.getStr("channel_order_id"))
                .thirdTradeNo(thirdTradeNo)
                .merchantId(json.getStr("merchant_id", json.getStr("merchantId")))
                .channelCode("LESHUA")
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "乐刷支付宝回调验签失败")
                .payAmount(payAmount)
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "TRADE_SUCCESS" : "PAYERROR")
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
        if (!"2".equals(status) && !"SUCCESS".equalsIgnoreCase(status)) {
            return;
        }
        String amountFen = resp.getStr("amount", resp.getStr("settlement_amount"));
        String payAmount = StrUtil.isNotBlank(amountFen)
                ? new BigDecimal(amountFen).movePointLeft(2).toPlainString()
                : payOrder.getOrderAmount();
        payOrderService.applyPayNotify(PayChannelNotifyResult.builder()
                .verified(true)
                .success(true)
                .outTradeNo(payOrder.getOutTradeNo())
                .tradeNo(resp.getStr("channel_order_id", payOrder.getTradeNo()))
                .thirdTradeNo(payOrder.getThirdTradeNo())
                .merchantId(payOrder.getMerchantId())
                .channelCode("LESHUA")
                .payPlatform(platform())
                .payAmount(payAmount)
                .payStatus("TRADE_SUCCESS")
                .payTime(DateUtil.date())
                .rawBody(resp.toString())
                .notifyEventId(payOrder.getThirdTradeNo() + ":QUERY")
                .notifyTimestamp(PayNotifySecurityUtils.nowEpochSeconds())
                .build());
    }

    @Override
    public String notifySuccessResponse() {
        return "000000";
    }

    private JSONObject formToJson(String body) {
        JSONObject obj = JSONUtil.createObj();
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                obj.set(kv[0], kv[1]);
            }
        }
        return obj;
    }
}
