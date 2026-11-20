/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.finance.api.FinanceRevenueScheduleApi;
import vip.ql.finance.feign.FinanceRevenueScheduleFeign;

import java.util.Date;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "financeRevenueScheduleApiProvider")
public class FinanceRevenueScheduleApiContextBean implements FinanceRevenueScheduleApi {

    private final FinanceRevenueScheduleFeign financeRevenueScheduleFeign;

    @Override
    public Date calculateSettleAt(String revenueType, Date businessTime) {
        return financeRevenueScheduleFeign.calculateSettleAt(revenueType, businessTime);
    }

    @Override
    public int coolingDays(String revenueType) {
        return financeRevenueScheduleFeign.coolingDays(revenueType);
    }
}
