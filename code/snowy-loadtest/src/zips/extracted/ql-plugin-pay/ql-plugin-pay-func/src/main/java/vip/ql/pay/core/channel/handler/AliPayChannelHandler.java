/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.config.PayConfigure;
import vip.ql.pay.modular.ali.param.PayAliPcParam;
import vip.ql.pay.modular.ali.param.PayAliQrParam;
import vip.ql.pay.modular.ali.param.PayAliWapParam;
import vip.ql.pay.modular.ali.service.PayAliService;
import vip.ql.pay.modular.order.entity.PayOrder;
import com.ijpay.alipay.AliPayApiConfigKit;

/**
 * 官方支付宝通道
 *
 * @author lyq
 */
@Component
public class AliPayChannelHandler implements PayChannelHandler {

    @Resource
    private PayAliService payAliService;

    @Override
    public String platform() {
        return PayPlatformEnum.ALIPAY.getValue();
    }

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        // preparePay 等不经 /pay/ali/** 拦截器，需主动灌入支付宝配置
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        String tradeType = resolveTradeType(param);
        if ("PC".equalsIgnoreCase(tradeType)) {
            PayAliPcParam pcParam = new PayAliPcParam();
            pcParam.setOutTradeNo(payOrder.getOutTradeNo());
            String form = payAliService.pcPay(pcParam);
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("FORM")
                    .formHtml(form)
                    .rawBody(form)
                    .requestBody(JSONUtil.toJsonStr(pcParam))
                    .build();
        }
        if ("NATIVE".equalsIgnoreCase(tradeType) || "QR".equalsIgnoreCase(tradeType)) {
            PayAliQrParam qrParam = new PayAliQrParam();
            qrParam.setOutTradeNo(payOrder.getOutTradeNo());
            String qr = payAliService.qrPay(qrParam);
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("NATIVE")
                    .payUrl(qr)
                    .rawBody(qr)
                    .requestBody(JSONUtil.toJsonStr(qrParam))
                    .build();
        }
        if ("APP".equalsIgnoreCase(tradeType)) {
            String orderStr = payAliService.appPay(payOrder.getOutTradeNo());
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("APP")
                    .rawBody(orderStr)
                    .payUrl(orderStr)
                    .requestBody(JSONUtil.createObj().set("outTradeNo", payOrder.getOutTradeNo()).set("tradeType", "APP").toString())
                    .build();
        }
        // 默认 WAP
        PayAliWapParam wapParam = new PayAliWapParam();
        wapParam.setOutTradeNo(payOrder.getOutTradeNo());
        if (param != null) {
            wapParam.setReturnUrl(param.getReturnUrl());
        }
        String form = payAliService.wapPay(wapParam);
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType("FORM")
                .formHtml(form)
                .rawBody(form)
                .requestBody(JSONUtil.toJsonStr(wapParam))
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        // 官方支付宝验签依赖 HttpServletRequest 证书链路，统一入口暂未接入；失败关闭避免误 ACK
        return PayChannelNotifyResult.builder()
                .success(false)
                .verified(false)
                .verifyMessage("官方支付宝请使用 /pay/ali/notifyUrl 回调入口")
                .rawBody(body)
                .payPlatform(platform())
                .build();
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        payAliService.doRefund(payOrder, refundAmount);
    }

    @Override
    public void close(PayOrder payOrder) {
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        payAliService.doClose(payOrder);
    }

    @Override
    public void sync(PayOrder payOrder) {
        AliPayApiConfigKit.setThreadLocalAliPayApiConfig(PayConfigure.getAliPayApiConfig());
        payAliService.doSyncForTradeQuery(payOrder);
    }

    private String resolveTradeType(PayPrepareParam param) {
        if (param != null && StrUtil.isNotBlank(param.getTradeType())) {
            return param.getTradeType();
        }
        if (param == null || StrUtil.isBlank(param.getPaySource())) {
            return "WAP";
        }
        return switch (param.getPaySource().toLowerCase()) {
            case "pc" -> "PC";
            case "android", "ios", "app" -> "APP";
            case "native", "qr" -> "NATIVE";
            case "zfb", "mini" -> "WAP";
            default -> "WAP";
        };
    }
}
