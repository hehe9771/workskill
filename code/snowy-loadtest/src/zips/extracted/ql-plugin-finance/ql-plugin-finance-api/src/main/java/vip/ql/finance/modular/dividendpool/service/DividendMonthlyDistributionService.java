/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import vip.ql.finance.modular.dividendpool.entity.FinanceDividendPerfMonthly;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionConfirmParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendMonthlyRunParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPerfMonthlyPageParam;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendMonthlyRunResult;

/**
 * DividendMonthlyDistribution服务
 *
 * @author lyq
 */
public interface DividendMonthlyDistributionService {

    FinanceDividendMonthlyRunResult runMonthly(FinanceDividendMonthlyRunParam param);

    Page<FinanceDividendPerfMonthly> perfMonthlyPage(FinanceDividendPerfMonthlyPageParam pageParam);

    void confirmPaid(FinanceDividendDistributionConfirmParam param);
}
