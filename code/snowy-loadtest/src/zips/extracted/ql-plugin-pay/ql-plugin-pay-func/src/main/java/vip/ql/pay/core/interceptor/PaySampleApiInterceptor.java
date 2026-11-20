/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.web.servlet.HandlerInterceptor;
import vip.ql.pay.core.config.QlPayProperties;

import java.util.Set;

/**
 * Snowy 演示下单接口拦截：默认 404，回调地址放行。
 *
 * @author lyq
 **/
public class PaySampleApiInterceptor implements HandlerInterceptor {

    private static final Set<String> SAMPLE_PATHS = Set.of(
            "/pay/wx/codePay",
            "/pay/wx/qrPay",
            "/pay/wx/jsPay",
            "/pay/wx/h5Pay",
            "/pay/wx/authUrl",
            "/pay/wx/accountQuery",
            "/pay/ali/codePay",
            "/pay/ali/qrPay",
            "/pay/ali/pcPay",
            "/pay/ali/wapPay",
            "/pay/ali/accountQuery"
    );

    private static final Set<String> NOTIFY_PATHS = Set.of(
            "/pay/wx/notifyUrl",
            "/pay/wx/refundNotifyUrl",
            "/pay/wx/authNotifyUrl",
            "/pay/ali/notifyUrl"
    );

    private static final String NOTIFY_PREFIX = "/pay/notify";

    private final QlPayProperties properties;

    public PaySampleApiInterceptor(QlPayProperties properties) {
        this.properties = properties;
    }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (properties.isSampleApiEnabled()) {
            return true;
        }
        if (isNotify(request)) {
            return true;
        }
        if (isSample(request)) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return false;
        }
        return true;
    }

    private boolean isSample(HttpServletRequest request) {
        return hitsAny(request, SAMPLE_PATHS);
    }

    private boolean isNotify(HttpServletRequest request) {
        return hitsAny(request, NOTIFY_PATHS) || hasPrefix(request, NOTIFY_PREFIX);
    }

    private boolean hitsAny(HttpServletRequest request, Set<String> paths) {
        for (String path : paths) {
            if (hits(request, path)) {
                return true;
            }
        }
        return false;
    }

    private boolean hits(HttpServletRequest request, String expected) {
        return pathEquals(request.getRequestURI(), expected)
                || pathEquals(request.getServletPath(), expected);
    }

    private boolean hasPrefix(HttpServletRequest request, String prefix) {
        return pathHasPrefix(request.getRequestURI(), prefix)
                || pathHasPrefix(request.getServletPath(), prefix);
    }

    private static boolean pathEquals(String actual, String expected) {
        String path = normalize(actual);
        return path.equals(expected) || path.endsWith(expected);
    }

    private static boolean pathHasPrefix(String actual, String prefix) {
        String path = normalize(actual);
        int idx = path.indexOf(prefix);
        if (idx < 0) {
            return false;
        }
        int after = idx + prefix.length();
        return after == path.length() || path.charAt(after) == '/';
    }

    private static String normalize(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        int query = raw.indexOf('?');
        String path = query >= 0 ? raw.substring(0, query) : raw;
        if (path.length() > 1 && path.endsWith("/")) {
            return path.substring(0, path.length() - 1);
        }
        return path;
    }
}
