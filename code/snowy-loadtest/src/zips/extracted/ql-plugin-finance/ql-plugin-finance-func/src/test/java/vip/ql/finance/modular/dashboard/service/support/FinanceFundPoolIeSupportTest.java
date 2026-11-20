package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.dashboard.result.FinanceIncomeExpenseItemResult;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceFundPoolIeSupportTest {

    @Test
    void buildRedPacketSummaryMapsApproxCategories() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setTotalBalanceAmount(new BigDecimal("35000"));

        MemberBalanceLogView adjust = new MemberBalanceLogView();
        adjust.setScene(MemberBalanceSceneEnum.ADJUST.getValue());
        adjust.setAmount(new BigDecimal("5000"));

        MemberBalanceLogView reward = new MemberBalanceLogView();
        reward.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        reward.setAmount(new BigDecimal("12000"));

        MemberBalanceLogView refund = new MemberBalanceLogView();
        refund.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        refund.setAmount(new BigDecimal("-3000"));

        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildRedPacketSummary(
                List.of(sign), List.of(adjust, reward, refund), "daily", "2026-06-16");

        assertEquals(new BigDecimal("35000"), r.getIncomeTotal());
        assertEquals(new BigDecimal("15000"), r.getExpenseTotal());
        assertEquals(new BigDecimal("20000"), r.getBalance());
        assertEquals("进入余额", r.getIncomeItems().get(0).getType());
        assertEquals(0, new BigDecimal("35000").compareTo(r.getIncomeItems().get(0).getAmount()));
        assertEquals("进入补贴券", r.getIncomeItems().get(1).getType());
        assertEquals(0, BigDecimal.ZERO.compareTo(r.getIncomeItems().get(1).getAmount()));
        assertEquals("进入佣金", r.getIncomeItems().get(2).getType());
        assertEquals(0, BigDecimal.ZERO.compareTo(r.getIncomeItems().get(2).getAmount()));
        assertEquals("用户投奖支出", r.getExpenseItems().get(0).getType());
        assertEquals(0, new BigDecimal("12000").compareTo(r.getExpenseItems().get(0).getAmount()));
        assertEquals("红包退回", r.getExpenseItems().get(1).getType());
        assertEquals(0, new BigDecimal("3000").compareTo(r.getExpenseItems().get(1).getAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(r.getExpenseItems().get(2).getAmount()));
    }

    @Test
    void emptySkeletonUsesPoolSpecificCategoryNames() {
        FinanceFundPoolIeSummaryResult c = FinanceFundPoolIeSupport.emptySkeleton("commission", "daily", "2026-06-16");
        assertEquals(List.of("订单分润", "招商奖励", "配送费", "仓储费", "补佣金", "其他分配"),
                c.getIncomeItems().stream().map(FinanceIncomeExpenseItemResult::getType).toList());
        assertEquals(List.of("转入余额", "冻结转入", "退款扣回", "扣佣金"),
                c.getExpenseItems().stream().map(FinanceIncomeExpenseItemResult::getType).toList());
        assertEquals("佣金池", c.getPoolName());
        assertTrue(c.getIncomeItems().stream().allMatch(i -> i.getAmount().compareTo(BigDecimal.ZERO) == 0));

        FinanceFundPoolIeSummaryResult b = FinanceFundPoolIeSupport.emptySkeleton("balance", "daily", "2026-06-16");
        assertEquals("佣金转入", b.getIncomeItems().get(0).getType());
        assertEquals("提现支出", b.getExpenseItems().get(0).getType());
        assertEquals(4, b.getIncomeItems().size());
        assertEquals(5, b.getExpenseItems().size());
        assertEquals("调账减少", b.getExpenseItems().get(3).getType());

        FinanceFundPoolIeSummaryResult f = FinanceFundPoolIeSupport.emptySkeleton("frozen", "daily", "2026-06-16");
        assertEquals(3, f.getIncomeItems().size());
        assertTrue(f.getIncomeItems().stream().allMatch(i -> i.getAmount().compareTo(BigDecimal.ZERO) == 0));
        assertEquals("冻结池", f.getPoolName());
    }

    @Test
    void buildRedPacketDetailsEmitsSignAndRewardRows() {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setUserId(1L);
        sign.setOrderId(1L);
        sign.setTotalBalanceAmount(new BigDecimal("100"));
        sign.setCreateTime(new Date());

        MemberBalanceLogView reward = new MemberBalanceLogView();
        reward.setUserId(1L);
        reward.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        reward.setAmount(new BigDecimal("40"));
        reward.setOrderNo("ORD2");
        reward.setCreateTime(new Date());

        List<FinanceFundPoolIeDetailResult> rows = FinanceFundPoolIeSupport.buildRedPacketDetails(
                List.of(sign), List.of(reward), Map.of("U1", "张三"), Map.of("U1", "个人用户"));

        assertEquals(2, rows.size());
        assertEquals("收入", rows.get(0).getFlowType());
        assertEquals("进入余额", rows.get(0).getCategory());
        assertEquals("支出", rows.get(1).getFlowType());
        assertEquals("用户投奖支出", rows.get(1).getCategory());
        assertEquals("已完成", rows.get(0).getStatus());
    }

    @Test
    void buildCommissionSummaryMapsRoleFlowScenes() {
        FinanceRoleFlow settle = roleFlow(FinanceRoleFlowSceneEnum.SETTLE.getValue(), "100");
        FinanceRoleFlow alloc = roleFlow(FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue(), "40");
        FinanceRoleFlow out = roleFlow(FinanceRoleFlowSceneEnum.TRANSFER_OUT.getValue(), "-30");
        FinanceRoleFlow claw = roleFlow(FinanceRoleFlowSceneEnum.SETTLE.getValue(), "-10");
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildCommissionSummary(
                List.of(settle, alloc, out, claw), "daily", "2026-06-16");
        assertEquals(0, new BigDecimal("140").compareTo(r.getIncomeTotal()));
        assertEquals(0, new BigDecimal("40").compareTo(r.getExpenseTotal()));
        assertEquals(0, new BigDecimal("100").compareTo(r.getIncomeItems().get(0).getAmount()));
        assertEquals(0, new BigDecimal("40").compareTo(r.getIncomeItems().get(1).getAmount()));
        assertEquals(0, new BigDecimal("30").compareTo(r.getExpenseItems().get(0).getAmount()));
        assertEquals(0, new BigDecimal("10").compareTo(r.getExpenseItems().get(2).getAmount()));
    }

    @Test
    void buildBalanceSummaryMapsBalanceScenes() {
        MemberBalanceLogView in = balanceLog(MemberBalanceSceneEnum.TRANSFER_IN.getValue(), "50");
        MemberBalanceLogView rech = balanceLog(MemberBalanceSceneEnum.RECHARGE.getValue(), "20");
        MemberBalanceLogView wd = balanceLog(MemberBalanceSceneEnum.WITHDRAW.getValue(), "-15");
        MemberBalanceLogView cons = balanceLog(MemberBalanceSceneEnum.CONSUME.getValue(), "-8");
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildBalanceSummary(
                List.of(in, rech, wd, cons), "daily", "2026-06-16");
        assertEquals(0, new BigDecimal("70").compareTo(r.getIncomeTotal()));
        assertEquals(0, new BigDecimal("23").compareTo(r.getExpenseTotal()));
    }

    @Test
    void buildBalanceSummaryMapsNegativeAdjustAsExpense() {
        MemberBalanceLogView down = balanceLog(MemberBalanceSceneEnum.ADJUST.getValue(), "-40");
        MemberBalanceLogView up = balanceLog(MemberBalanceSceneEnum.ADJUST.getValue(), "10");
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildBalanceSummary(
                List.of(down, up), "daily", "2026-08-13");
        assertEquals(0, new BigDecimal("10").compareTo(r.getIncomeTotal()));
        assertEquals(0, new BigDecimal("40").compareTo(r.getExpenseTotal()));
        assertEquals("调账减少", r.getExpenseItems().get(3).getType());
        assertEquals(0, new BigDecimal("40").compareTo(r.getExpenseItems().get(3).getAmount()));
        assertEquals(0, new BigDecimal("10").compareTo(r.getIncomeItems().get(3).getAmount()));
    }

    @Test
    void buildBalanceDetailsMapsNegativeAdjustAsExpense() {
        MemberBalanceLogView down = balanceLog(MemberBalanceSceneEnum.ADJUST.getValue(), "-40");
        MemberBalanceLogView up = balanceLog(MemberBalanceSceneEnum.ADJUST.getValue(), "10");
        List<FinanceFundPoolIeDetailResult> rows = FinanceFundPoolIeSupport.buildBalanceDetails(
                List.of(down, up), Map.of(), Map.of());
        assertEquals(2, rows.size());
        assertEquals("支出", rows.get(0).getFlowType());
        assertEquals("调账减少", rows.get(0).getCategory());
        assertEquals(0, new BigDecimal("40").compareTo(rows.get(0).getAmount()));
        assertEquals("收入", rows.get(1).getFlowType());
        assertEquals("其他收入", rows.get(1).getCategory());
    }

    @Test
    void buildPendingSummaryBucketsByRevenueType() {
        ShopOrderAllocDetail delivery = pending("DELIVERY_FEE", "deliveryStation", "10");
        ShopOrderAllocDetail promo = pending("PROMOTION_COMMISSION", "PROMOTER", "20");
        ShopOrderAllocDetail share = pending("SHOP_ORDER", "BRANCH", "30");
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildPendingSummary(
                List.of(delivery, promo, share), "daily", "2026-06-16");
        assertEquals(0, new BigDecimal("30").compareTo(r.getIncomeItems().get(0).getAmount()));
        assertEquals(0, new BigDecimal("20").compareTo(r.getIncomeItems().get(1).getAmount()));
        assertEquals(0, new BigDecimal("10").compareTo(r.getIncomeItems().get(2).getAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(r.getExpenseTotal()));
    }

    @Test
    void buildDebtSummaryMapsCreateAndPaid() {
        FinanceDebt created = new FinanceDebt();
        created.setDebtAmount(new BigDecimal("100"));
        FinanceDebt paid = new FinanceDebt();
        paid.setDebtAmount(new BigDecimal("40"));
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildDebtSummary(
                List.of(created), List.of(paid), "daily", "2026-06-16");
        assertEquals(0, new BigDecimal("100").compareTo(r.getIncomeTotal()));
        assertEquals(0, new BigDecimal("40").compareTo(r.getExpenseTotal()));
    }

    @Test
    void buildPlatformSummaryUsesFeeTransferFeeAndRecharge() {
        FinanceRechargeOrder order = new FinanceRechargeOrder();
        order.setAmount(new BigDecimal("80"));
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildPlatformSummary(
                new BigDecimal("20"), new BigDecimal("5"), List.of(order), "daily", "2026-06-16");
        assertEquals(0, new BigDecimal("105").compareTo(r.getIncomeTotal()));
        assertEquals(0, new BigDecimal("20").compareTo(r.getIncomeItems().get(0).getAmount()));
        assertEquals(0, new BigDecimal("5").compareTo(r.getIncomeItems().get(1).getAmount()));
        assertEquals(0, new BigDecimal("80").compareTo(r.getIncomeItems().get(2).getAmount()));
    }

    @Test
    void buildFrozenSummaryIsAllZeros() {
        FinanceFundPoolIeSummaryResult r = FinanceFundPoolIeSupport.buildFrozenSummary("daily", "2026-06-16");
        assertEquals(3, r.getIncomeItems().size());
        assertTrue(r.getIncomeItems().stream().allMatch(i -> i.getAmount().compareTo(BigDecimal.ZERO) == 0));
        assertTrue(FinanceFundPoolIeSupport.buildFrozenDetails().isEmpty());
    }

    private static FinanceRoleFlow roleFlow(String scene, String amount) {
        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setScene(scene);
        flow.setAmount(new BigDecimal(amount));
        flow.setUserId(1L);
        flow.setBizId("B1");
        flow.setCreateTime(new Date());
        return flow;
    }

    private static MemberBalanceLogView balanceLog(String scene, String amount) {
        MemberBalanceLogView log = new MemberBalanceLogView();
        log.setScene(scene);
        log.setAmount(new BigDecimal(amount));
        log.setUserId(1L);
        log.setCreateTime(new Date());
        return log;
    }

    private static ShopOrderAllocDetail pending(String revenueType, String roleCode, String amount) {
        ShopOrderAllocDetail d = new ShopOrderAllocDetail();
        d.setRevenueType(revenueType);
        d.setRoleCode(roleCode);
        d.setAllocAmount(new BigDecimal(amount));
        d.setBeneficiaryUserId(1L);
        d.setOrderNo("ORD1");
        d.setCreateTime(new Date());
        return d;
    }
}
