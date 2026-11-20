package vip.ql.web.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.ShopConfigTradeScheduledFeign;
import vip.ql.biz.feign.result.TradeScheduledRunResult;
import vip.ql.common.timer.CommonTimerTaskRunner;
import java.util.concurrent.atomic.AtomicBoolean;

/** 每五秒检查未支付订单；一分钟交易任务继续补漏。 */
@Slf4j
@Component
public class ShopOrderUnpaidCloseTimerTaskRunner implements CommonTimerTaskRunner {
    @Resource
    private ShopConfigTradeScheduledFeign shopConfigTradeScheduledFeign;
    private final AtomicBoolean running = new AtomicBoolean();

    @Override
    public void action(String extJson) {
        if (!running.compareAndSet(false, true)) return;
        try {
            TradeScheduledRunResult result = shopConfigTradeScheduledFeign.closeExpiredUnpaidOrders();
            if (result != null && result.getCloseUnpaidCount() > 0) {
                log.info("超时关单完成，数量={}", result.getCloseUnpaidCount());
            }
        } finally {
            running.set(false);
        }
    }
}
