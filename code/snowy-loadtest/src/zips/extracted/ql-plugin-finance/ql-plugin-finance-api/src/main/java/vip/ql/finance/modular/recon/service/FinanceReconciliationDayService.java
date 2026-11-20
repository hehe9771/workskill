/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDay;
import vip.ql.finance.modular.recon.param.FinanceReconciliationDayPageParam;

import java.io.IOException;
import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * 财务日对账单 Service
 * @author lyq
 */
public interface FinanceReconciliationDayService extends IService<FinanceReconciliationDay> {

    Page<FinanceReconciliationDay> page(FinanceReconciliationDayPageParam pageParam);

    void export(FinanceReconciliationDayPageParam pageParam, HttpServletResponse response) throws IOException;

    /**
     * 执行指定日期的日对账。可挂载 XxlJob：financeReconDailyJob 调用 runDaily(LocalDate.now().minusDays(1))。
     */
    FinanceReconciliationDay runDaily(LocalDate reconDate);

    /** 使用手工录入的银行余额执行指定日期对账。 */
    FinanceReconciliationDay runManual(LocalDate reconDate, BigDecimal actualBalance);
}
