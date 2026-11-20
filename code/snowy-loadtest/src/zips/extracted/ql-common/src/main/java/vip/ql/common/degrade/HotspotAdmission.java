/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import org.springframework.stereotype.Component;
import vip.ql.common.exception.CommonException;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Semaphore;
import java.util.function.Supplier;

/**
 * 单进程并发帽。名额占满时立刻拒绝，不排队占连接。
 */
@Component
public class HotspotAdmission {

    public static final String SIGN_IN = "signin";

    public static final String WITHDRAW = "withdraw";

    private final ConcurrentHashMap<String, Semaphore> gates = new ConcurrentHashMap<>();

    public <T> T call(String name, int maxConcurrent, Supplier<T> action) {
        if (maxConcurrent <= 0) {
            return action.get();
        }
        Semaphore semaphore = gates.computeIfAbsent(name, key -> new Semaphore(maxConcurrent, true));
        if (!semaphore.tryAcquire()) {
            throw new CommonException("当前访问人数较多，请稍后再试");
        }
        try {
            return action.get();
        } finally {
            semaphore.release();
        }
    }
}
