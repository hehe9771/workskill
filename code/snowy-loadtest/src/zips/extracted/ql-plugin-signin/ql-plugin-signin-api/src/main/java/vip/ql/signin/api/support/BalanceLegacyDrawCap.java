package vip.ql.signin.api.support;

import java.math.BigDecimal;

/**
 * 余额签到的历史应领截断。只比较余额应领和已领，不看补贴券、佣金。
 */
public final class BalanceLegacyDrawCap {

    private BalanceLegacyDrawCap() {}

    /**
     * @param proposed 按现有规则算出的本次金额
     * @param entitled 余额包奖池合计
     * @param already  余额包已发余额加上云众红包流水
     */
    public static BigDecimal apply(BigDecimal proposed, BigDecimal entitled, BigDecimal already) {
        BigDecimal gain = LotteryCreditSupport.nz(proposed);
        BigDecimal total = LotteryCreditSupport.nz(entitled);
        BigDecimal drawn = LotteryCreditSupport.nz(already);
        if (drawn.compareTo(total) > 0) {
            return LotteryCreditSupport.MIN_AWARD;
        }
        if (drawn.add(gain).compareTo(total) > 0) {
            BigDecimal gap = total.subtract(drawn);
            if (gap.compareTo(BigDecimal.ZERO) <= 0) {
                return LotteryCreditSupport.MIN_AWARD;
            }
            return gap;
        }
        return gain;
    }
}
