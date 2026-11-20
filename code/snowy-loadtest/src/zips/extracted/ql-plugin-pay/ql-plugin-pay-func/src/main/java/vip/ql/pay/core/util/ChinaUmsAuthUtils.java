/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.crypto.digest.DigestUtil;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 银联商务 OPEN-BODY-SIG（对齐线上 ChinaumsPayFactory.getAuthorization）
 *
 * @author lyq
 */
public final class ChinaUmsAuthUtils {

    private ChinaUmsAuthUtils() {
    }

    public static String buildAuthorization(String appId, String appKey, String timestamp, String nonce, String bodyJson) {
        String signature = calculateSignature(appId, appKey, timestamp, nonce, bodyJson);
        return "OPEN-BODY-SIG AppId=\"" + appId + "\", Timestamp=\"" + timestamp
                + "\", Nonce=\"" + nonce + "\", Signature=\"" + signature + "\"";
    }

    public static boolean verifySignature(String appId, String appKey, String timestamp, String nonce,
                                          String bodyJson, String signature) {
        if (StrUtil.hasBlank(appId, appKey, timestamp, nonce, signature)) {
            return false;
        }
        String expected = calculateSignature(appId, appKey, timestamp, nonce, bodyJson);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                signature.getBytes(StandardCharsets.UTF_8));
    }

    private static String calculateSignature(String appId, String appKey, String timestamp,
                                             String nonce, String bodyJson) {
        String bodyHash = DigestUtil.sha256Hex(bodyJson == null ? "" : bodyJson);
        String s1 = StrUtil.nullToEmpty(appId) + timestamp + nonce + bodyHash;
        HMac hmac = new HMac(HmacAlgorithm.HmacSHA256, appKey.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(hmac.digest(s1.getBytes(StandardCharsets.UTF_8)));
    }

    public static String newNonce() {
        return UUID.randomUUID().toString().replace("-", "");
    }

    /**
     * 支付结果通知是表单，signType=SHA256：参数按名排序后拼接，末尾直接加通讯密钥再做 SHA256。
     */
    public static boolean verifyFormSign(Map<String, String> params, String commKey, String sign) {
        if (params == null || StrUtil.hasBlank(commKey, sign)) {
            return false;
        }
        String expected = formSign(params, commKey);
        return MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8),
                sign.trim().toUpperCase().getBytes(StandardCharsets.UTF_8));
    }

    public static String formSign(Map<String, String> params, String commKey) {
        List<String> keys = new ArrayList<>(params.keySet());
        Collections.sort(keys);
        StringBuilder text = new StringBuilder();
        for (String key : keys) {
            if ("sign".equalsIgnoreCase(key)) {
                continue;
            }
            String value = params.get(key);
            if (StrUtil.isBlank(value)) {
                continue;
            }
            if (text.length() > 0) {
                text.append('&');
            }
            text.append(key).append('=').append(value);
        }
        text.append(StrUtil.nullToEmpty(commKey));
        return DigestUtil.sha256Hex(text.toString()).toUpperCase();
    }
}
