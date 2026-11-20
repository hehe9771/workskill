/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.pay.core.channel.PayChannelNotifyResult;

import java.util.HashMap;
import java.util.Map;

/**
 * 扫码富回调解析：必须 DES 解密且信封验签通过，明文 JSON 不算已验签。
 *
 * @author lyq
 */
public final class SaoMaFuNotifyParser {

    private SaoMaFuNotifyParser() {
    }

    public static PayChannelNotifyResult parse(String body, String msgKey, String signKey, String platform) {
        ParsedPayload parsed = decryptAndVerify(body, msgKey, signKey);
        JSONObject json = parsed.json();
        boolean success = "SUCCESS".equalsIgnoreCase(json.getStr("payStatus"));
        String outTradeNo = json.getStr("outTradeNo");
        String orderNo = json.getStr("orderNo");
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .tradeNo(orderNo)
                .thirdTradeNo(orderNo)
                .merchantId(json.getStr("mercCode", json.getStr("platformMercCode")))
                .channelCode("SAOMAFU")
                .payPlatform(platform)
                .success(success)
                .verified(parsed.verified())
                .verifyMessage(parsed.verifyMessage())
                .payAmount(json.getStr("orderAmount", json.getStr("payAmount")))
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(orderNo, outTradeNo) + ":" + json.getStr("payStatus"))
                .notifyTimestamp(parsed.notifyTimestamp())
                .build();
    }

    public static PayChannelNotifyResult parseRefund(String body, String msgKey, String signKey, String platform) {
        ParsedPayload parsed = decryptAndVerify(body, msgKey, signKey);
        JSONObject json = parsed.json();
        String status = json.getStr("refundStatus", json.getStr("status"));
        boolean success = "SUCCESS".equalsIgnoreCase(status)
                || "REQUEST_SUCCESS".equalsIgnoreCase(status)
                || "0000".equals(status);
        String outTradeNo = json.getStr("payOrderNo", json.getStr("merOrderNo"));
        String refundNo = json.getStr("outTradeNo");
        String channelRefundNo = json.getStr("refundNo", json.getStr("orderNo"));
        return PayChannelNotifyResult.builder()
                .outTradeNo(outTradeNo)
                .refundNo(refundNo)
                .tradeNo(channelRefundNo)
                .thirdTradeNo(channelRefundNo)
                .merchantId(json.getStr("mercCode", json.getStr("platformMercCode")))
                .channelCode("SAOMAFU")
                .payPlatform(platform)
                .success(success)
                .verified(parsed.verified())
                .verifyMessage(parsed.verifyMessage())
                .payAmount(json.getStr("refundAmount"))
                .payTime(DateUtil.date())
                .rawBody(body)
                .payStatus(success ? "SUCCESS" : "PAYERROR")
                .notifyEventId(StrUtil.blankToDefault(channelRefundNo, refundNo) + ":" + status)
                .notifyTimestamp(parsed.notifyTimestamp())
                .build();
    }

    private static ParsedPayload decryptAndVerify(String body, String msgKey, String signKey) {
        JSONObject envelope = JSONUtil.parseObj(body);
        String cipher = envelope.getStr("reqData", envelope.getStr("respData"));
        String plain = body;
        boolean verified = false;
        String verifyMessage = null;
        Long notifyTimestamp = null;
        if (StrUtil.isNotBlank(cipher) && StrUtil.isNotBlank(msgKey) && StrUtil.isNotBlank(signKey)) {
            try {
                plain = SaoMaFuCryptoUtils.desDecryptBase64(cipher, msgKey);
                Map<String, String> envMap = new HashMap<>();
                envelope.forEach((k, v) -> {
                    if (v != null) {
                        envMap.put(k, String.valueOf(v));
                    }
                });
                envMap.put("reqData", plain);
                verified = SaoMaFuCryptoUtils.verifyEnvelope(envMap, signKey, envelope.getStr("sign"));
                if (!verified) {
                    verifyMessage = "扫码富回调验签失败";
                } else {
                    notifyTimestamp = resolveTimestamp(envelope);
                }
            } catch (Exception ex) {
                verifyMessage = "扫码富回调解密失败";
                plain = body;
                verified = false;
            }
        } else {
            verifyMessage = "扫码富回调缺少加密报文或密钥";
        }
        JSONObject json = JSONUtil.parseObj(plain);
        return new ParsedPayload(json, verified, verifyMessage, notifyTimestamp);
    }

    static Long resolveTimestamp(JSONObject envelope) {
        String raw = envelope.getStr("timestamp", envelope.getStr("timeStamp"));
        if (StrUtil.isBlank(raw)) {
            return System.currentTimeMillis() / 1000L;
        }
        try {
            long value = Long.parseLong(raw.trim());
            return value > 0 ? value : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private record ParsedPayload(JSONObject json, boolean verified, String verifyMessage, Long notifyTimestamp) {
    }
}
