/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.finance.api.FinanceRevenueScheduleApi;
import vip.ql.finance.feign.FinanceRevenueScheduleFeign;

import java.util.Date;

/**
 * 财务收益冷静期 Feign 服务端（部署于 ql-biz-app）。
 */
@RestController
public class FinanceRevenueScheduleFeignProvider implements FinanceRevenueScheduleFeign {

    @Resource(name = "financeRevenueScheduleApiProvider")
    private FinanceRevenueScheduleApi financeRevenueScheduleApi;

    @Override
    public Date calculateSettleAt(String revenueType, Date businessTime) {
        return financeRevenueScheduleApi.calculateSettleAt(revenueType, businessTime);
    }

    @Override
    public int coolingDays(String revenueType) {
        return financeRevenueScheduleApi.coolingDays(revenueType);
    }
}
