/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.horn.support;

import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.common.cache.CommonCacheOperator;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.horn.entity.ShopHornAccount;
import vip.ql.shop.modular.horn.result.ShopHornDeviceStatusResult;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 云喇叭厂商 HTTP：取 token、推播报、查设备状态。
 */
@Slf4j
@Component
public class ShopHornClient {

    public static final String DEFAULT_BASE_URL = "https://open.sw-aiot.com";
    private static final long TOKEN_TTL_SECONDS = 50 * 60L;
    private static final int TIMEOUT_MS = 10000;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    @Resource
    private CommonCacheOperator commonCacheOperator;

    public void send(ShopHornAccount account, String devId, String message, String orderNo, String reqId) {
        String token = token(account, false);
        JSONObject body = sendOnce(account, token, devId, message, orderNo, reqId);
        if (ok(body)) {
            return;
        }
        if (tokenRejected(body)) {
            token(account, true);
            String fresh = token(account, false);
            body = sendOnce(account, fresh, devId, message, orderNo, reqId);
            if (ok(body)) {
                return;
            }
        }
        throw new CommonException("云喇叭播报失败：{}", messageOf(body));
    }

    public ShopHornDeviceStatusResult deviceStatus(ShopHornAccount account, String devId) {
        String token = token(account, false);
        String url = baseUrl(account) + "/api/device/getDevice/" + devId;
        JSONObject body = get(url, token);
        if (!ok(body)) {
            throw new CommonException("查询云喇叭状态失败：{}", messageOf(body));
        }
        JSONObject data = body.getJSONObject("data");
        ShopHornDeviceStatusResult result = new ShopHornDeviceStatusResult();
        result.setDevId(data == null ? devId : StrUtil.blankToDefault(data.getStr("devid"), devId));
        result.setDeviceName(data == null ? null : StrUtil.trim(data.getStr("devicename")));
        String state = data == null ? null : StrUtil.trim(data.getStr("state"));
        result.setState(state);
        result.setStateLabel(stateLabel(state));
        result.setCreateDate(data == null ? null : data.getStr("createdate"));
        return result;
    }

    private JSONObject sendOnce(ShopHornAccount account, String token, String devId, String message, String orderNo, String reqId) {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("devid", devId);
        payload.put("time", LocalDateTime.now().format(TIME_FORMAT));
        payload.put("reqid", StrUtil.blankToDefault(reqId, IdUtil.fastSimpleUUID()));
        payload.put("message", message);
        if (StrUtil.isNotBlank(orderNo)) {
            payload.put("orderid", orderNo);
        }
        String url = baseUrl(account) + "/api/message/sendMsg";
        return post(url, token, JSONUtil.toJsonStr(payload));
    }

    private String token(ShopHornAccount account, boolean forceRefresh) {
        String cacheKey = "horn:sw-aiot:token:" + account.getUsername();
        if (!forceRefresh) {
            Object cached = commonCacheOperator.get(cacheKey);
            if (cached != null && StrUtil.isNotBlank(String.valueOf(cached))) {
                return String.valueOf(cached);
            }
        } else {
            commonCacheOperator.remove(cacheKey);
        }
        long times = System.currentTimeMillis();
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("username", account.getUsername());
        payload.put("password", ShopHornSign.password(account.getUsername(), account.getSecret(), times));
        payload.put("times", times);
        JSONObject body = post(baseUrl(account) + "/api/getToken", null, JSONUtil.toJsonStr(payload));
        if (!ok(body)) {
            throw new CommonException("云喇叭获取令牌失败：{}", messageOf(body));
        }
        JSONObject data = body.getJSONObject("data");
        String token = data == null ? null : data.getStr("token");
        if (StrUtil.isBlank(token)) {
            throw new CommonException("云喇叭获取令牌失败：响应没有 token");
        }
        commonCacheOperator.put(cacheKey, token, TOKEN_TTL_SECONDS);
        return token;
    }

    private JSONObject post(String url, String token, String json) {
        HttpRequest request = HttpRequest.post(url).body(json).contentType("application/json").timeout(TIMEOUT_MS);
        if (StrUtil.isNotBlank(token)) {
            request.header("token", token);
        }
        return execute(request);
    }

    private JSONObject get(String url, String token) {
        HttpRequest request = HttpRequest.get(url).timeout(TIMEOUT_MS);
        if (StrUtil.isNotBlank(token)) {
            request.header("token", token);
        }
        return execute(request);
    }

    private JSONObject execute(HttpRequest request) {
        try (HttpResponse response = request.execute()) {
            String text = response.body();
            if (!JSONUtil.isTypeJSON(text)) {
                log.warn("云喇叭响应不是 JSON，status={}", response.getStatus());
                throw new CommonException("云喇叭响应异常，HTTP {}", response.getStatus());
            }
            return JSONUtil.parseObj(text);
        } catch (CommonException e) {
            throw e;
        } catch (Exception e) {
            log.warn("云喇叭请求失败：{}", e.getMessage());
            throw new CommonException("云喇叭请求失败：{}", e.getMessage());
        }
    }

    static String baseUrl(ShopHornAccount account) {
        String url = account == null ? null : StrUtil.trim(account.getBaseUrl());
        if (StrUtil.isBlank(url)) {
            return DEFAULT_BASE_URL;
        }
        return StrUtil.removeSuffix(url, "/");
    }

    static boolean ok(JSONObject body) {
        if (body == null || !Boolean.TRUE.equals(body.getBool("success"))) {
            return false;
        }
        Object code = body.get("code");
        return code == null || "200".equals(String.valueOf(code));
    }

    private static boolean tokenRejected(JSONObject body) {
        String message = messageOf(body);
        return StrUtil.containsAnyIgnoreCase(message, "token", "令牌", "失效", "过期");
    }

    private static String messageOf(JSONObject body) {
        if (body == null) {
            return "无响应";
        }
        return StrUtil.blankToDefault(body.getStr("message"), "厂商返回失败");
    }

    static String stateLabel(String state) {
        if ("online".equalsIgnoreCase(state)) {
            return "在线";
        }
        if ("offline".equalsIgnoreCase(state)) {
            return "离线";
        }
        if ("1".equals(state)) {
            return "未激活";
        }
        return StrUtil.blankToDefault(state, "未知");
    }
}
