/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.ShopConfigTradeScheduledFeign;
import vip.ql.biz.feign.result.TradeScheduledRunResult;
import vip.ql.common.timer.CommonTimerTaskRunner;

/**
 * 交易定时关单。本类在 web 被调度，实际关单在 biz。
 */
@Slf4j
@Component
public class ShopConfigTradeScheduledTimerTaskRunner implements CommonTimerTaskRunner {

    @Resource
    private ShopConfigTradeScheduledFeign shopConfigTradeScheduledFeign;

    @Override
    public void action(String extJson) {
        TradeScheduledRunResult result = shopConfigTradeScheduledFeign.runScheduledTasks();
        int autoReceiveCount = result == null ? 0 : result.getAutoReceiveCount();
        int closeUnpaidCount = result == null ? 0 : result.getCloseUnpaidCount();
        log.info("交易定时执行完成，自动收货={}，关未支付单={}", autoReceiveCount, closeUnpaidCount);
    }
}
