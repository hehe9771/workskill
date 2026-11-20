/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceFundPoolIeCommissionAdjustTest {

    @Test
    void addAdjustCountsAsCommissionIncome() {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setScene(FinanceRoleFlowSceneEnum.ADJUST.getValue());
        flow.setBizType("COMMISSION_ADJUST");
        flow.setAmount(new BigDecimal("12.50"));
        FinanceFundPoolIeSummaryResult s = FinanceFundPoolIeSupport.buildCommissionSummary(
                List.of(flow), "daily", "d");
        assertEquals(0, new BigDecimal("12.50").compareTo(
                s.getIncomeItems().stream().filter(i -> "补佣金".equals(i.getType())).findFirst().orElseThrow().getAmount()));
    }

    @Test
    void deductAdjustCountsAsCommissionExpense() {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setScene(FinanceRoleFlowSceneEnum.ADJUST.getValue());
        flow.setBizType("COMMISSION_ADJUST");
        flow.setAmount(new BigDecimal("-8.00"));
        FinanceFundPoolIeSummaryResult s = FinanceFundPoolIeSupport.buildCommissionSummary(
                List.of(flow), "daily", "d");
        assertEquals(0, new BigDecimal("8.00").compareTo(
                s.getExpenseItems().stream().filter(i -> "扣佣金".equals(i.getType())).findFirst().orElseThrow().getAmount()));
    }

    @Test
    void deductAdjustAppearsInDetailsAsExpenseNotDropped() {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setScene(FinanceRoleFlowSceneEnum.ADJUST.getValue());
        flow.setBizType("COMMISSION_ADJUST");
        flow.setAmount(new BigDecimal("-8.00"));
        flow.setUserId(1L);
        flow.setBizId("ADJ1");
        List<FinanceFundPoolIeDetailResult> rows = FinanceFundPoolIeSupport.buildCommissionDetails(
                List.of(flow), Map.of(), Map.of());
        assertEquals(1, rows.size());
        assertEquals("支出", rows.get(0).getFlowType());
        assertEquals("扣佣金", rows.get(0).getCategory());
        assertEquals(0, new BigDecimal("8.00").compareTo(rows.get(0).getAmount()));
        assertTrue(rows.stream().noneMatch(r -> "其他分配".equals(r.getCategory())));
    }

    @Test
    void commissionWithdrawShowsAccountNameAndCategory() {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setScene(FinanceRoleFlowSceneEnum.WITHDRAW.getValue());
        flow.setAmount(new BigDecimal("-20.00"));
        flow.setUserId(1L);
        flow.setBizId("CASH1");
        flow.setPayeeAccountName("张三");
        FinanceFundPoolIeSummaryResult summary = FinanceFundPoolIeSupport.buildCommissionSummary(
                List.of(flow), "daily", "d");
        assertEquals(0, new BigDecimal("20.00").compareTo(
                summary.getExpenseItems().stream().filter(i -> "佣金提现".equals(i.getType())).findFirst().orElseThrow().getAmount()));
        List<FinanceFundPoolIeDetailResult> rows = FinanceFundPoolIeSupport.buildCommissionDetails(
                List.of(flow), Map.of(), Map.of());
        assertEquals("佣金提现", rows.get(0).getCategory());
        assertEquals("张三", rows.get(0).getAccountName());
    }
}
