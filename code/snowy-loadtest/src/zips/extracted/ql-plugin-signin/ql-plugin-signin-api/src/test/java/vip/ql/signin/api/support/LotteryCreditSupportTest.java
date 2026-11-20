/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LotteryCreditSupportTest {

    @Test
    void destAccountBlankOrNullFallsBackToBalance() {
        assertEquals("BALANCE", LotteryCreditSupport.destAccount(null));
        assertEquals("BALANCE", LotteryCreditSupport.destAccount(""));
        assertEquals("BALANCE", LotteryCreditSupport.destAccount("  "));
    }

    @Test
    void destAccountUsesSnapshotWithoutReResolvingIdentity() {
        assertEquals("SUBSIDY", LotteryCreditSupport.destAccount("SUBSIDY"));
        assertEquals("COMMISSION", LotteryCreditSupport.destAccount("COMMISSION"));
        assertEquals("BALANCE", LotteryCreditSupport.destAccount("BALANCE"));
    }

    @Test
    void remainPoolSubtractsAllGrantedBuckets() {
        BigDecimal remain = LotteryCreditSupport.remainPool(
                new BigDecimal("10.00"),
                new BigDecimal("1.00"),
                new BigDecimal("2.00"),
                new BigDecimal("3.00"));
        assertEquals(0, new BigDecimal("4.00").compareTo(remain));
    }

    @Test
    void remainPoolTreatsNullGrantedAsZero() {
        BigDecimal remain = LotteryCreditSupport.remainPool(new BigDecimal("10.00"), null, null, null);
        assertEquals(0, new BigDecimal("10.00").compareTo(remain));
    }

    @Test
    void applyGrantedIncrementsMatchingSnapshotAccountOnly() {
        MemberFirstOrderSign subsidy = packageWith("SUBSIDY");
        LotteryCreditSupport.applyGranted(subsidy, new BigDecimal("1.20"));
        assertEquals(0, new BigDecimal("1.20").compareTo(subsidy.getGrantedSubsidy()));
        assertEquals(0, BigDecimal.ZERO.compareTo(nz(subsidy.getGrantedBalance())));
        assertEquals(0, BigDecimal.ZERO.compareTo(nz(subsidy.getGrantedCommission())));

        MemberFirstOrderSign commission = packageWith("COMMISSION");
        LotteryCreditSupport.applyGranted(commission, new BigDecimal("0.50"));
        assertEquals(0, new BigDecimal("0.50").compareTo(commission.getGrantedCommission()));
        assertEquals(0, BigDecimal.ZERO.compareTo(nz(commission.getGrantedBalance())));

        MemberFirstOrderSign balance = packageWith(null);
        LotteryCreditSupport.applyGranted(balance, new BigDecimal("0.30"));
        assertEquals(0, new BigDecimal("0.30").compareTo(balance.getGrantedBalance()));
        assertEquals(0, BigDecimal.ZERO.compareTo(nz(balance.getGrantedSubsidy())));
    }

    @Test
    void userAmountExhaustedWhenGrantedReachesPool() {
        MemberFirstOrderSign overCount = packageWith("BALANCE");
        overCount.setTotalBalanceAmount(new BigDecimal("20.00"));
        overCount.setGrantedBalance(new BigDecimal("40.00"));
        overCount.setTotalSignTimes(8);
        overCount.setSignedTimes(12);
        MemberFirstOrderSign pending = packageWith("BALANCE");
        pending.setTotalBalanceAmount(new BigDecimal("20.00"));
        pending.setGrantedBalance(new BigDecimal("10.00"));
        pending.setTotalSignTimes(10);
        pending.setSignedTimes(0);
        assertTrue(LotteryCreditSupport.isUserAmountExhausted(java.util.List.of(overCount, pending)));

        pending.setGrantedBalance(BigDecimal.ZERO);
        overCount.setGrantedBalance(new BigDecimal("10.00"));
        assertFalse(LotteryCreditSupport.isUserAmountExhausted(java.util.List.of(overCount, pending)));
    }

    @Test
    void remainBelowMinDoesNotAward() {
        assertFalse(LotteryCreditSupport.canAward(BigDecimal.ZERO));
        assertFalse(LotteryCreditSupport.canAward(new BigDecimal("0.009")));
        assertFalse(LotteryCreditSupport.canAward(new BigDecimal("-0.01")));
        assertFalse(LotteryCreditSupport.canAward(null));
        assertTrue(LotteryCreditSupport.canAward(new BigDecimal("0.01")));
        assertTrue(LotteryCreditSupport.canAward(new BigDecimal("1.00")));
    }

    @Test
    void minFloorDoesNotBumpWhenRemainBelowOneCent() {
        assertEquals(0, BigDecimal.ZERO.compareTo(
                LotteryCreditSupport.applyMinFloor(BigDecimal.ZERO, BigDecimal.ZERO)));
        assertEquals(0, BigDecimal.ZERO.compareTo(
                LotteryCreditSupport.applyMinFloor(new BigDecimal("0.01"), new BigDecimal("0.009"))));
        assertEquals(0, new BigDecimal("0.01").compareTo(
                LotteryCreditSupport.applyMinFloor(BigDecimal.ZERO, new BigDecimal("1.00"))));
        assertEquals(0, new BigDecimal("0.40").compareTo(
                LotteryCreditSupport.applyMinFloor(new BigDecimal("0.50"), new BigDecimal("0.40"))));
    }

    @Test
    void oldLogsWithNullPackageIdDoNotCountTowardNewDailyLimit() {
        assertFalse(LotteryCreditSupport.countsTowardPackageDailyLimit(null, 1L));
        assertFalse(LotteryCreditSupport.countsTowardPackageDailyLimit(null, 1L));
        assertTrue(LotteryCreditSupport.countsTowardPackageDailyLimit(1L, 1L));
        assertFalse(LotteryCreditSupport.countsTowardPackageDailyLimit(2L, 1L));
    }

    private static MemberFirstOrderSign packageWith(String actualAccount) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setActualAccount(actualAccount);
        sign.setGrantedBalance(BigDecimal.ZERO);
        sign.setGrantedSubsidy(BigDecimal.ZERO);
        sign.setGrantedCommission(BigDecimal.ZERO);
        return sign;
    }

    private static BigDecimal nz(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
