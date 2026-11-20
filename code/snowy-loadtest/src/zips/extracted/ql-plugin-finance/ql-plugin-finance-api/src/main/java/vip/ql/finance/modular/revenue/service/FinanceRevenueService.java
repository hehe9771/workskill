/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.revenue.param.FinanceRevenueBatchSettleParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenuePageParam;
import vip.ql.finance.modular.revenue.param.FinanceRevenueSettleParam;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.finance.modular.revenue.result.FinanceRevenueView;

import java.io.IOException;

/**
 * 入账管理Service
 * @author lyq
 */
public interface FinanceRevenueService {

    Page<FinanceRevenueView> page(FinanceRevenuePageParam pageParam);

    void export(FinanceRevenuePageParam pageParam, HttpServletResponse response) throws IOException;

    FinanceRevenueSummaryResult summary();

    /** 只汇总待入账笔数和金额，给驾驶舱用。不要走 summary() 的历史已入账全表汇总。 */
    FinanceRevenueSummaryResult pendingSnapshot();

    void confirmSettle(String operatorId, FinanceRevenueSettleParam settleParam);

    void batchConfirmSettle(String operatorId, FinanceRevenueBatchSettleParam batchParam);

    void retry(String operatorId, FinanceRevenueSettleParam settleParam);

    void batchRetry(String operatorId, FinanceRevenueBatchSettleParam batchParam);
}
