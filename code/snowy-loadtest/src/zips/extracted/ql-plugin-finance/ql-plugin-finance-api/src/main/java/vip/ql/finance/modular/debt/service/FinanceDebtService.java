/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.debt.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import jakarta.servlet.http.HttpServletResponse;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.param.FinanceDebtPageParam;
import vip.ql.finance.modular.debt.param.FinanceDebtWriteOffParam;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 财务欠款 Service
 * @author lyq
 */
public interface FinanceDebtService extends IService<FinanceDebt> {

    Page<FinanceDebt> page(FinanceDebtPageParam pageParam);

    void export(FinanceDebtPageParam pageParam, HttpServletResponse response) throws IOException;

    /**
     * 核销欠款：仅 UNPAID → PAID，不回扣佣金/余额
     */
    void writeOff(FinanceDebtWriteOffParam param);

    BigDecimal sumUnpaid();

    Map<Long, BigDecimal> sumUnpaidByUser(List<Long> userIds);

    long countUnpaidUsers();

    /**
     * 统计指定用户列表中未还欠款的用户数
     */
    long countUnpaidUsersIn(Collection<Long> userIds);
}
