/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;

/**
 * 从经过网关清洗的请求头提取客户端网络与设备信息。
 *
 * @author lyq
 */
public final class ClientRequestInfoUtil {

    private ClientRequestInfoUtil() {
    }

    /**
     * 只信本机/内网反代的 X-Forwarded-For，避免客户端伪造公网 IP。
     * 对端不是可信代理时直接用 RemoteAddr，不采转发头。
     */
    public static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        // 直连对端地址；只有它是本机或内网反代时才采转发头
        String remoteIp = request.getRemoteAddr();
        if (isTrustedProxy(remoteIp)) {
            // X-Forwarded-For 可能是链式，只取最左边第一个客户端 IP
            String forwarded = firstIp(request.getHeader("X-Forwarded-For"));
            if (StrUtil.isNotBlank(forwarded)) {
                return limit(forwarded, 64);
            }
            // 没有 XFF 时再看 Nginx 常用的 X-Real-IP
            String realIp = request.getHeader("X-Real-IP");
            if (StrUtil.isNotBlank(realIp)) {
                return limit(realIp, 64);
            }
        }
        // 非内网直连，不采转发头，防伪造
        return limit(remoteIp, 64);
    }

    /** 设备号来自网关透传的 X-Device-Id。 */
    public static String deviceId(HttpServletRequest request) {
        return request == null ? null : limit(request.getHeader("X-Device-Id"), 128);
    }

    /** 逗号分隔的转发链只取第一个。 */
    private static String firstIp(String value) {
        return StrUtil.isBlank(value) ? null : value.split(",", 2)[0].trim();
    }

    /** 截断过长 IP/设备号，避免脏头撑爆落库字段。 */
    private static String limit(String value, int length) {
        if (StrUtil.isBlank(value)) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= length ? trimmed : trimmed.substring(0, length);
    }

    /**
     * 本机 loopback 与 RFC1918 私网视为可信反代。
     * 公网对端即使带了 XFF 也不信。
     */
    private static boolean isTrustedProxy(String ip) {
        return StrUtil.isNotBlank(ip) && ("127.0.0.1".equals(ip) || "::1".equals(ip)
                || ip.startsWith("10.") || ip.startsWith("192.168.")
                || ip.matches("^172\\.(1[6-9]|2\\d|3[01])\\..*"));
    }
}
