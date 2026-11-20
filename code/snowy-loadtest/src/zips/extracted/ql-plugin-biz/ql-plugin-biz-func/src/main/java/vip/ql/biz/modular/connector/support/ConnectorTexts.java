/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 快照脱敏、摘要、成功表达式。
 */
public final class ConnectorTexts {

    public static final int SNAPSHOT_LIMIT = 4000;

    private static final Pattern EXPRESSION = Pattern.compile("^\\$\\.([A-Za-z0-9_.]+)\\s*==\\s*(.+)$");

    private static final Pattern SENSITIVE_KEY = Pattern.compile("(?i).*(password|secret|token|sign|apikey|api_key|authorization|cookie|credential).*");

    private static final Set<String> SENSITIVE_HEADERS = Set.of(
            "authorization", "cookie", "x-api-key", "x-connector-signature");

    private ConnectorTexts() {
    }

    public static String truncate(String value) {
        if (value == null || value.length() <= SNAPSHOT_LIMIT) {
            return value;
        }
        return value.substring(0, SNAPSHOT_LIMIT);
    }

    public static String sha256(String value) {
        return DigestUtil.sha256Hex(value == null ? "" : value);
    }

    public static String traceId() {
        String fromMdc = org.slf4j.MDC.get("traceId");
        if (StrUtil.isBlank(fromMdc)) {
            fromMdc = org.slf4j.MDC.get("tid");
        }
        return StrUtil.blankToDefault(fromMdc, DigestUtil.md5Hex(String.valueOf(System.nanoTime())));
    }

    public static boolean sensitiveKey(String key) {
        return key != null && SENSITIVE_KEY.matcher(key).matches();
    }

    public static Map<String, String> maskHeaders(Map<String, String> headers) {
        Map<String, String> masked = new LinkedHashMap<>();
        if (headers == null) {
            return masked;
        }
        headers.forEach((key, value) -> {
            if (key != null && SENSITIVE_HEADERS.contains(key.toLowerCase(Locale.ROOT))) {
                masked.put(key, "***");
            } else {
                masked.put(key, value);
            }
        });
        return masked;
    }

    public static String maskPayload(String payload) {
        if (StrUtil.isBlank(payload)) {
            return payload;
        }
        String trimmed = payload.trim();
        if (trimmed.startsWith("{") || trimmed.startsWith("[")) {
            try {
                Object parsed = JSONUtil.parse(trimmed);
                return truncate(JSONUtil.toJsonStr(maskJson(parsed)));
            } catch (Exception ignored) {
                return truncate(payload);
            }
        }
        return truncate(payload);
    }

    public static String maskCmdJson(String json) {
        return maskPayload(json);
    }

    private static Object maskJson(Object node) {
        if (node instanceof JSONObject object) {
            JSONObject copy = new JSONObject();
            object.forEach((key, value) -> {
                if (sensitiveKey(String.valueOf(key)) && !(value instanceof JSONObject) && !(value instanceof JSONArray)) {
                    copy.set(key, "***");
                } else {
                    copy.set(key, maskJson(value));
                }
            });
            return copy;
        }
        if (node instanceof JSONArray array) {
            JSONArray copy = new JSONArray();
            array.forEach(item -> copy.add(maskJson(item)));
            return copy;
        }
        return node;
    }

    /**
     * 空表达式时 HTTP 2xx 即成功；否则按 $.field == literal 再判一次。
     */
    public static boolean success(String expression, int httpStatus, String body) {
        if (httpStatus < 200 || httpStatus >= 300) {
            return false;
        }
        if (StrUtil.isBlank(expression)) {
            return true;
        }
        Matcher matcher = EXPRESSION.matcher(expression.trim());
        if (!matcher.matches() || StrUtil.isBlank(body)) {
            return false;
        }
        Object actual;
        try {
            actual = JSONUtil.parseObj(body).getByPath(matcher.group(1));
        } catch (Exception ex) {
            return false;
        }
        return literalEquals(actual, matcher.group(2).trim());
    }

    private static boolean literalEquals(Object actual, String literal) {
        if (actual == null) {
            return "null".equals(literal);
        }
        if ((literal.startsWith("\"") && literal.endsWith("\"")) || (literal.startsWith("'") && literal.endsWith("'"))) {
            return literal.substring(1, literal.length() - 1).equals(String.valueOf(actual));
        }
        if ("true".equalsIgnoreCase(literal) || "false".equalsIgnoreCase(literal)) {
            return Boolean.parseBoolean(literal) == Boolean.parseBoolean(String.valueOf(actual));
        }
        try {
            return new java.math.BigDecimal(literal).compareTo(new java.math.BigDecimal(String.valueOf(actual))) == 0;
        } catch (Exception ex) {
            return literal.equals(String.valueOf(actual));
        }
    }

    public static String headerIgnoreCase(Map<String, String> headers, String name) {
        if (headers == null || name == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : headers.entrySet()) {
            if (name.equalsIgnoreCase(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
