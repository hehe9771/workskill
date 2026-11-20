/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.finance.api.FinanceRevenueScheduleApi;

import java.util.Date;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "FinanceRevenueScheduleFeign", primary = false)
public interface FinanceRevenueScheduleFeign extends FinanceRevenueScheduleApi {

    @Override
    @PostMapping("/feign/finance/revenueSchedule/calculateSettleAt")
    Date calculateSettleAt(@RequestParam(value = "revenueType", required = false) String revenueType,
                           @RequestParam(value = "businessTime", required = false) Date businessTime);

    @Override
    @PostMapping("/feign/finance/revenueSchedule/coolingDays")
    int coolingDays(@RequestParam(value = "revenueType", required = false) String revenueType);
}
