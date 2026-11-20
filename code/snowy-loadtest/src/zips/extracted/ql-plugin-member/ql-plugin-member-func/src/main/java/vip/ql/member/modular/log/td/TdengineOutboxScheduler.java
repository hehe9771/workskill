package vip.ql.member.modular.log.td;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.common.tdengine.TdengineOutboxService;

/**
 * 每分钟把补写队列发到涛思。系统配置关闭时，flush 直接返回。
 */
@Component
public class TdengineOutboxScheduler {

    private final TdengineOutboxService outboxService;

    public TdengineOutboxScheduler(TdengineOutboxService outboxService) {
        this.outboxService = outboxService;
    }

    @Scheduled(cron = "${ql.tdengine.outbox-cron:0 * * * * ?}")
    public void flush() {
        outboxService.flush();
    }
}
