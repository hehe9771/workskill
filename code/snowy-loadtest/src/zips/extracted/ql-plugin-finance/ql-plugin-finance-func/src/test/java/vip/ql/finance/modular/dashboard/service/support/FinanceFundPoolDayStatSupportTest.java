package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.fundpoolday.entity.FinanceFundPoolDayStat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FinanceFundPoolDayStatSupportTest {

    @Test
    void toDayStatRows_flattensCategoriesAndCounts() {
        FinanceFundPoolIeSummaryResult summary = FinanceFundPoolIeSupport.emptySkeleton("balance", "daily", "2026-08-12");
        summary.getIncomeItems().get(1).setAmount(new BigDecimal("100.00")); // 余额充值
        summary.setIncomeTotal(new BigDecimal("100.00"));
        FinanceFundPoolIeDetailResult d = new FinanceFundPoolIeDetailResult();
        d.setFlowType("收入");
        d.setCategory("余额充值");
        d.setAmount(new BigDecimal("100.00"));
        List<FinanceFundPoolDayStat> rows = FinanceFundPoolDayStatSupport.toDayStatRows(
                LocalDate.of(2026, 8, 12), summary, List.of(d));
        assertEquals(9, rows.size());
        FinanceFundPoolDayStat recharge = rows.stream()
                .filter(r -> "余额充值".equals(r.getCategory())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("100.00").compareTo(recharge.getAmount()));
        assertEquals(1, recharge.getTxnCount());
        assertEquals("INCOME", recharge.getFlowType());
    }

    @Test
    void mergeSummaries_addsSameCategory() {
        FinanceFundPoolIeSummaryResult a = FinanceFundPoolIeSupport.emptySkeleton("balance", "weekly", "2026-W33");
        a.getIncomeItems().get(1).setAmount(new BigDecimal("10"));
        a.setIncomeTotal(new BigDecimal("10"));
        FinanceFundPoolIeSummaryResult b = FinanceFundPoolIeSupport.emptySkeleton("balance", "weekly", "2026-W33");
        b.getIncomeItems().get(1).setAmount(new BigDecimal("20"));
        b.setIncomeTotal(new BigDecimal("20"));
        FinanceFundPoolIeSummaryResult m = FinanceFundPoolDayStatSupport.mergeSummaries(a, b);
        assertEquals(0, new BigDecimal("30").compareTo(m.getIncomeTotal()));
        assertEquals(0, new BigDecimal("30").compareTo(m.getIncomeItems().get(1).getAmount()));
    }

    @Test
    void fromDayRows_rebuildsSkeletonTotals() {
        FinanceFundPoolDayStat row = new FinanceFundPoolDayStat();
        row.setPoolType("balance");
        row.setFlowType("INCOME");
        row.setCategory("余额充值");
        row.setAmount(new BigDecimal("50"));
        row.setTxnCount(2);
        FinanceFundPoolIeSummaryResult s = FinanceFundPoolDayStatSupport.fromDayRows(
                "balance", "daily", "2026-08-12", List.of(row));
        assertEquals(0, new BigDecimal("50").compareTo(s.getIncomeTotal()));
        assertEquals("余额充值", s.getIncomeItems().get(1).getType());
        assertEquals(0, new BigDecimal("50").compareTo(s.getIncomeItems().get(1).getAmount()));
    }
}
