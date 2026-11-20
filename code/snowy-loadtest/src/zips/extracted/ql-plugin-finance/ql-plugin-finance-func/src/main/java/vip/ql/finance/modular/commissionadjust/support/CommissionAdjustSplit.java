/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.support;

import java.math.BigDecimal;

/**
 * Commission调账Split
 *
 * @author lyq
 */
public final class CommissionAdjustSplit {
    public record Result(BigDecimal roleAmount, BigDecimal balanceAmount, BigDecimal debtAmount) {}
    public static Result split(BigDecimal roleBalance, BigDecimal memberBalance, BigDecimal amount) {
        BigDecimal remain = nz(amount);
        BigDecimal role = nz(roleBalance).min(remain).max(BigDecimal.ZERO);
        remain = remain.subtract(role);
        BigDecimal bal = nz(memberBalance).min(remain).max(BigDecimal.ZERO);
        remain = remain.subtract(bal);
        return new Result(role, bal, remain.max(BigDecimal.ZERO));
    }
    private static BigDecimal nz(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
