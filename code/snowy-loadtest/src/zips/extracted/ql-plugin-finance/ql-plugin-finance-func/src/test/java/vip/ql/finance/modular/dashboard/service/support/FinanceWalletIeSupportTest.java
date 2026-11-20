package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceWalletIeSupportTest {

    @Test
    void marketingCouponCost_ignoresVoucher() {
        assertEquals(new BigDecimal("3.00"),
                FinanceWalletIeSupport.marketingCouponCost(new BigDecimal("3.00"), new BigDecimal("9.00")));
        assertEquals(BigDecimal.ZERO, FinanceWalletIeSupport.marketingCouponCost(null, new BigDecimal("1")));
    }

    @Test
    void includeInUserRecharge_onlyBlankOrBalance() {
        assertTrue(FinanceWalletIeSupport.includeInUserRecharge(null));
        assertTrue(FinanceWalletIeSupport.includeInUserRecharge(""));
        assertTrue(FinanceWalletIeSupport.includeInUserRecharge("  "));
        assertTrue(FinanceWalletIeSupport.includeInUserRecharge("balance"));
        assertTrue(!FinanceWalletIeSupport.includeInUserRecharge("RECHARGE_CREDIT"));
        assertTrue(!FinanceWalletIeSupport.includeInUserRecharge("VOUCHER"));
    }

    @Test
    void items_splitSignKeepOrderSkipZeroAndHistory() {
        MemberWalletFlowAggregateView grant = agg("VOUCHER", "ORDER_GRANT", null, "2", 1, "0", 0);
        MemberWalletFlowAggregateView adjust = agg("VOUCHER", "ADJUST", null, "1", 1, "4", 1);
        MemberWalletFlowAggregateView history = agg("RECHARGE_CREDIT", "HISTORY", null, "100", 1, "0", 0);
        MemberWalletFlowAggregateView zero = agg("SUBSIDY", "LOTTERY_GRANT", null, "0", 0, "0", 0);
        MemberWalletFlowAggregateView payLater = agg("VOUCHER", "ORDER_PAY", null, "0", 0, "5", 2);
        List<MemberWalletFlowAggregateView> rows = List.of(payLater, history, zero, adjust, grant);

        List<String> income = FinanceWalletIeSupport.incomeItems(rows).stream().map(FinanceWalletIeSupport.Item::type).toList();
        List<String> expense = FinanceWalletIeSupport.expenseItems(rows).stream().map(FinanceWalletIeSupport.Item::type).toList();
        assertEquals(List.of("复购券·按分佣时间发放", "复购券·管理员调整"), income);
        assertEquals(List.of("复购券·下单复购券支付", "复购券·管理员调整"), expense);
        assertEquals(new BigDecimal("5"), FinanceWalletIeSupport.expenseItems(rows).get(0).amount());
        assertEquals(new BigDecimal("4"), FinanceWalletIeSupport.expenseItems(rows).get(1).amount());
    }

    @Test
    void items_unknownSceneAppendedWithRawCode() {
        MemberWalletFlowAggregateView known = agg("SUBSIDY", "LOTTERY_GRANT", null, "1", 1, "0", 0);
        MemberWalletFlowAggregateView unknown = agg("VOUCHER", "NEW_SCENE", null, "3", 1, "0", 0);
        List<String> income = FinanceWalletIeSupport.incomeItems(List.of(unknown, known)).stream()
                .map(FinanceWalletIeSupport.Item::type).toList();
        assertEquals(List.of("补贴券·签到发放", "复购券·NEW_SCENE"), income);
    }

    @Test
    void payLegs_cashWinsAndMarketingOtherwiseInternal() {
        MemberWalletFlowAggregateView recharge = agg("RECHARGE_CREDIT", "RECHARGE", "WECHAT", "8", 1, "0", 0);
        MemberWalletFlowAggregateView voucherPay = agg("VOUCHER", "ORDER_PAY", null, "0", 0, "5", 2);
        MemberWalletFlowAggregateView voucherCash = agg("VOUCHER", "ORDER_PAY", "ALIPAY", "0", 0, "1", 1);
        MemberWalletFlowAggregateView consume = agg("RECHARGE_CREDIT", "CONSUME", null, "0", 0, "6", 1);
        MemberWalletFlowAggregateView history = agg("RECHARGE_CREDIT", "HISTORY", "WECHAT", "9", 1, "0", 0);

        List<FinanceWalletIeSupport.PayLeg> income = FinanceWalletIeSupport.incomePayLegs(List.of(recharge, history));
        assertEquals(1, income.size());
        assertEquals("WECHAT", income.get(0).method());
        assertEquals(new BigDecimal("8"), income.get(0).amount());

        List<FinanceWalletIeSupport.PayLeg> expense = FinanceWalletIeSupport.expensePayLegs(
                List.of(voucherPay, voucherCash, consume));
        assertEquals("MARKETING", leg(expense, "MARKETING").method());
        assertEquals(new BigDecimal("5"), leg(expense, "MARKETING").amount());
        assertEquals(2L, leg(expense, "MARKETING").count());
        assertEquals(new BigDecimal("1"), leg(expense, "ALIPAY").amount());
        assertEquals("INTERNAL", leg(expense, "INTERNAL").method());
        assertEquals(new BigDecimal("6"), leg(expense, "INTERNAL").amount());
    }

    @Test
    void details_absAmountOrderNoFallbackAndDrops() {
        Date now = new Date();
        MemberWalletFlowView pay = flow("VOUCHER", "ORDER_PAY", new BigDecimal("-5"), 7L, "", "BIZ1", now);
        MemberWalletFlowView zero = flow("VOUCHER", "ORDER_GRANT", BigDecimal.ZERO, 7L, "O1", null, now);
        MemberWalletFlowView history = flow("RECHARGE_CREDIT", "HISTORY", new BigDecimal("9"), 7L, "O2", null, now);
        MemberWalletFlowView blank = flow("SUBSIDY", "LOTTERY_GRANT", new BigDecimal("2"), 8L, " ", null, now);

        List<FinanceWalletIeSupport.Detail> expense = FinanceWalletIeSupport.expenseDetails(List.of(pay, zero, history, blank));
        assertEquals(1, expense.size());
        assertEquals("复购券·下单复购券支付", expense.get(0).type());
        assertEquals("BIZ1", expense.get(0).orderNo());
        assertEquals(new BigDecimal("5"), expense.get(0).amount());
        assertEquals(7L, expense.get(0).userId());

        List<FinanceWalletIeSupport.Detail> income = FinanceWalletIeSupport.incomeDetails(List.of(pay, blank));
        assertEquals(1, income.size());
        assertNull(income.get(0).orderNo());
        assertEquals(new BigDecimal("2"), income.get(0).amount());
        assertTrue(FinanceWalletIeSupport.incomeItems(null).isEmpty());
        assertTrue(FinanceWalletIeSupport.incomeDetails(null).isEmpty());
    }

    private static FinanceWalletIeSupport.PayLeg leg(List<FinanceWalletIeSupport.PayLeg> legs, String method) {
        return legs.stream().filter(item -> method.equals(item.method())).findFirst().orElseThrow();
    }

    private static MemberWalletFlowAggregateView agg(String asset, String scene, String payMethod,
                                                      String income, long incomeCount, String expense, long expenseCount) {
        MemberWalletFlowAggregateView row = new MemberWalletFlowAggregateView();
        row.setAsset(asset);
        row.setScene(scene);
        row.setPayMethod(payMethod);
        row.setIncomeAmount(new BigDecimal(income));
        row.setIncomeCount(incomeCount);
        row.setExpenseAmount(new BigDecimal(expense));
        row.setExpenseCount(expenseCount);
        return row;
    }

    private static MemberWalletFlowView flow(String asset, String scene, BigDecimal amount, Long userId,
                                             String orderNo, String bizId, Date createTime) {
        MemberWalletFlowView row = new MemberWalletFlowView();
        row.setAsset(asset);
        row.setScene(scene);
        row.setAmount(amount);
        row.setUserId(userId);
        row.setOrderNo(orderNo);
        row.setBizId(bizId);
        row.setCreateTime(createTime);
        return row;
    }
}
