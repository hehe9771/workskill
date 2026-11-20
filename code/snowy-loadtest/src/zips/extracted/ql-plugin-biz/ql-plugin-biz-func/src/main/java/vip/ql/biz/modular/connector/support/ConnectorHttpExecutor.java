/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.support;

import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.HMac;
import cn.hutool.crypto.digest.HmacAlgorithm;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.connector.entity.BizConnectorCredential;
import vip.ql.biz.modular.connector.entity.BizConnectorEndpoint;
import vip.ql.biz.modular.connector.entity.BizConnectorSystem;
import vip.ql.biz.modular.connector.model.ConnectorInvokeCmd;
import vip.ql.common.exception.CommonException;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 按系统配置发 HTTP，并追加认证头。
 */
@Component
public class ConnectorHttpExecutor {

    public ConnectorHttpOutcome execute(BizConnectorSystem system, BizConnectorEndpoint endpoint,
                                        BizConnectorCredential credential, String credentialJson,
                                        ConnectorInvokeCmd cmd) {
        String body = encodeBody(endpoint, cmd);
        Map<String, String> headers = new LinkedHashMap<>();
        if (cmd.getHeaders() != null) {
            headers.putAll(cmd.getHeaders());
        }
        if (ConnectorTexts.headerIgnoreCase(headers, "Content-Type") == null) {
            String format = StrUtil.blankToDefault(endpoint.getRequestFormat(), "JSON");
            if ("FORM".equalsIgnoreCase(format)) {
                headers.put("Content-Type", "application/x-www-form-urlencoded");
            } else if ("XML".equalsIgnoreCase(format)) {
                headers.put("Content-Type", "application/xml");
            } else {
                headers.put("Content-Type", "application/json");
            }
        }
        applyAuth(system.getAuthType(), credentialJson, headers, body);
        String url = buildUrl(system.getBaseUrl(), endpoint.getPath(), cmd);
        int connectTimeout = system.getConnectTimeoutMs() == null ? 3000 : system.getConnectTimeoutMs();
        int readTimeout = system.getReadTimeoutMs() == null ? 10000 : system.getReadTimeoutMs();
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(Math.max(connectTimeout, 1)))
                .build();
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofMillis(Math.max(readTimeout, 1)));
        headers.forEach(builder::header);
        String method = StrUtil.blankToDefault(endpoint.getHttpMethod(), "POST").toUpperCase();
        if ("GET".equals(method) || "DELETE".equals(method)) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.method(method, HttpRequest.BodyPublishers.ofString(body == null ? "" : body));
        }
        try {
            HttpResponse<String> response = client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            Map<String, String> responseHeaders = new LinkedHashMap<>();
            response.headers().map().forEach((key, values) -> {
                if (values != null && !values.isEmpty()) {
                    responseHeaders.put(key, String.join(",", values));
                }
            });
            ConnectorHttpOutcome outcome = new ConnectorHttpOutcome();
            outcome.setUrl(url);
            outcome.setMethod(method);
            outcome.setStatus(response.statusCode());
            outcome.setBody(response.body());
            outcome.setHeaders(responseHeaders);
            outcome.setRequestId(ConnectorTexts.headerIgnoreCase(responseHeaders, "Request-ID"));
            return outcome;
        } catch (Exception ex) {
            throw new CommonException("外部系统调用失败：{}", ex.getMessage());
        }
    }

    public void applyAuth(String authType, String credentialJson, Map<String, String> headers, String body) {
        String type = StrUtil.blankToDefault(authType, "NONE");
        if ("NONE".equals(type) || "MTLS".equals(type)) {
            if ("MTLS".equals(type)) {
                throw new CommonException("暂不支持双向证书认证");
            }
            return;
        }
        JSONObject json = StrUtil.isBlank(credentialJson) ? new JSONObject() : JSONUtil.parseObj(credentialJson);
        switch (type) {
            case "API_KEY" -> headers.put(json.getStr("headerName", "X-Api-Key"), json.getStr("headerValue", ""));
            case "BASIC" -> {
                String token = Base64.getEncoder().encodeToString(
                        (json.getStr("username", "") + ":" + json.getStr("password", "")).getBytes(StandardCharsets.UTF_8));
                headers.put("Authorization", "Basic " + token);
            }
            case "BEARER" -> headers.put("Authorization", "Bearer " + json.getStr("token", ""));
            case "OAUTH2" -> headers.put("Authorization",
                    StrUtil.blankToDefault(json.getStr("tokenType"), "Bearer") + " "
                            + StrUtil.blankToDefault(json.getStr("accessToken"), json.getStr("token")));
            case "SIGNATURE" -> {
                String secret = json.getStr("secret", "");
                String timestamp = String.valueOf(System.currentTimeMillis() / 1000);
                String sign = new HMac(HmacAlgorithm.HmacSHA256, secret.getBytes(StandardCharsets.UTF_8))
                        .digestHex(timestamp + "." + (body == null ? "" : body));
                headers.put(json.getStr("timestampHeader", "X-Connector-Timestamp"), timestamp);
                headers.put(json.getStr("signatureHeader", "X-Connector-Signature"), sign);
            }
            default -> throw new CommonException("不支持的认证类型：{}", type);
        }
    }

    public boolean verifySignature(String credentialJson, String timestamp, String signature, String payload) {
        JSONObject json = StrUtil.isBlank(credentialJson) ? new JSONObject() : JSONUtil.parseObj(credentialJson);
        if (StrUtil.isBlank(timestamp) || StrUtil.isBlank(signature)) {
            return false;
        }
        long ts;
        try {
            ts = Long.parseLong(timestamp);
        } catch (NumberFormatException ex) {
            return false;
        }
        int window = json.getInt("replaySeconds", 300);
        long now = System.currentTimeMillis() / 1000;
        if (Math.abs(now - ts) > window) {
            return false;
        }
        String secret = json.getStr("secret", "");
        String expected = new HMac(HmacAlgorithm.HmacSHA256, secret.getBytes(StandardCharsets.UTF_8))
                .digestHex(timestamp + "." + (payload == null ? "" : payload));
        return java.security.MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8), signature.getBytes(StandardCharsets.UTF_8));
    }

    private String encodeBody(BizConnectorEndpoint endpoint, ConnectorInvokeCmd cmd) {
        if (StrUtil.isNotBlank(cmd.getRawBody())) {
            return cmd.getRawBody();
        }
        String format = StrUtil.blankToDefault(endpoint.getRequestFormat(), "JSON");
        if ("FORM".equalsIgnoreCase(format)) {
            return formEncode(cmd.getBody());
        }
        if (cmd.getBody() == null) {
            return "";
        }
        if (cmd.getBody() instanceof String text) {
            return text;
        }
        return JSONUtil.toJsonStr(cmd.getBody());
    }

    private String formEncode(Object body) {
        if (!(body instanceof Map<?, ?> map)) {
            return body == null ? "" : String.valueOf(body);
        }
        StringBuilder builder = new StringBuilder();
        map.forEach((key, value) -> {
            if (builder.length() > 0) {
                builder.append('&');
            }
            builder.append(URLEncoder.encode(String.valueOf(key), StandardCharsets.UTF_8))
                    .append('=')
                    .append(URLEncoder.encode(value == null ? "" : String.valueOf(value), StandardCharsets.UTF_8));
        });
        return builder.toString();
    }

    private String buildUrl(String baseUrl, String path, ConnectorInvokeCmd cmd) {
        String resolvedPath = StrUtil.blankToDefault(path, "");
        if (cmd.getPathParams() != null) {
            for (Map.Entry<String, String> entry : cmd.getPathParams().entrySet()) {
                resolvedPath = resolvedPath.replace("{" + entry.getKey() + "}",
                        URLEncoder.encode(StrUtil.blankToDefault(entry.getValue(), ""), StandardCharsets.UTF_8));
            }
        }
        String base = StrUtil.removeSuffix(StrUtil.blankToDefault(baseUrl, ""), "/");
        if (!resolvedPath.startsWith("/") && StrUtil.isNotBlank(resolvedPath)) {
            resolvedPath = "/" + resolvedPath;
        }
        StringBuilder url = new StringBuilder(base).append(resolvedPath);
        if (cmd.getQueryParams() != null && !cmd.getQueryParams().isEmpty()) {
            url.append(url.indexOf("?") >= 0 ? "&" : "?");
            boolean first = true;
            for (Map.Entry<String, String> entry : cmd.getQueryParams().entrySet()) {
                if (!first) {
                    url.append('&');
                }
                first = false;
                url.append(URLEncoder.encode(entry.getKey(), StandardCharsets.UTF_8))
                        .append('=')
                        .append(URLEncoder.encode(StrUtil.blankToDefault(entry.getValue(), ""), StandardCharsets.UTF_8));
            }
        }
        return url.toString();
    }
}
