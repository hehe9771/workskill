/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;

import java.time.Duration;
import java.util.concurrent.Callable;
import java.util.function.Supplier;

/**
 * 外调限流 + 简易熔断（Redis 计数），用于支付查单、物流轨迹等。
 *
 * @author lyq
 */
@Component
public class CommonExternalCallGuard {

    private static final String KEY_PREFIX = "Degrade:Ext:";

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 在限流与熔断保护下执行外调；熔断打开时返回 fallback。
     * 成功清失败计数；失败累加到阈值后打开熔断窗口。
     */
    public <T> T execute(String resourceKey, int maxQps, int failureThreshold, Duration openDuration,
                         Callable<T> remoteCall, Supplier<T> fallback) {
        assertRateLimit(resourceKey, maxQps);
        if (isCircuitOpen(resourceKey)) {
            // 熔断打开，不再打下游
            return fallback.get();
        }
        try {
            T result = remoteCall.call();
            resetFailures(resourceKey);
            return result;
        } catch (Exception ex) {
            recordFailure(resourceKey, failureThreshold, openDuration);
            if (isCircuitOpen(resourceKey)) {
                return fallback.get();
            }
            if (ex instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new CommonException(ex.getMessage());
        }
    }

    /**
     * 一秒窗口内超过 maxQps 直接拒绝；maxQps<=0 表示不限。
     */
    public void assertRateLimit(String resourceKey, int maxQps) {
        if (maxQps <= 0) {
            return;
        }
        String windowKey = KEY_PREFIX + "rl:" + resourceKey;
        Long count = stringRedisTemplate.opsForValue().increment(windowKey);
        if (count != null && count == 1L) {
            // 窗口首个请求负责设 1 秒过期
            stringRedisTemplate.expire(windowKey, Duration.ofSeconds(1));
        }
        if (count != null && count > maxQps) {
            throw new CommonException("查询过于频繁，请稍后再试");
        }
    }

    public boolean isCircuitOpen(String resourceKey) {
        return Boolean.TRUE.equals(stringRedisTemplate.hasKey(KEY_PREFIX + "cb:" + resourceKey));
    }

    private void recordFailure(String resourceKey, int failureThreshold, Duration openDuration) {
        String failKey = KEY_PREFIX + "fail:" + resourceKey;
        Long fails = stringRedisTemplate.opsForValue().increment(failKey);
        if (fails != null && fails == 1L) {
            stringRedisTemplate.expire(failKey, Duration.ofMinutes(1));
        }
        if (fails != null && fails >= failureThreshold) {
            // 失败次数到阈值，打开熔断并清失败计数
            stringRedisTemplate.opsForValue().set(KEY_PREFIX + "cb:" + resourceKey, "1", openDuration);
            stringRedisTemplate.delete(failKey);
        }
    }

    private void resetFailures(String resourceKey) {
        stringRedisTemplate.delete(KEY_PREFIX + "fail:" + resourceKey);
    }

    public String cacheGet(String cacheKey) {
        if (StrUtil.isBlank(cacheKey)) {
            return null;
        }
        return stringRedisTemplate.opsForValue().get(KEY_PREFIX + "cache:" + cacheKey);
    }

    public void cachePut(String cacheKey, String json, Duration ttl) {
        if (StrUtil.isBlank(cacheKey) || json == null) {
            return;
        }
        stringRedisTemplate.opsForValue().set(KEY_PREFIX + "cache:" + cacheKey, json, ttl);
    }
}
