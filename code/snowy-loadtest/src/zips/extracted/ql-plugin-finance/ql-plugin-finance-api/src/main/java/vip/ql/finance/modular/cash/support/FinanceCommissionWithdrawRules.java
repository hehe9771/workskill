/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;

import java.math.BigDecimal;

/**
 * 佣金提现的开关、起提、单笔最高和手续费。余额、退款金、充值金、现金收益不走这里。
 */
public final class FinanceCommissionWithdrawRules {

    private FinanceCommissionWithdrawRules() {
    }

    public static void assertConfig(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null) {
            return;
        }
        BigDecimal min = rules.getCommissionMinAmount();
        BigDecimal max = rules.getCommissionMaxAmount();
        if (min != null && min.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("佣金起提金额不能为负");
        }
        if (max != null && max.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("佣金最大金额不能为负");
        }
        if (min != null && max != null && min.compareTo(BigDecimal.ZERO) > 0 && max.compareTo(BigDecimal.ZERO) > 0
                && max.compareTo(min) < 0) {
            throw new CommonException("佣金最大金额不能小于起提金额");
        }
        BigDecimal rate = rules.getCommissionServiceRate();
        if (rate != null && (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(new BigDecimal("100")) > 0)) {
            throw new CommonException("佣金手续费须在0–100之间");
        }
        Integer count = rules.getCommissionUserDailyCount();
        if (count != null && count < 0) {
            throw new CommonException("单人单日最多提现不能为负");
        }
        BigDecimal daily = rules.getCommissionUserDailyMax();
        if (daily != null && daily.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("每日提现最大额不能为负");
        }
        if (min != null && daily != null && min.compareTo(BigDecimal.ZERO) > 0 && daily.compareTo(BigDecimal.ZERO) > 0
                && daily.compareTo(min) < 0) {
            throw new CommonException("每日提现最大额不能小于起提金额");
        }
    }

    public static void assertEnabled(FinancePlatformWithdrawRulesResult rules) {
        if (rules != null && Boolean.FALSE.equals(rules.getCommissionWithdrawEnabled())) {
            throw new CommonException("佣金提现未开启");
        }
    }

    public static void assertSingleMax(BigDecimal money, FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || money == null || rules.getCommissionMaxAmount() == null) {
            return;
        }
        if (rules.getCommissionMaxAmount().compareTo(BigDecimal.ZERO) > 0
                && money.compareTo(rules.getCommissionMaxAmount()) > 0) {
            throw new CommonException("单笔最高提现 {} 元", plain(rules.getCommissionMaxAmount()));
        }
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
