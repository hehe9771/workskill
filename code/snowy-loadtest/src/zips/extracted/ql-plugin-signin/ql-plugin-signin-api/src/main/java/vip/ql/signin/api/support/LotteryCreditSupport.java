/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;

/**
 * 抽奖入账按发包快照 actualAccount 路由；剩余奖池扣全部 granted_*。
 *
 * @author lyq
 */
public final class LotteryCreditSupport {

    public static final String BALANCE = "BALANCE";
    public static final String SUBSIDY = "SUBSIDY";
    public static final String COMMISSION = "COMMISSION";

    public static final BigDecimal MIN_AWARD = new BigDecimal("0.01");

    private LotteryCreditSupport() {}

    /** 空白快照按余额入账；禁止在抽取时重算身份。 */
    public static String destAccount(String actualAccount) {
        return StrUtil.blankToDefault(StrUtil.trim(actualAccount), BALANCE);
    }

    public static BigDecimal nz(BigDecimal value) {
        return ObjectUtil.defaultIfNull(value, BigDecimal.ZERO);
    }

    public static BigDecimal grantedTotal(BigDecimal grantedBalance, BigDecimal grantedSubsidy,
                                         BigDecimal grantedCommission) {
        return nz(grantedBalance).add(nz(grantedSubsidy)).add(nz(grantedCommission));
    }

    public static BigDecimal remainPool(BigDecimal totalBalanceAmount, BigDecimal grantedBalance,
                                       BigDecimal grantedSubsidy, BigDecimal grantedCommission) {
        return nz(totalBalanceAmount).subtract(grantedTotal(grantedBalance, grantedSubsidy, grantedCommission));
    }

    public static BigDecimal remainPool(MemberFirstOrderSign sign) {
        if (sign == null) {
            return BigDecimal.ZERO;
        }
        return remainPool(sign.getTotalBalanceAmount(), sign.getGrantedBalance(),
                sign.getGrantedSubsidy(), sign.getGrantedCommission());
    }

    public static BigDecimal grantedTotal(MemberFirstOrderSign sign) {
        if (sign == null) {
            return BigDecimal.ZERO;
        }
        return grantedTotal(sign.getGrantedBalance(), sign.getGrantedSubsidy(), sign.getGrantedCommission());
    }

    /** remain < 0.01 不可发奖。 */
    public static boolean canAward(BigDecimal remainPool) {
        return nz(remainPool).compareTo(MIN_AWARD) >= 0;
    }

    /**
     * 用户名下奖池已经发完或发超。次数还在时本次只能发 0.01，不能拒绝签到。
     */
    public static boolean isUserAmountExhausted(Iterable<MemberFirstOrderSign> signs) {
        BigDecimal pool = BigDecimal.ZERO;
        BigDecimal granted = BigDecimal.ZERO;
        boolean any = false;
        if (signs != null) {
            for (MemberFirstOrderSign sign : signs) {
                if (sign == null) {
                    continue;
                }
                any = true;
                pool = pool.add(nz(sign.getTotalBalanceAmount()));
                granted = granted.add(grantedTotal(sign));
            }
        }
        if (!any) {
            return false;
        }
        return pool.subtract(granted).compareTo(MIN_AWARD) < 0;
    }

    /**
     * 剩余奖池足够时套 0.01 下限并封顶 remain；奖池不足时不抬到 0.01。
     */
    public static BigDecimal applyMinFloor(BigDecimal gain, BigDecimal remainPool) {
        BigDecimal remain = nz(remainPool);
        if (!canAward(remain)) {
            return BigDecimal.ZERO;
        }
        BigDecimal value = nz(gain);
        if (value.compareTo(MIN_AWARD) < 0) {
            value = MIN_AWARD;
        }
        if (value.compareTo(remain) > 0) {
            value = remain;
        }
        return value;
    }

    /** 按快照账户累加对应 granted_*。 */
    public static void applyGranted(MemberFirstOrderSign sign, BigDecimal gain) {
        if (sign == null || gain == null) {
            return;
        }
        String dest = destAccount(sign.getActualAccount());
        if (SUBSIDY.equals(dest)) {
            sign.setGrantedSubsidy(nz(sign.getGrantedSubsidy()).add(gain));
        } else if (COMMISSION.equals(dest)) {
            sign.setGrantedCommission(nz(sign.getGrantedCommission()).add(gain));
        } else {
            sign.setGrantedBalance(nz(sign.getGrantedBalance()).add(gain));
        }
    }

    /** 旧流水 sign_package_id 为空时不计入新日限。 */
    public static boolean countsTowardPackageDailyLimit(Long logSignPackageId, Long packageId) {
        return packageId != null && packageId.equals(logSignPackageId);
    }
}
