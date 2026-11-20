/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;

import java.math.BigDecimal;

/**
 * 余额提现的整数、起提和单笔最高。退款金、充值金、现金收益和角色佣金不走这里。
 */
public final class FinanceBalanceWithdrawAmount {

    public static final BigDecimal DEFAULT_MIN = new BigDecimal("30");
    public static final int DEFAULT_MULTIPLE = 1;

    private FinanceBalanceWithdrawAmount() {
    }

    public static void assertConfig(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null) {
            return;
        }
        BigDecimal min = rules.getBalanceMinAmount();
        BigDecimal max = rules.getBalanceMaxAmount();
        if (min != null && (min.compareTo(BigDecimal.ZERO) < 0 || !isWholeYuan(min))) {
            throw new CommonException("余额起提金额须为非负整数");
        }
        if (max != null && (max.compareTo(BigDecimal.ZERO) < 0 || !isWholeYuan(max))) {
            throw new CommonException("余额单笔最高须为非负整数");
        }
        if (min != null && max != null && min.compareTo(BigDecimal.ZERO) > 0 && max.compareTo(BigDecimal.ZERO) > 0
                && max.compareTo(min) < 0) {
            throw new CommonException("余额单笔最高不能小于起提金额");
        }
        BigDecimal daily = rules.getBalanceUserDailyMax();
        if (daily != null && (daily.compareTo(BigDecimal.ZERO) < 0 || !isWholeYuan(daily))) {
            throw new CommonException("余额每日最大提现额度须为非负整数");
        }
        if (min != null && daily != null && min.compareTo(BigDecimal.ZERO) > 0 && daily.compareTo(BigDecimal.ZERO) > 0
                && daily.compareTo(min) < 0) {
            throw new CommonException("余额每日最大提现额度不能小于起提金额");
        }
    }

    public static void assertAmount(BigDecimal money, FinancePlatformWithdrawRulesResult rules) {
        if (!isWholeYuan(money)) {
            throw new CommonException("提现金额只能是整数");
        }
        BigDecimal min = minAmount(rules);
        BigDecimal max = maxAmount(rules);
        if (min.compareTo(BigDecimal.ZERO) > 0 && money.compareTo(min) < 0) {
            throw new CommonException("最低提现金额为 {} 元", plain(min));
        }
        if (max.compareTo(BigDecimal.ZERO) > 0 && money.compareTo(max) > 0) {
            throw new CommonException("单笔最高提现 {} 元", plain(max));
        }
    }

    private static BigDecimal minAmount(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || rules.getBalanceMinAmount() == null) {
            return DEFAULT_MIN;
        }
        return rules.getBalanceMinAmount();
    }

    private static BigDecimal maxAmount(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null || rules.getBalanceMaxAmount() == null) {
            return BigDecimal.ZERO;
        }
        return rules.getBalanceMaxAmount();
    }

    private static boolean isWholeYuan(BigDecimal money) {
        return money != null && money.stripTrailingZeros().scale() <= 0;
    }

    private static String plain(BigDecimal value) {
        return value.stripTrailingZeros().toPlainString();
    }
}
