/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.fundpoolday.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.dashboard.param.FinanceFundPoolIeQueryParam;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.dashboard.service.FinanceDashboardService;
import vip.ql.finance.modular.dashboard.service.support.FinanceFundPoolDayStatSupport;
import vip.ql.finance.modular.fundpoolday.entity.FinanceFundPoolDayStat;
import vip.ql.finance.modular.fundpoolday.mapper.FinanceFundPoolDayStatMapper;
import vip.ql.finance.modular.fundpoolday.service.FinanceFundPoolDayStatService;

import java.time.LocalDate;
import java.util.List;

/**
 * 财务资金资金池日统计服务实现
 *
 * @author lyq
 */
@Service
public class FinanceFundPoolDayStatServiceImpl extends ServiceImpl<FinanceFundPoolDayStatMapper, FinanceFundPoolDayStat>
        implements FinanceFundPoolDayStatService {

    private static final List<String> POOLS = List.of(
            "redpacket", "commission", "balance", "pending", "frozen", "debt", "platform");

    @Lazy
    @Resource
    private FinanceDashboardService financeDashboardService;

    @Lazy
    @Resource
    private FinanceFundPoolDayStatService self;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void runDaily(LocalDate statDate) {
        if (statDate == null) {
            throw new CommonException("statDate不能为空");
        }
        String day = statDate.toString();
        for (String pool : POOLS) {
            FinanceFundPoolIeQueryParam param = new FinanceFundPoolIeQueryParam();
            param.setPoolType(pool);
            param.setPeriodType("daily");
            param.setStartDate(day);
            FinanceFundPoolIeSummaryResult summary = financeDashboardService.fundPoolIeSummaryLive(param);
            List<FinanceFundPoolIeDetailResult> details = financeDashboardService.fundPoolIeDetailsForDayStat(param);
            List<FinanceFundPoolDayStat> rows = FinanceFundPoolDayStatSupport.toDayStatRows(statDate, summary, details);
            for (FinanceFundPoolDayStat row : rows) {
                upsertRow(row);
            }
        }
    }

    @Override
    public int backfill(LocalDate fromInclusive, LocalDate toInclusive) {
        int count = 0;
        for (LocalDate d = fromInclusive; !d.isAfter(toInclusive); d = d.plusDays(1)) {
            self.runDaily(d);
            count++;
        }
        return count;
    }

    @Override
    public List<FinanceFundPoolDayStat> listByPoolAndDateRange(String poolType, LocalDate from, LocalDate to) {
        return list(new LambdaQueryWrapper<FinanceFundPoolDayStat>()
                .eq(FinanceFundPoolDayStat::getPoolType, poolType)
                .between(FinanceFundPoolDayStat::getStatDate, from, to)
                .orderByAsc(FinanceFundPoolDayStat::getStatDate));
    }

    private void upsertRow(FinanceFundPoolDayStat row) {
        FinanceFundPoolDayStat exist = getOne(new LambdaQueryWrapper<FinanceFundPoolDayStat>()
                .eq(FinanceFundPoolDayStat::getStatDate, row.getStatDate())
                .eq(FinanceFundPoolDayStat::getPoolType, row.getPoolType())
                .eq(FinanceFundPoolDayStat::getFlowType, row.getFlowType())
                .eq(FinanceFundPoolDayStat::getCategory, row.getCategory())
                .last("LIMIT 1"));
        if (exist == null) {
            row.setId(IdWorker.getId());
            save(row);
        } else {
            exist.setAmount(row.getAmount());
            exist.setTxnCount(row.getTxnCount());
            updateById(exist);
        }
    }
}
