/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.core.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;

/**
 * 支付回调安全校验工具
 *
 * @author lyq
 */
public final class PayNotifySecurityUtils {

    /** 回调时间戳允许偏差（秒） */
    public static final long TIMESTAMP_SKEW_SECONDS = 15 * 60L;

    private PayNotifySecurityUtils() {
    }

    public static Map<String, String> jsonToSignMap(JSONObject json) {
        Map<String, String> map = new HashMap<>();
        if (json == null) {
            return map;
        }
        for (String key : json.keySet()) {
            Object val = json.get(key);
            if (val != null) {
                map.put(key, String.valueOf(val));
            }
        }
        return map;
    }

    /**
     * 金额一致性（元）：忽略尾零，按金额数值比较
     */
    public static boolean amountEquals(String orderAmount, String callbackAmount) {
        if (StrUtil.isBlank(orderAmount) || StrUtil.isBlank(callbackAmount)) {
            return false;
        }
        try {
            BigDecimal a = new BigDecimal(orderAmount.trim()).setScale(2, RoundingMode.HALF_UP);
            BigDecimal b = new BigDecimal(callbackAmount.trim()).setScale(2, RoundingMode.HALF_UP);
            return a.compareTo(b) == 0;
        } catch (Exception e) {
            return false;
        }
    }

    public static long nowEpochSeconds() {
        return System.currentTimeMillis() / 1000L;
    }

    public static boolean timestampWithinSkew(Long epochSeconds) {
        // 缺时间戳或非正数一律拒绝，避免重放旧包
        if (epochSeconds == null || epochSeconds <= 0) {
            return false;
        }
        long now = nowEpochSeconds();
        return Math.abs(now - epochSeconds) <= TIMESTAMP_SKEW_SECONDS;
    }

    /** 反重放缓存键：平台 + 事件 id，24 小时内同一事件只入账一次。 */
    public static String buildReplayKey(String platform, String eventId) {
        return "pay-notify-replay:" + StrUtil.blankToDefault(platform, "UNKNOWN") + ":" + eventId;
    }
}
