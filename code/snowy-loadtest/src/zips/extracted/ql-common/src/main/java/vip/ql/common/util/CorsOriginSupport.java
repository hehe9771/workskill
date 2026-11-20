package vip.ql.common.util;

import cn.hutool.core.util.StrUtil;

/**
 * 按配置的域名白名单回写跨域来源头。空配置或来源不在名单里时不写这个头。
 */
public final class CorsOriginSupport {

    private CorsOriginSupport() {
    }

    public static String match(String requestOrigin, String allowedOrigins) {
        if (StrUtil.isBlank(requestOrigin) || StrUtil.isBlank(allowedOrigins)) {
            return null;
        }
        for (String item : allowedOrigins.split(",")) {
            String allowed = StrUtil.trim(item);
            if (requestOrigin.equals(allowed)) {
                return requestOrigin;
            }
        }
        return null;
    }
}
