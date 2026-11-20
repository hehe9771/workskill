/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;

/**
 * 汇聚支付 MD5 签名（对齐线上 Md5_Sign.SignByMD5：字段串 + apiKey → MD5 大写）
 *
 * @author lyq
 */
public final class JoinPaySignUtils {

    private JoinPaySignUtils() {
    }

    public static String sign(String buildSignStr, String apiKey) {
        return DigestUtil.md5Hex(StrUtil.nullToEmpty(buildSignStr) + StrUtil.nullToEmpty(apiKey)).toUpperCase();
    }

    public static boolean verify(String buildSignStr, String apiKey, String hmac) {
        if (StrUtil.isBlank(hmac)) {
            return false;
        }
        return sign(buildSignStr, apiKey).equalsIgnoreCase(hmac.trim());
    }
}
