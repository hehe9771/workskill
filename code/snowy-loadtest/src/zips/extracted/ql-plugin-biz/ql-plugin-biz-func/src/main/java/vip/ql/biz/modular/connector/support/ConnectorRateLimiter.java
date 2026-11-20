/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.support;

import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 进程内 QPS 限流。多实例各自计数，配置为空或小于等于 0 时不限制。
 */
@Component
public class ConnectorRateLimiter {

    private final ConcurrentHashMap<String, Deque<Long>> windows = new ConcurrentHashMap<>();

    public void acquire(String key, Integer qps) {
        if (qps == null || qps <= 0) {
            return;
        }
        Deque<Long> window = windows.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        long now = System.currentTimeMillis();
        synchronized (window) {
            while (!window.isEmpty() && now - window.peekFirst() >= 1000) {
                window.pollFirst();
            }
            if (window.size() >= qps) {
                throw new CommonException("外部系统调用超过限流，QPS={}", qps);
            }
            window.addLast(now);
        }
    }
}
