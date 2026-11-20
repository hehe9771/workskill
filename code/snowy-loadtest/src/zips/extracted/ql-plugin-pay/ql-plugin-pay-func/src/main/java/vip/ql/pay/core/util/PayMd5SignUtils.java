/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;

import java.util.Map;
import java.util.TreeMap;

/**
 * 聚合通道通用 MD5 签名（乐刷/汇聚等）
 *
 * @author lyq
 */
public final class PayMd5SignUtils {

    private PayMd5SignUtils() {
    }

    public static String generateSign(Map<String, String> params, String key) {
        TreeMap<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String name = entry.getKey();
            String value = entry.getValue();
            if (StrUtil.isNotBlank(value) && !"sign".equalsIgnoreCase(name)) {
                sorted.put(name, value);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
        }
        if (sb.length() > 0) {
            sb.deleteCharAt(sb.length() - 1);
        }
        sb.append("&key=").append(key);
        return DigestUtil.md5Hex(sb.toString()).toUpperCase();
    }

    /**
     * 校验回调 MD5 签名（忽略大小写）
     */
    public static boolean verifySign(Map<String, String> params, String key, String sign) {
        if (StrUtil.isBlank(key) || StrUtil.isBlank(sign) || params == null) {
            return false;
        }
        return generateSign(params, key).equalsIgnoreCase(sign.trim());
    }

    public static String toSortedQueryString(Map<String, String> param) {
        if (param == null || param.isEmpty()) {
            return "";
        }
        TreeMap<String, String> sorted = new TreeMap<>(param);
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> entry : sorted.entrySet()) {
            if (entry.getKey() == null) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append("&");
            }
            sb.append(entry.getKey()).append("=").append(entry.getValue() == null ? "" : entry.getValue());
        }
        return sb.toString();
    }
}
