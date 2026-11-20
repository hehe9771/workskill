/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.channel.handler;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.api.pojo.PayPrepareParam;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelPayResult;
import vip.ql.pay.core.config.PayConfigure;
import vip.ql.pay.core.wx.WxPayApiConfigKit;
import vip.ql.pay.modular.order.entity.PayOrder;
import vip.ql.pay.modular.wx.param.PayWxH5Param;
import vip.ql.pay.modular.wx.param.PayWxJsParam;
import vip.ql.pay.modular.wx.param.PayWxQrParam;
import vip.ql.pay.modular.wx.service.PayWxService;

/**
 * 官方微信支付通道
 *
 * @author lyq
 */
@Component
public class WxPayChannelHandler implements PayChannelHandler {

    @Resource
    private PayWxService payWxService;

    @Override
    public String platform() {
        return PayPlatformEnum.WXPAY.getValue();
    }

    @Override
    public PayChannelPayResult pay(PayOrder payOrder, PayPrepareParam param) {
        // preparePay/代理申请等不经 /pay/wx/** 拦截器，需主动灌入 WxPay 配置
        ensureWxPayConfig();
        String tradeType = resolveTradeType(param);
        if ("NATIVE".equalsIgnoreCase(tradeType)) {
            PayWxQrParam qrParam = new PayWxQrParam();
            qrParam.setOutTradeNo(payOrder.getOutTradeNo());
            String codeUrl = payWxService.qrPay(qrParam);
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("NATIVE")
                    .payUrl(codeUrl)
                    .rawBody(codeUrl)
                    .requestBody(JSONUtil.toJsonStr(qrParam))
                    .build();
        }
        if ("H5".equalsIgnoreCase(tradeType) || "MWEB".equalsIgnoreCase(tradeType)) {
            PayWxH5Param h5Param = new PayWxH5Param();
            h5Param.setOutTradeNo(payOrder.getOutTradeNo());
            String h5Url = payWxService.h5Pay(h5Param);
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("H5")
                    .payUrl(h5Url)
                    .rawBody(h5Url)
                    .requestBody(JSONUtil.toJsonStr(h5Param))
                    .build();
        }
        if ("APP".equalsIgnoreCase(tradeType)) {
            JSONObject appParams = payWxService.appPay(payOrder.getOutTradeNo());
            return PayChannelPayResult.builder()
                    .paid(false)
                    .invokeType("APP")
                    .appId(appParams.getStr("appId"))
                    .partnerId(appParams.getStr("partnerId"))
                    .prepayId(appParams.getStr("prepayId"))
                    .timeStamp(appParams.getStr("timeStamp"))
                    .nonceStr(appParams.getStr("nonceStr"))
                    .packageValue(appParams.getStr("package"))
                    .signType(appParams.getStr("signType"))
                    .paySign(appParams.getStr("paySign"))
                    .rawBody(appParams.toString())
                    .requestBody(JSONUtil.createObj().set("outTradeNo", payOrder.getOutTradeNo()).set("tradeType", "APP").toString())
                    .build();
        }
        // 默认 JSAPI
        String openId = param.getOpenId();
        if (StrUtil.isBlank(openId)) {
            if (StrUtil.isBlank(param.getCode())) {
                throw new CommonException("微信 JSAPI 支付需要 code 或 openId");
            }
            openId = payWxService.resolveMiniProgramOpenId(param.getCode());
        }
        PayWxJsParam jsParam = new PayWxJsParam();
        jsParam.setOutTradeNo(payOrder.getOutTradeNo());
        jsParam.setOpenid(openId);
        JSONObject payParams = payWxService.jsPay(jsParam);
        return PayChannelPayResult.builder()
                .paid(false)
                .invokeType("JSAPI")
                .appId(payParams.getStr("appId"))
                .timeStamp(payParams.getStr("timeStamp"))
                .nonceStr(payParams.getStr("nonceStr"))
                .packageValue(payParams.getStr("package"))
                .signType(payParams.getStr("signType"))
                .paySign(payParams.getStr("paySign"))
                .rawBody(payParams.toString())
                .requestBody(JSONUtil.toJsonStr(jsParam))
                .build();
    }

    @Override
    public PayChannelNotifyResult parseNotify(String body) {
        // 官方微信验签依赖微信头签名，统一入口暂未接入；失败关闭避免误 ACK
        return PayChannelNotifyResult.builder()
                .success(false)
                .verified(false)
                .verifyMessage("官方微信请使用 /pay/wx/notifyUrl 回调入口")
                .rawBody(body)
                .payPlatform(platform())
                .build();
    }

    @Override
    public void refund(PayOrder payOrder, String refundAmount) {
        ensureWxPayConfig();
        payWxService.doRefund(payOrder, refundAmount);
    }

    @Override
    public void close(PayOrder payOrder) {
        ensureWxPayConfig();
        payWxService.doClose(payOrder);
    }

    @Override
    public void sync(PayOrder payOrder) {
        ensureWxPayConfig();
        payWxService.doSyncForTradeQuery(payOrder);
    }

    @Override
    public String notifySuccessResponse() {
        return "{\"code\":\"SUCCESS\",\"message\":\"成功\"}";
    }

    private static void ensureWxPayConfig() {
        WxPayApiConfigKit.setThreadLocalWxPayConfig(PayConfigure.getWxPayApiConfig());
    }

    private String resolveTradeType(PayPrepareParam param) {
        if (param != null && StrUtil.isNotBlank(param.getTradeType())) {
            return param.getTradeType();
        }
        if (param == null || StrUtil.isBlank(param.getPaySource())) {
            return "JSAPI";
        }
        return switch (param.getPaySource().toLowerCase()) {
            case "h5" -> "H5";
            case "android", "ios", "app" -> "APP";
            case "pc", "native" -> "NATIVE";
            default -> "JSAPI";
        };
    }
}
