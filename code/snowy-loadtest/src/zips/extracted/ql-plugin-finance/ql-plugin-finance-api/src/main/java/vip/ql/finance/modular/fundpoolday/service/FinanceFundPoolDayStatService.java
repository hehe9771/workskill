/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.fundpoolday.service;

import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.finance.modular.fundpoolday.entity.FinanceFundPoolDayStat;

import java.time.LocalDate;
import java.util.List;

/**
 * 资金池分类日汇总 Service
 * @author lyq
 */
public interface FinanceFundPoolDayStatService extends IService<FinanceFundPoolDayStat> {

    void runDaily(LocalDate statDate);

    int backfill(LocalDate fromInclusive, LocalDate toInclusive);

    List<FinanceFundPoolDayStat> listByPoolAndDateRange(String poolType, LocalDate from, LocalDate to);
}
