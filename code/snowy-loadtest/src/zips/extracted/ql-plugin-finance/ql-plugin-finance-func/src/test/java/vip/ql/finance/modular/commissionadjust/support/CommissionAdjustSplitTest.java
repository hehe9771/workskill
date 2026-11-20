/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.support;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CommissionAdjustSplitTest {
    @Test
    void roleCoversAll() {
        var s = CommissionAdjustSplit.split(bd("80"), bd("10"), bd("50"));
        assertEquals(0, bd("50").compareTo(s.roleAmount()));
        assertEquals(0, s.balanceAmount().signum());
        assertEquals(0, s.debtAmount().signum());
    }
    @Test
    void roleThenBalance() {
        var s = CommissionAdjustSplit.split(bd("20"), bd("100"), bd("50"));
        assertEquals(0, bd("20").compareTo(s.roleAmount()));
        assertEquals(0, bd("30").compareTo(s.balanceAmount()));
        assertEquals(0, s.debtAmount().signum());
    }
    @Test
    void allThree() {
        var s = CommissionAdjustSplit.split(bd("10"), bd("15"), bd("50"));
        assertEquals(0, bd("10").compareTo(s.roleAmount()));
        assertEquals(0, bd("15").compareTo(s.balanceAmount()));
        assertEquals(0, bd("25").compareTo(s.debtAmount()));
    }
    @Test
    void emptyAccountsAllDebt() {
        var s = CommissionAdjustSplit.split(BigDecimal.ZERO, BigDecimal.ZERO, bd("30"));
        assertEquals(0, bd("30").compareTo(s.debtAmount()));
    }
    @Test
    void nullBalanceTreatedAsZero() {
        var s = CommissionAdjustSplit.split(null, null, bd("8"));
        assertEquals(0, bd("8").compareTo(s.debtAmount()));
    }
    private static BigDecimal bd(String v) { return new BigDecimal(v); }
}
