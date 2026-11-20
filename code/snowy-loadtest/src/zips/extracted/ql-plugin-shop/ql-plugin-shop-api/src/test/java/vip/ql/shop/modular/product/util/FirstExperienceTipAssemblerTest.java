/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;
import vip.ql.shop.modular.product.result.ShopProductClientResult;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FirstExperienceTipAssemblerTest {

    private static final LotteryAccountResolver.RoleAccounts ACCOUNTS =
            new LotteryAccountResolver.RoleAccounts("COMMISSION", "SUBSIDY", "BALANCE");

    @Test
    void remainTimesIsTimesMinusUsed() {
        assertEquals(2, FirstExperienceTipAssembler.remainTimes(3, 1));
        assertEquals(0, FirstExperienceTipAssembler.remainTimes(1, 3));
        assertEquals(1, FirstExperienceTipAssembler.remainTimes(0, 0));
    }

    @Test
    void notFirstModeReturnsNull() {
        assertNull(FirstExperienceTipAssembler.assemble(
                false, 3, true, List.of(slot(1, 24, 93, "BALANCE", null)),
                0, 1, false, ACCOUNTS, List.of(), new BigDecimal("39.80")));
    }

    @Test
    void unloggedCommissionAccountSetsHint() {
        LotteryAccountResolver.RoleAccounts accounts =
                new LotteryAccountResolver.RoleAccounts("COMMISSION", "SUBSIDY", "COMMISSION");
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 1, true, List.of(slot(1, 24, 93, LotteryAccountResolver.COMMISSION, "SUBSIDY")),
                0, 1, false, accounts, List.of(), new BigDecimal("100.00"));
        assertNotNull(tip);
        assertTrue(tip.getLoginRequiredHint());
        assertEquals(1, tip.getItems().size());
        assertEquals(LotteryAccountResolver.COMMISSION, tip.getItems().get(0).getLotteryAccount());
        assertEquals(LotteryAccountResolver.COMMISSION, tip.getItems().get(0).getActualAccount());
        assertEquals(new BigDecimal("93.00"), tip.getItems().get(0).getPoolAmount());
    }

    @Test
    void loggedOrdinaryUserUsesMemberAccount() {
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 1, true, List.of(slot(1, 24, 50, LotteryAccountResolver.COMMISSION, "SUBSIDY")),
                0, 1, true, ACCOUNTS, List.of(), new BigDecimal("80.00"));
        assertFalse(tip.getLoginRequiredHint());
        assertEquals("BALANCE", tip.getItems().get(0).getActualAccount());
        assertEquals("BALANCE", tip.getItems().get(0).getLotteryAccount());
    }

    @Test
    void loggedLeaderUsesLeaderAccount() {
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 1, true, List.of(slot(1, 12, 80, LotteryAccountResolver.COMMISSION, "BALANCE")),
                0, 1, true, ACCOUNTS, List.of("custom_stationmaster"), new BigDecimal("50.00"));
        assertEquals(LotteryAccountResolver.SUBSIDY, tip.getItems().get(0).getActualAccount());
        assertFalse(tip.getLoginRequiredHint());
    }

    @Test
    void loggedProviderUsesProviderAccountAndBeatsLeader() {
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 1, true, List.of(slot(1, 12, 80, "BALANCE", null)),
                0, 1, true, ACCOUNTS, List.of("custom_stationmaster", "providerB"),
                new BigDecimal("50.00"));
        assertEquals(LotteryAccountResolver.COMMISSION, tip.getItems().get(0).getLotteryAccount());
        assertEquals(LotteryAccountResolver.COMMISSION, tip.getItems().get(0).getActualAccount());
    }

    @Test
    void nonUnifiedSlicesUsedPlusOneThroughUsedPlusQty() {
        List<ShopProductFirstSignRule> slots = List.of(
                slot(1, 1, 10, "BALANCE", null),
                slot(2, 2, 20, "SUBSIDY", null),
                slot(3, 3, 30, LotteryAccountResolver.COMMISSION, "BALANCE"));
        ShopProductClientResult.FirstExperienceTip qty1 = FirstExperienceTipAssembler.assemble(
                true, 3, false, slots, 1, 1, true, ACCOUNTS, List.of(), new BigDecimal("100.00"));
        assertEquals(2, qty1.getRemainingTimes());
        assertEquals(List.of(2), qty1.getItems().stream().map(ShopProductClientResult.FirstExperienceTipItem::getSeq).toList());
        assertEquals("BALANCE", qty1.getItems().get(0).getActualAccount());

        ShopProductClientResult.FirstExperienceTip qty2 = FirstExperienceTipAssembler.assemble(
                true, 3, false, slots, 1, 2, true, ACCOUNTS, List.of(), new BigDecimal("100.00"));
        assertEquals(List.of(2, 3), qty2.getItems().stream().map(ShopProductClientResult.FirstExperienceTipItem::getSeq).toList());
        assertEquals("BALANCE", qty2.getItems().get(1).getActualAccount());
    }

    @Test
    void nonUnifiedUsesPerSlotRoleAccounts() {
        ShopProductFirstSignRule first = slot(1, 1, 10, "BALANCE", null);
        first.setLotteryAccountProvider("COMMISSION");
        first.setLotteryAccountLeader("COMMISSION");
        first.setLotteryAccountMember("BALANCE");
        ShopProductFirstSignRule second = slot(2, 2, 20, "SUBSIDY", null);
        second.setLotteryAccountProvider("SUBSIDY");
        second.setLotteryAccountLeader("BALANCE");
        second.setLotteryAccountMember("SUBSIDY");
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 2, false, List.of(first, second), 1, 1, true, ACCOUNTS, List.of(),
                new BigDecimal("100.00"));
        assertEquals("SUBSIDY", tip.getItems().get(0).getActualAccount());
    }

    @Test
    void unifiedKeepsSingleItemEvenWhenQtyGreaterThanOne() {
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 3, true, List.of(slot(1, 24, 93, "SUBSIDY", null)),
                0, 2, true, ACCOUNTS, List.of("custom_stationmaster"), new BigDecimal("10.00"));
        assertTrue(tip.getUnified());
        assertEquals(3, tip.getRemainingTimes());
        assertEquals(1, tip.getItems().size());
        assertEquals(1, tip.getItems().get(0).getSeq());
        assertEquals(new BigDecimal("9.30"), tip.getItems().get(0).getPoolAmount());
    }

    @Test
    void customPopupDescReplacesGeneratedLines() {
        List<String> lines = FirstExperienceTipAssembler.resolvePopupLines(
                "首单获得1次厂家补贴，每天1次\n不支持退货退款，总计体验最低补贴93%，复购不参与补贴。",
                null, 1, 93);
        assertEquals(List.of(
                "首单获得1次厂家补贴，每天1次",
                "不支持退货退款，总计体验最低补贴93%，复购不参与补贴。"), lines);
    }

    @Test
    void blankPopupDescFallsBackToGeneratedLines() {
        ShopProductClientResult.FirstExperienceTip tip = new ShopProductClientResult.FirstExperienceTip();
        tip.setItems(List.of());
        List<String> lines = FirstExperienceTipAssembler.resolvePopupLines("  \n", tip, 1, 93);
        assertEquals(List.of(
                "首单获得1次厂家补贴，每天1次",
                "不支持退货退款，总计体验最低补贴93%，复购不参与补贴。"), lines);
    }

    @Test
    void popupLinesIncludeDestinationAndLoginHint() {
        LotteryAccountResolver.RoleAccounts accounts =
                new LotteryAccountResolver.RoleAccounts("COMMISSION", "SUBSIDY", "COMMISSION");
        ShopProductClientResult.FirstExperienceTip tip = FirstExperienceTipAssembler.assemble(
                true, 1, true, List.of(slot(1, 24, 93, LotteryAccountResolver.COMMISSION, "BALANCE")),
                0, 1, false, accounts, List.of(), new BigDecimal("100.00"));
        List<String> lines = FirstExperienceTipAssembler.popupLines(tip, 1, 93);
        assertTrue(lines.stream().anyMatch(line -> line.contains("可获得24次厂家补贴")
                && line.contains("每日签到1次")
                && line.contains("补贴最高93%")));
        assertTrue(lines.stream().anyMatch(line -> line.contains("登录后按角色匹配入账账户")));
    }

    @Test
    void clientResultCopiesTipFromProduct() {
        vip.ql.shop.modular.product.entity.ShopProduct product =
                new vip.ql.shop.modular.product.entity.ShopProduct();
        product.setId(4003L);
        product.setProductName("青蓝山泉");
        product.setPurchaseMode("FIRST");
        ShopProductClientResult.FirstExperienceTip tip = new ShopProductClientResult.FirstExperienceTip();
        tip.setRemainingTimes(2);
        tip.setUnified(true);
        tip.setLoginRequiredHint(true);
        product.setFirstExperienceTip(tip);

        ShopProductClientResult result = ShopProductClientResult.from(product);
        assertNotNull(result.getFirstExperienceTip());
        assertEquals(2, result.getFirstExperienceTip().getRemainingTimes());
        assertTrue(result.getFirstExperienceTip().getLoginRequiredHint());
    }

    private static ShopProductFirstSignRule slot(int seq, int signTimes, int ratio,
                                                 String lottery, String fallback) {
        ShopProductFirstSignRule row = new ShopProductFirstSignRule();
        row.setExperienceSeq(seq);
        row.setSignTimes(signTimes);
        row.setSubsidyRatio(ratio);
        row.setLotteryAccount(lottery);
        row.setFallbackAccount(fallback);
        return row;
    }
}
