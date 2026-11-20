/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.notify.controller;

import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.annotation.CommonLog;
import vip.ql.pay.api.enums.PayPlatformEnum;
import vip.ql.pay.core.channel.PayChannelHandler;
import vip.ql.pay.core.channel.PayChannelNotifyResult;
import vip.ql.pay.core.channel.PayChannelRegistry;
import vip.ql.pay.modular.notify.service.PayNotifyRecordService;
import vip.ql.pay.modular.order.service.PayOrderService;

import java.nio.charset.StandardCharsets;
import java.util.Map;

/**
 * 统一支付回调入口（失败关闭：验签/校验失败不 ACK success）
 *
 * @author lyq
 */
@Slf4j
@Tag(name = "支付回调")
@RestController
@RequestMapping("/pay/notify")
public class PayNotifyController {

    @Resource
    private PayChannelRegistry payChannelRegistry;

    @Resource
    private PayOrderService payOrderService;

    @Resource
    private PayNotifyRecordService payNotifyRecordService;

    @Operation(summary = "通道支付回调")
    @CommonLog("支付回调")
    @PostMapping("/{platform}")
    public String notify(@PathVariable("platform") String platform, HttpServletRequest request) {
        PayChannelHandler handler = payChannelRegistry.getRequired(normalize(platform));
        String body = readBody(request);
        PayChannelNotifyResult result;
        try {
            result = handler.parseNotifyWithAuthorization(body, request.getHeader("Authorization"));
        } catch (Exception e) {
            log.error("支付回调解析异常 platform={}", platform, e);
            payNotifyRecordService.record(platform, "PAY", body, null, "FAIL", e.getMessage());
            return handler.notifyFailResponse();
        }
        if (result == null || !result.isVerified()) {
            String msg = result == null ? "result=null" : result.getVerifyMessage();
            log.warn("支付回调拒绝 platform={} msg={}", platform, msg);
            payNotifyRecordService.record(platform, "PAY", body, result, "REJECT", msg);
            return handler.notifyFailResponse();
        }
        try {
            boolean ok = payOrderService.applyPayNotify(result);
            if (!ok) {
                log.warn("支付回调落库失败 platform={} outTradeNo={}", platform, result.getOutTradeNo());
                payNotifyRecordService.record(platform, "PAY", body, result, "FAIL", "applyPayNotify=false");
                return handler.notifyFailResponse();
            }
            payNotifyRecordService.record(platform, "PAY", body, result, "SUCCESS", null);
            return handler.notifySuccessResponse();
        } catch (Exception e) {
            log.error("支付回调处理异常 platform={} outTradeNo={}", platform, result.getOutTradeNo(), e);
            payNotifyRecordService.record(platform, "PAY", body, result, "FAIL", e.getMessage());
            return handler.notifyFailResponse();
        }
    }

    @Operation(summary = "通道退款回调")
    @CommonLog("退款回调")
    @PostMapping("/{platform}/refund")
    public String refundNotify(@PathVariable("platform") String platform, HttpServletRequest request) {
        PayChannelHandler handler = payChannelRegistry.getRequired(normalize(platform));
        String body = readBody(request);
        PayChannelNotifyResult result;
        try {
            result = handler.parseRefundNotifyWithAuthorization(body, request.getHeader("Authorization"));
        } catch (Exception e) {
            log.error("退款回调解析异常 platform={}", platform, e);
            payNotifyRecordService.record(platform, "REFUND", body, null, "FAIL", e.getMessage());
            return handler.notifyFailResponse();
        }
        if (result == null || !result.isVerified()) {
            payNotifyRecordService.record(platform, "REFUND", body, result, "REJECT",
                    result == null ? "result=null" : result.getVerifyMessage());
            return handler.notifyFailResponse();
        }
        try {
            boolean ok = payOrderService.applyRefundNotify(result);
            payNotifyRecordService.record(platform, "REFUND", body, result, ok ? "SUCCESS" : "FAIL",
                    ok ? null : "applyRefundNotify=false");
            return ok ? handler.notifySuccessResponse() : handler.notifyFailResponse();
        } catch (Exception e) {
            log.error("退款回调处理异常 platform={}", platform, e);
            payNotifyRecordService.record(platform, "REFUND", body, result, "FAIL", e.getMessage());
            return handler.notifyFailResponse();
        }
    }

    private String normalize(String platform) {
        if (StrUtil.isBlank(platform)) {
            return platform;
        }
        String upper = platform.toUpperCase();
        return switch (upper) {
            case "LESHUA" -> PayPlatformEnum.LESHUA_WX.getValue();
            case "LESHUA_ZFB", "LESHUA-ALI" -> PayPlatformEnum.LESHUA_ALI.getValue();
            case "WX", "WECHAT" -> PayPlatformEnum.WXPAY.getValue();
            case "ALI", "ALIPAY" -> PayPlatformEnum.ALIPAY.getValue();
            default -> upper;
        };
    }

    private String readBody(HttpServletRequest request) {
        try {
            String body = IoUtil.read(request.getInputStream(), StandardCharsets.UTF_8);
            if (StrUtil.isNotBlank(body)) {
                return body;
            }
        } catch (Exception ignored) {
        }
        Map<String, String[]> map = request.getParameterMap();
        if (ObjectUtil.isEmpty(map)) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        map.forEach((k, v) -> {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(k).append("=").append(v != null && v.length > 0 ? v[0] : "");
        });
        return sb.toString();
    }
}
