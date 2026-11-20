/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.util.LotteryAccountResolver;
import vip.ql.shop.modular.product.entity.ShopProductFirstSignRule;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopProductFirstSignRuleSupportTest {

    @Test
    void commissionWithoutFallbackPreparesRows() {
        ShopProductFirstSignRule row = row(1, 24, 93, LotteryAccountResolver.COMMISSION, null);
        List<ShopProductFirstSignRule> prepared =
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(row));
        assertEquals(1, prepared.size());
        assertEquals(LotteryAccountResolver.COMMISSION, prepared.get(0).getLotteryAccount());
        assertNull(prepared.get(0).getFallbackAccount());
    }

    @Test
    void unifiedMultipleRowsBecomesCommonException() {
        CommonException ex = assertThrows(CommonException.class, () ->
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 2, List.of(
                        row(1, 1, 10, "BALANCE", null),
                        row(2, 1, 20, "SUBSIDY", null))));
        assertEquals("统一规则只能有一条签到配置", ex.getMessage());
    }

    @Test
    void validNonUnifiedAssignsSeqFromOne() {
        List<ShopProductFirstSignRule> prepared = ShopProductFirstSignRuleSupport.prepareReplaceRows(
                9L, "N", 2, List.of(
                        row(9, 3, 80, "SUBSIDY", null, 7),
                        row(8, 5, 70, LotteryAccountResolver.COMMISSION, "BALANCE", 10)));
        assertEquals(2, prepared.size());
        assertEquals(9L, prepared.get(0).getProductId());
        assertEquals(1, prepared.get(0).getExperienceSeq());
        assertEquals(Integer.valueOf(80), prepared.get(0).getSubsidyRatio());
        assertEquals(Integer.valueOf(7), prepared.get(0).getVoucherRatio());
        assertEquals(Integer.valueOf(1), prepared.get(0).getDailySignTimes());
        assertEquals(9L, prepared.get(1).getProductId());
        assertEquals(2, prepared.get(1).getExperienceSeq());
        assertEquals(LotteryAccountResolver.COMMISSION, prepared.get(1).getLotteryAccount());
        assertEquals("BALANCE", prepared.get(1).getFallbackAccount());
        assertNull(prepared.get(0).getId());
    }

    @Test
    void unifiedAlwaysUsesSeqOne() {
        ShopProductFirstSignRule first = row(1, 10, 80, "BALANCE", null);
        ShopProductFirstSignRule second = row(2, 20, 70, "SUBSIDY", null);
        assertEquals(first, ShopProductFirstSignRuleSupport.resolveSlot("Y", 2, List.of(first, second)));
        assertEquals(first, ShopProductFirstSignRuleSupport.resolveSlot(null, 3, List.of(first)));
    }

    @Test
    void nonUnifiedUsesMatchingSeq() {
        ShopProductFirstSignRule first = row(1, 10, 80, "BALANCE", null);
        ShopProductFirstSignRule second = row(2, 20, 70, "SUBSIDY", null);
        List<ShopProductFirstSignRule> slots = List.of(first, second);
        assertEquals(second, ShopProductFirstSignRuleSupport.resolveSlot("N", 2, slots));
        assertEquals(first, ShopProductFirstSignRuleSupport.resolveSlot("N", 1, slots));
        assertNull(ShopProductFirstSignRuleSupport.resolveSlot("N", 3, slots));
    }

    @Test
    void missingSlotsResolveToNullIncludingUnifiedEmpty() {
        assertNull(ShopProductFirstSignRuleSupport.resolveSlot("Y", 1, List.of()));
        assertNull(ShopProductFirstSignRuleSupport.resolveSlot("Y", 1, null));
        assertNull(ShopProductFirstSignRuleSupport.resolveSlot("N", 1, List.of()));
    }

    @Test
    void experienceOffClearsWithoutValidatingRowCount() {
        List<ShopProductFirstSignRule> leftover = List.of(
                row(1, 24, 93, "BALANCE", null),
                row(2, 1, 10, "SUBSIDY", null));
        assertEquals("N", ShopProductFirstSignRuleSupport.resolveFirstOrderRedPacket("N", "Y", "Y"));
        assertEquals("N", ShopProductFirstSignRuleSupport.resolveFirstOrderRedPacket("Y", "N", "Y"));
        List<ShopProductFirstSignRule> prepared = ShopProductFirstSignRuleSupport.prepareReplaceRowsIfRedOn(
                "N", "Y", "Y", 4003L, "N", 1, leftover);
        assertTrue(prepared.isEmpty());
        List<ShopProductFirstSignRule> preparedWhenNotParticipating =
                ShopProductFirstSignRuleSupport.prepareReplaceRowsIfRedOn(
                        "Y", "N", "Y", 4003L, "N", 1, leftover);
        assertTrue(preparedWhenNotParticipating.isEmpty());
    }

    @Test
    void omittedRedPacketDoesNotClearWhenExperienceAndCommissionOn() {
        assertFalse(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "Y", null));
        assertFalse(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "Y", ""));
        assertFalse(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "Y", "  "));
        assertNull(ShopProductFirstSignRuleSupport.resolveFirstOrderRedPacket("Y", "Y", null));
        assertNull(ShopProductFirstSignRuleSupport.resolveFirstOrderRedPacket("Y", "Y", ""));
    }

    @Test
    void prepareReplaceRowsNormalizesNullAndZeroDailyToOne() {
        ShopProductFirstSignRule blank = row(1, 24, 93, "BALANCE", null, 7, null);
        ShopProductFirstSignRule zero = row(1, 24, 93, "BALANCE", null, 7, 0);
        assertEquals(Integer.valueOf(1),
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(blank))
                        .get(0).getDailySignTimes());
        assertEquals(Integer.valueOf(1),
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(zero))
                        .get(0).getDailySignTimes());
    }

    @Test
    void prepareReplaceRowsKeepsConfiguredDailySignTimes() {
        ShopProductFirstSignRule src = row(1, 24, 93, "BALANCE", null, 7, 2);
        List<ShopProductFirstSignRule> prepared =
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(src));
        assertEquals(Integer.valueOf(2), prepared.get(0).getDailySignTimes());
    }

    @Test
    void prepareReplaceRowsRejectsDailyGreaterThanSignTimes() {
        CommonException ex = assertThrows(CommonException.class, () ->
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(
                        row(1, 3, 93, "BALANCE", null, 7, 5))));
        assertEquals("每日签到次数不能大于签到次数", ex.getMessage());
    }

    @Test
    void prepareReplaceRowsKeepsMemberCommission() {
        ShopProductFirstSignRule src = row(1, 24, 93, "COMMISSION", null, 7, 1);
        src.setLotteryAccountProvider("COMMISSION");
        src.setLotteryAccountLeader("COMMISSION");
        src.setLotteryAccountMember("COMMISSION");
        ShopProductFirstSignRule prepared =
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(src)).get(0);
        assertEquals("COMMISSION", prepared.getLotteryAccountMember());
        assertEquals("COMMISSION", prepared.getLotteryAccount());
    }

    @Test
    void prepareReplaceRowsCopiesRoleAccounts() {
        ShopProductFirstSignRule src = row(1, 24, 93, "BALANCE", null, 7, 1);
        src.setLotteryAccountProvider("SUBSIDY");
        src.setLotteryAccountLeader("COMMISSION");
        src.setLotteryAccountMember("BALANCE");
        ShopProductFirstSignRule prepared =
                ShopProductFirstSignRuleSupport.prepareReplaceRows(4003L, "Y", 1, List.of(src)).get(0);
        assertEquals("SUBSIDY", prepared.getLotteryAccountProvider());
        assertEquals("COMMISSION", prepared.getLotteryAccountLeader());
        assertEquals("BALANCE", prepared.getLotteryAccountMember());
    }

    @Test
    void roleAccountsOfPrefersSlotOverFallback() {
        ShopProductFirstSignRule slot = row(1, 24, 93, "BALANCE", null);
        slot.setLotteryAccountProvider("SUBSIDY");
        slot.setLotteryAccountLeader("BALANCE");
        slot.setLotteryAccountMember("SUBSIDY");
        LotteryAccountResolver.RoleAccounts fallback =
                new LotteryAccountResolver.RoleAccounts("COMMISSION", "COMMISSION", "BALANCE");
        LotteryAccountResolver.RoleAccounts resolved =
                ShopProductFirstSignRuleSupport.roleAccountsOf(slot, fallback);
        assertEquals("SUBSIDY", resolved.provider());
        assertEquals("BALANCE", resolved.leader());
        assertEquals("SUBSIDY", resolved.member());
    }

    @Test
    void explicitNOrExperienceOffClearsSlots() {
        assertTrue(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "Y", "N"));
        assertTrue(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("N", "Y", "Y"));
        assertTrue(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "N", "Y"));
        assertFalse(ShopProductFirstSignRuleSupport.shouldClearFirstSignSlots("Y", "Y", "Y"));
    }

    private static ShopProductFirstSignRule row(int seq, int signTimes, int subsidyRatio,
                                                String lotteryAccount, String fallbackAccount) {
        return row(seq, signTimes, subsidyRatio, lotteryAccount, fallbackAccount, null);
    }

    private static ShopProductFirstSignRule row(int seq, int signTimes, int subsidyRatio,
                                                String lotteryAccount, String fallbackAccount, Integer voucherRatio) {
        ShopProductFirstSignRule rule = new ShopProductFirstSignRule();
        rule.setExperienceSeq(seq);
        rule.setSignTimes(signTimes);
        rule.setSubsidyRatio(subsidyRatio);
        rule.setLotteryAccount(lotteryAccount);
        rule.setFallbackAccount(fallbackAccount);
        rule.setVoucherRatio(voucherRatio);
        return rule;
    }

    private static ShopProductFirstSignRule row(int seq, int signTimes, int subsidyRatio,
                                                String lotteryAccount, String fallbackAccount,
                                                Integer voucherRatio, Integer dailySignTimes) {
        ShopProductFirstSignRule rule = row(seq, signTimes, subsidyRatio, lotteryAccount, fallbackAccount, voucherRatio);
        rule.setDailySignTimes(dailySignTimes);
        return rule;
    }
}
