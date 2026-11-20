/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.util;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LotteryAccountResolverTest {

    private static final LotteryAccountResolver.RoleAccounts ACCOUNTS =
            new LotteryAccountResolver.RoleAccounts("COMMISSION", "BALANCE", "SUBSIDY");

    @Test
    void commissionFallsBackWhenNoIdentity() {
        assertEquals("SUBSIDY", LotteryAccountResolver.resolveActual("COMMISSION", "SUBSIDY", null));
        assertEquals("BALANCE", LotteryAccountResolver.resolveActual("COMMISSION", "BALANCE", ""));
    }

    @Test
    void allianceKeepsCommission() {
        assertEquals("COMMISSION", LotteryAccountResolver.resolveActual(
                "COMMISSION", "BALANCE", MemberIdentityTagEnum.ALLIANCE_LEADER.getValue()));
    }

    @Test
    void nonCommissionUnchanged() {
        assertEquals("SUBSIDY", LotteryAccountResolver.resolveActual("SUBSIDY", "BALANCE", null));
    }

    @Test
    void providerBeatsWarehouse() {
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(
                List.of("deliveryWarehouse", "providerB"), ACCOUNTS);
        assertEquals(LotteryAccountResolver.PROVIDER, r.matchedRole());
        assertEquals("COMMISSION", r.account());
    }

    @Test
    void providerBeatsLeader() {
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(
                List.of("providerB", "custom_stationmaster"), ACCOUNTS);
        assertEquals(LotteryAccountResolver.PROVIDER, r.matchedRole());
        assertEquals("COMMISSION", r.account());
    }

    @Test
    void leaderWhenNoProvider() {
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(
                List.of("custom_stationmaster"), ACCOUNTS);
        assertEquals(LotteryAccountResolver.LEADER, r.matchedRole());
        assertEquals("BALANCE", r.account());
    }

    @Test
    void historicalLeaderCodesCount() {
        assertEquals(LotteryAccountResolver.LEADER,
                LotteryAccountResolver.resolve(List.of("providerA"), ACCOUNTS).matchedRole());
        assertEquals(LotteryAccountResolver.LEADER,
                LotteryAccountResolver.resolve(List.of("custom_meng"), ACCOUNTS).matchedRole());
    }

    @Test
    void warehouseAndDistrictDoNotUpgrade() {
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(
                List.of("deliveryWarehouse", "agentDistrict"), ACCOUNTS);
        assertEquals(LotteryAccountResolver.MEMBER, r.matchedRole());
        assertEquals("SUBSIDY", r.account());
    }

    @Test
    void emptyCodesAreMember() {
        assertEquals(LotteryAccountResolver.MEMBER,
                LotteryAccountResolver.resolve(List.of(), ACCOUNTS).matchedRole());
    }

    @Test
    void extractCodesFromRoleJson() {
        String json = "[{\"beneficiaryCode\":\"providerB\",\"status\":\"active\"},"
                + "{\"beneficiaryCode\":\"deliveryStation\",\"status\":\"active\"}]";
        Set<String> codes = LotteryAccountResolver.extractBeneficiaryCodes(json);
        assertTrue(codes.contains("providerB"));
        assertTrue(codes.contains("deliveryStation"));
    }

    @Test
    void extractSkipsNonActive() {
        String json = "[{\"beneficiaryCode\":\"providerB\",\"status\":\"inactive\"}]";
        assertFalse(LotteryAccountResolver.extractBeneficiaryCodes(json).contains("providerB"));
    }

    @Test
    void blankAccountDefaultsBalance() {
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(
                List.of(), new LotteryAccountResolver.RoleAccounts(null, null, "  "));
        assertEquals("BALANCE", r.account());
    }

    @Test
    void lowercaseAccountsAreNormalized() {
        LotteryAccountResolver.RoleAccounts accounts =
                new LotteryAccountResolver.RoleAccounts("commission", "balance", "subsidy");
        LotteryAccountResolver.Resolved r = LotteryAccountResolver.resolve(List.of(), accounts);
        assertEquals(LotteryAccountResolver.MEMBER, r.matchedRole());
        assertEquals("SUBSIDY", r.account());
    }
}
