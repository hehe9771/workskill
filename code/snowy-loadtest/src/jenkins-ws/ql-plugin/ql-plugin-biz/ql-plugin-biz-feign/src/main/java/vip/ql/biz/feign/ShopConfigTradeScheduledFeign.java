/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import vip.ql.biz.feign.result.TradeScheduledRunResult;
import vip.ql.common.consts.FeignConstant;

/**
 * 交易定时关单。调度在 web，执行在 biz。
 */
@FeignClient(name = FeignConstant.BIZ_APP, contextId = "ShopConfigTradeScheduledFeign", primary = false)
public interface ShopConfigTradeScheduledFeign {

    @PostMapping("/feign/shopconfig/trade/runScheduledTasks")
    TradeScheduledRunResult runScheduledTasks();

    @PostMapping("/feign/shopconfig/trade/closeExpiredUnpaidOrders")
    TradeScheduledRunResult closeExpiredUnpaidOrders();
}
