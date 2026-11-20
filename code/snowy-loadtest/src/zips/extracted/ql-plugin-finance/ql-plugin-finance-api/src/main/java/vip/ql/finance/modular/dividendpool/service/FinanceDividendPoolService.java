/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendDistributionPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomeLedgerPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolIncomePageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferPageParam;
import vip.ql.finance.modular.dividendpool.param.FinanceDividendPoolTransferParam;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendDistributionView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeLedgerView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolIncomeView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolSummaryResult;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolTransferView;
import vip.ql.finance.modular.dividendpool.result.FinanceDividendPoolView;

import java.io.IOException;

/**
 * 财务Dividend资金池服务
 * @author lyq
 */
public interface FinanceDividendPoolService {

    FinanceDividendPoolSummaryResult summary();

    Page<FinanceDividendPoolView> poolPage(FinanceDividendPoolPageParam pageParam);

    void poolExport(FinanceDividendPoolPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<FinanceDividendPoolIncomeView> incomePage(FinanceDividendPoolIncomePageParam pageParam);

    void incomeExport(FinanceDividendPoolIncomePageParam pageParam, HttpServletResponse response) throws IOException;

    Page<FinanceDividendPoolIncomeLedgerView> incomeLedgerPage(FinanceDividendPoolIncomeLedgerPageParam pageParam);

    void incomeLedgerExport(FinanceDividendPoolIncomeLedgerPageParam pageParam, HttpServletResponse response) throws IOException;

    Page<FinanceDividendDistributionView> distributionPage(FinanceDividendDistributionPageParam pageParam);

    void distributionExport(FinanceDividendDistributionPageParam pageParam, HttpServletResponse response) throws IOException;

    void transfer(FinanceDividendPoolTransferParam param);

    Page<FinanceDividendPoolTransferView> transferPage(FinanceDividendPoolTransferPageParam pageParam);

    void transferExport(FinanceDividendPoolTransferPageParam pageParam, HttpServletResponse response) throws IOException;
}
