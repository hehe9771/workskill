/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.connector.job;

import jakarta.annotation.Resource;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.connector.service.ConnectorInvokeService;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * 扫描到期的 RETRYING 调用并重放。
 */
@Component
public class ConnectorRetryJob {

    private final AtomicBoolean running = new AtomicBoolean(false);

    @Resource
    private ConnectorInvokeService connectorInvokeService;

    @Scheduled(fixedDelayString = "${ql.connector.retry-delay-ms:30000}")
    public void retryInvoke() {
        if (!running.compareAndSet(false, true)) {
            return;
        }
        try {
            connectorInvokeService.retryDue(20);
        } finally {
            running.set(false);
        }
    }
}
