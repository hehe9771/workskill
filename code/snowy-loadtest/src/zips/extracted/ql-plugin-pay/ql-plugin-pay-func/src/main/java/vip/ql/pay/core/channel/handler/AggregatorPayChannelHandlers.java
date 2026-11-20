/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.util.PayMd5SignUtils;
import vip.ql.pay.core.util.PayNotifySecurityUtils;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.service.PayChannelRoutingService;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.order.enums.PayOrderPayStatusEnum;
import vip.ql.pay.modular.order.service.PayOrderService;
import vip.ql.pay.modular.order.support.PayRefundApplyHelper;

import java.util.HashMap;
import java.util.Map;

/**
 * 通用 HTTP 聚合通道：快钱/中金（扫码富/银联/汇聚已拆到独立 Handler）
 *
 * @author lyq
 */
abstract class AbstractHttpAggregatorHandler implements PayChannelHandler {

    @Resource
    protected PayChannelRoutingService routingService;
    @Lazy
    @Resource
    protected PayOrderService payOrderService;

    @Resource
    protected PayRefundApplyHelper payRefundApplyHelper;

    protected abstract String pluginCode();

    protected abstract String defaultPayWay();

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        PayRouteResult route = routingService.route(payOrder, pluginCode());
        JSONObject cfg = routingService.parseConfig(route.getPluginConfig());
        String payUrl = cfg.getStr("pay_url");
        if (StrUtil.isBlank(payUrl)) {
            throw new CommonException("{} 未配置 pay_url", pluginCode());
        }
        Map<String, Object> req = new HashMap<>();
        req.put("outTradeNo", payOrder.getOutTradeNo());
        req.put("amount", payOrder.getOrderAmount());
        req.put("subject", payOrder.getSubject());
        req.put("body", payOrder.getBody());
        req.put("mchId", route.getMerchant().getMchId());
        req.put("payWay", defaultPayWay());
        req.put("notifyUrl", StrUtil.blankToDefault(route.getMerchant().getNotifyUrl(), cfg.getStr("notify_url")));
        if (param != null) {
            req.put("openId", param.getOpenId());
            req.put("clientIp", param.getClientIp());
            req.put("paySource", param.getPaySource());
            req.put("returnUrl", param.getReturnUrl());
        }
        String key = cfg.getStr("key");
        if (StrUtil.isNotBlank(key)) {
            Map<String, String> signMap = new HashMap<>();
            req.forEach((k, v) -> {
                if (v != null) {
                    signMap.put(k, String.valueOf(v));
                }
            });
            req.put("sign", PayMd5SignUtils.generateSign(signMap, key));
        }
        String respBody = HttpRequest.post(payUrl)
                .body(JSONUtil.toJsonStr(req))
                .contentType("application/json")
                .timeout(20000)
                .execute()
                .body();
        JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj().set("raw", respBody);
        String thirdNo = resp.getStr("thirdTradeNo", resp.getStr("pre_order", resp.getStr("tn", String.valueOf(IdWorker.getId()))));
        payOrder.setChannelCode(pluginCode());
        payOrder.setFeeRate(route.getFeeRate() == null ? java.math.BigDecimal.ZERO : route.getFeeRate());
        payOrder.setMerchantId(route.getMerchant().getMchId());
        payOrder.setThirdTradeNo(thirdNo);
        payOrder.setRequestRaw(JSONUtil.toJsonStr(req));
        payOrder.setPayBody(resp.toString());
        if (param != null) {
            payOrder.setPaySource(param.getPaySource());
            payOrder.setClientIp(param.getClientIp());
            payOrder.setPayUserId(param.getOpenId());
        }
        payOrderService.updateById(payOrder);

        JSONObject js = resp.getJSONObject("jspay_info");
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
                    .channelCode(pluginCode())
                    .merchantId(route.getMerchant().getMchId())
                    .build();
        }
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType(StrUtil.isNotBlank(resp.getStr("payUrl")) ? "REDIRECT" : "RAW")
                .payUrl(resp.getStr("payUrl", resp.getStr("codeUrl")))
                .formHtml(resp.getStr("formHtml"))
                .rawBody(resp.toString())
                .thirdTradeNo(thirdNo)
                .channelCode(pluginCode())
                .merchantId(route.getMerchant().getMchId())
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        JSONObject json = JSONUtil.isTypeJSON(body) ? JSONUtil.parseObj(body) : formToJson(body);
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(pluginCode()));
        String key = cfg.getStr("key");
        boolean verified = true;
        String verifyMessage = null;
        if (StrUtil.isNotBlank(key)) {
            Map<String, String> signMap = new HashMap<>();
            json.forEach((k, v) -> {
                if (v != null) {
                    signMap.put(k, String.valueOf(v));
                }
            });
            String sign = json.getStr("sign");
            verified = PayMd5SignUtils.verifySign(signMap, key, sign);
            if (!verified) {
                verifyMessage = pluginCode() + " 回调验签失败";
            }
        } else {
            verified = false;
            verifyMessage = pluginCode() + " 未配置签名密钥，拒绝回调";
        }
        boolean success = isSuccess(json);
        String outTradeNo = json.getStr("outTradeNo", json.getStr("out_trade_no", json.getStr("third_order")));
        String thirdTradeNo = json.getStr("thirdTradeNo", json.getStr("pre_order"));
        String status = json.getStr("status", json.getStr("trade_status", json.getStr("result_code")));
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .refundNo(json.getStr("refundNo", json.getStr("refund_no", json.getStr("outRequestNo"))))
                .tradeNo(json.getStr("tradeNo", json.getStr("transaction_id", json.getStr("channel_order_id"))))
                .thirdTradeNo(thirdTradeNo)
                .merchantId(json.getStr("mchId", json.getStr("merchant_id", json.getStr("mch_id"))))
                .channelCode(pluginCode())
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verifyMessage)
                .payAmount(json.getStr("amount", json.getStr("total_amount")))
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(thirdTradeNo, outTradeNo) + ":" + status)
                .notifyTimestamp(verified ? PayNotifySecurityUtils.nowEpochSeconds() : null)
                .build();
    }

    @Override
    public PayChannelNotifyResult parseRefundNotify(String body) {
        return parseNotify(body);
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(pluginCode()));
        String refundUrl = cfg.getStr("refund_url");
        if (StrUtil.isBlank(refundUrl)) {
            throw new CommonException("{} 未配置 refund_url", pluginCode());
        }
        payRefundApplyHelper.refund(payOrder, refundAmount, (refundNo, reqSnapshot, persistReq) -> {
            JSONObject req = JSONUtil.createObj()
                    .set("outTradeNo", payOrder.getOutTradeNo())
                    .set("thirdTradeNo", payOrder.getThirdTradeNo())
                    .set("refundAmount", refundAmount)
                    .set("refundNo", refundNo)
                    .set("mchId", payOrder.getMerchantId());
            persistReq.accept(req.toString());
            String respBody = HttpRequest.post(refundUrl)
                    .body(req.toString())
                    .contentType("application/json")
                    .timeout(20000)
                    .execute()
                    .body();
            JSONObject resp = JSONUtil.isTypeJSON(respBody) ? JSONUtil.parseObj(respBody) : JSONUtil.createObj().set("raw", respBody);
            if (!isRefundSuccess(resp)) {
                throw new CommonException("{} 退款失败：{}", pluginCode(), resp);
            }
            PayRefundApplyHelper.ChannelRefundResult result = new PayRefundApplyHelper.ChannelRefundResult();
            result.success = true;
            result.tradeNo = resp.getStr("tradeNo", resp.getStr("refundId", refundNo));
            result.reqRaw = req.toString();
            result.respRaw = respBody;
            return result;
        });
    }

    @Override
    public void close(PayOrder payOrder) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(pluginCode()));
        String closeUrl = cfg.getStr("close_url");
        if (StrUtil.isNotBlank(closeUrl)) {
            HttpRequest.post(closeUrl)
                    .body(JSONUtil.createObj()
                            .set("outTradeNo", payOrder.getOutTradeNo())
                            .set("thirdTradeNo", payOrder.getThirdTradeNo())
                            .set("mchId", payOrder.getMerchantId())
                            .toString())
                    .contentType("application/json")
                    .timeout(15000)
                    .execute();
        }
    }

    protected boolean isSuccess(JSONObject json) {
        String status = json.getStr("status", json.getStr("trade_status", json.getStr("result_code")));
        return "2".equals(status) || "SUCCESS".equalsIgnoreCase(status)
                || "TRADE_SUCCESS".equalsIgnoreCase(status) || "00".equals(status)
                || Boolean.TRUE.equals(json.getBool("success"));
    }

    protected boolean isRefundSuccess(JSONObject json) {
        return isSuccess(json) || "0".equals(json.getStr("error_code")) || "10".equals(json.getStr("status"));
    }

    protected JSONObject formToJson(String body) {
        JSONObject obj = JSONUtil.createObj();
        if (StrUtil.isBlank(body)) {
            return obj;
        }
        for (String part : body.split("&")) {
            String[] kv = part.split("=", 2);
            if (kv.length == 2) {
                obj.set(kv[0], kv[1]);
            }
        }
        return obj;
    }
}

@Component
class FastMoneyPayChannelHandler extends AbstractHttpAggregatorHandler {
    @Override public String platform() { return PayPlatformEnum.FAST_MONEY.getValue(); }
    @Override protected String pluginCode() { return "FASTMONEY"; }
    @Override protected String defaultPayWay() { return "WX"; }
}

@Component
class FastAlipayPayChannelHandler extends AbstractHttpAggregatorHandler {
    @Override public String platform() { return PayPlatformEnum.FAST_ALIPAY.getValue(); }
    @Override protected String pluginCode() { return "FASTMONEY"; }
    @Override protected String defaultPayWay() { return "ALI"; }
}

@Component
class QuickPayChannelHandler extends AbstractHttpAggregatorHandler {
    @Override public String platform() { return PayPlatformEnum.QUICK_PAY.getValue(); }
    @Override protected String pluginCode() { return "FASTMONEY"; }
    @Override protected String defaultPayWay() { return "QUICK"; }
}

@Component
class ZjzfPayChannelHandler extends AbstractHttpAggregatorHandler {
    @Override public String platform() { return PayPlatformEnum.ZJZF.getValue(); }
    @Override protected String pluginCode() { return "ZJZF"; }
    @Override protected String defaultPayWay() { return "WX"; }
    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        // 中金官方 SDK（cpcn-payment-api）依赖本地 jar；生产推荐配置 decrypt_gateway 解密后走统一回调
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(pluginCode()));
        if (StrUtil.isBlank(cfg.getStr("pay_url"))) {
            throw new CommonException("中金支付未配置 pay_url。请安装 cpcn-payment-api/SADK 到 ql-plugin-pay-func/lib 并配置网关地址，或配置 decrypt_gateway 由前置网关解密");
        }
        return super.pay(payOrder, param);
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        JSONObject cfg = routingService.parseConfig(routingService.requireConfig(pluginCode()));
        String decryptGateway = cfg.getStr("decrypt_gateway");
        String plain = body;
        if (StrUtil.isNotBlank(decryptGateway) && body.contains("digitalEnvelope")) {
            String decrypted = HttpRequest.post(decryptGateway)
                    .body(body)
                    .contentType("application/json")
                    .timeout(15000)
                    .execute()
                    .body();
            if (StrUtil.isNotBlank(decrypted)) {
                plain = decrypted;
            }
        }
        PayChannelNotifyResult base = super.parseNotify(plain);
        // 中金成功码 2000
        JSONObject json = JSONUtil.isTypeJSON(plain) ? JSONUtil.parseObj(plain) : formToJson(plain);
        String code = json.getStr("responseCode", json.getStr("Code", json.getStr("code")));
        boolean success = "2000".equals(code) || base.isSuccess();
        boolean verified = StrUtil.isBlank(cfg.getStr("decrypt_gateway"))
                ? (StrUtil.isNotBlank(base.getOutTradeNo()) && !body.contains("digitalEnvelope"))
                : StrUtil.isNotBlank(base.getOutTradeNo());
        return PayChannelNotifyResult.builder()
                .outTradeNo(StrUtil.blankToDefault(base.getOutTradeNo(), json.getStr("txSN", json.getStr("payNo"))))
                .refundNo(StrUtil.blankToDefault(base.getRefundNo(),
                        json.getStr("refundNo", json.getStr("refund_no", json.getStr("outRequestNo")))))
                .tradeNo(StrUtil.blankToDefault(base.getTradeNo(), json.getStr("traceNo")))
                .thirdTradeNo(StrUtil.blankToDefault(base.getThirdTradeNo(), json.getStr("txSN")))
                .merchantId(base.getMerchantId())
                .channelCode("ZJZF")
                .payPlatform(platform())
                .success(success)
                .verified(verified)
                .verifyMessage(verified ? null : "中金密文回调请配置 decrypt_gateway 解密，或安装 CPCN SDK")
                .payAmount(base.getPayAmount())
                .payTime(base.getPayTime())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(json.getStr("txSN"), base.getOutTradeNo()) + ":" + code)
                .notifyTimestamp(verified ? PayNotifySecurityUtils.nowEpochSeconds() : null)
                .build();
    }
}
