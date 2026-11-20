/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.provider;

import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.finance.api.FinanceRevenueScheduleApi;
import vip.ql.finance.modular.revenue.service.FinanceRevenueScheduleService;

import java.util.Date;

/**
 * 财务收益冷静期 API 实现。
 * @author lyq
 */
@Service("financeRevenueScheduleApiProvider")
@Primary
public class FinanceRevenueScheduleApiProvider implements FinanceRevenueScheduleApi {

    @Resource
    private FinanceRevenueScheduleService financeRevenueScheduleService;

    @Override
    public Date calculateSettleAt(String revenueType, Date businessTime) {
        return financeRevenueScheduleService.calculateSettleAt(revenueType, businessTime);
    }

    @Override
    public int coolingDays(String revenueType) {
        return financeRevenueScheduleService.coolingDays(revenueType);
    }
}
