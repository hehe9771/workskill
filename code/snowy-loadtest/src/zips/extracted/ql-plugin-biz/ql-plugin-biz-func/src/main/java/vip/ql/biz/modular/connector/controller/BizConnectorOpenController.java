/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import cn.hutool.core.io.IoUtil;
import cn.hutool.core.util.StrUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.modular.connector.service.ConnectorCallbackService;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Enumeration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 第三方回调统一入口，不登录。
 */
@Tag(name = "外部系统回调")
@RestController
public class BizConnectorOpenController {

    @Resource
    private ConnectorCallbackService connectorCallbackService;

    @SaIgnore
    @Operation(summary = "外部系统回调")
    @PostMapping("/biz/connector/open/callback/{systemCode}/{callbackCode}")
    public ResponseEntity<Map<String, Object>> callback(@PathVariable String systemCode,
                                                        @PathVariable String callbackCode,
                                                        @RequestParam(required = false) Integer appId,
                                                        @RequestParam(required = false) String connectorRequestId,
                                                        HttpServletRequest request) {
        String payload = "";
        try {
            payload = IoUtil.read(request.getInputStream(), StandardCharsets.UTF_8);
        } catch (Exception ignored) {
            payload = "";
        }
        Map<String, Object> body = connectorCallbackService.accept(
                systemCode, callbackCode, appId, connectorRequestId, payload, headers(request));
        int code = body.get("code") instanceof Number number ? number.intValue() : 1;
        if (code == 401) {
            return ResponseEntity.status(401).body(body);
        }
        return ResponseEntity.ok(body);
    }

    private Map<String, String> headers(HttpServletRequest request) {
        Map<String, String> headers = new LinkedHashMap<>();
        Enumeration<String> names = request.getHeaderNames();
        if (names == null) {
            return Collections.emptyMap();
        }
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            if (StrUtil.isNotBlank(name)) {
                headers.put(name, request.getHeader(name));
            }
        }
        return headers;
    }
}
