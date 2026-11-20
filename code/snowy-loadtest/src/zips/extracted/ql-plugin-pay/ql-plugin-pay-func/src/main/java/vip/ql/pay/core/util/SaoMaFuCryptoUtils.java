/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.SecureUtil;
import cn.hutool.crypto.digest.DigestUtil;

import java.util.Map;
import java.util.TreeMap;

/**
 * 扫码富：DES 报文 + SHA256 信封签名（对齐线上 AlgorithmUtils / ApiUtils）
 *
 * @author lyq
 */
public final class SaoMaFuCryptoUtils {

    private SaoMaFuCryptoUtils() {
    }

    public static String sha256Upper(String data) {
        return DigestUtil.sha256Hex(data).toUpperCase();
    }

    public static String desEncryptBase64(String plain, String msgKey) {
        assertKey(msgKey);
        return SecureUtil.des(msgKey.getBytes()).encryptBase64(plain);
    }

    public static String desDecryptBase64(String cipherBase64, String msgKey) {
        assertKey(msgKey);
        return SecureUtil.des(msgKey.getBytes()).decryptStr(Base64.decode(cipherBase64));
    }

    /**
     * 签名串：TreeMap ASCII，跳过空值与 sign；末尾 &amp;key={signKey}
     */
    public static String buildSignPayload(Map<String, String> envelope, String signKey) {
        TreeMap<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> e : envelope.entrySet()) {
            if ("sign".equalsIgnoreCase(e.getKey())) {
                continue;
            }
            if (StrUtil.isNotBlank(e.getValue())) {
                sorted.put(e.getKey(), e.getValue());
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(e.getKey()).append("=").append(e.getValue());
        }
        sb.append("&key=").append(signKey);
        return sb.toString();
    }

    public static String signEnvelope(Map<String, String> envelope, String signKey) {
        return sha256Upper(buildSignPayload(envelope, signKey));
    }

    public static boolean verifyEnvelope(Map<String, String> envelope, String signKey, String sign) {
        if (StrUtil.isBlank(sign) || StrUtil.isBlank(signKey)) {
            return false;
        }
        return signEnvelope(envelope, signKey).equalsIgnoreCase(sign.trim());
    }

    private static void assertKey(String key) {
        if (StrUtil.isBlank(key) || key.length() % 8 != 0) {
            throw new IllegalArgumentException("扫码富 msgKey 长度必须为 8 的倍数");
        }
    }
}
