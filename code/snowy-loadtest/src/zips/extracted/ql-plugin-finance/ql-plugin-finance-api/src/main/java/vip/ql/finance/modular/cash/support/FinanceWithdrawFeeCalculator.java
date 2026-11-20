/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FinanceWithdrawFeeCalculator {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private FinanceWithdrawFeeCalculator() {
    }

    public static Result calculate(BigDecimal money, BigDecimal ratePercent, String feeMode) {
        if (money == null || money.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("提现金额必须大于0");
        }
        BigDecimal rate = ratePercent == null ? BigDecimal.ZERO : ratePercent;
        if (rate.compareTo(BigDecimal.ZERO) < 0 || rate.compareTo(HUNDRED) > 0) {
            throw new CommonException("手续费比例须在0–100之间");
        }
        String mode = resolveFeeMode(feeMode);
        BigDecimal amount = money.setScale(2, RoundingMode.HALF_UP);
        if (FinancePlatformWithdrawRulesResult.FEE_EXTRA.equals(mode)) {
            BigDecimal fee = amount.multiply(rate).divide(HUNDRED, 2, RoundingMode.CEILING);
            return new Result(fee, amount, amount.add(fee), rate, mode);
        }
        BigDecimal actual = amount.multiply(HUNDRED.subtract(rate)).divide(HUNDRED, 2, RoundingMode.FLOOR);
        if (actual.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("到账金额必须大于0");
        }
        return new Result(amount.subtract(actual), actual, amount, rate, mode);
    }

    private static String resolveFeeMode(String feeMode) {
        if (feeMode == null || feeMode.isBlank()) {
            return FinancePlatformWithdrawRulesResult.FEE_INCLUDED;
        }
        if (FinancePlatformWithdrawRulesResult.FEE_INCLUDED.equals(feeMode)) {
            return FinancePlatformWithdrawRulesResult.FEE_INCLUDED;
        }
        if (FinancePlatformWithdrawRulesResult.FEE_EXTRA.equals(feeMode)) {
            return FinancePlatformWithdrawRulesResult.FEE_EXTRA;
        }
        throw new CommonException("手续费扣除方式仅支持不另算或另算");
    }

    public record Result(BigDecimal serviceFee, BigDecimal actualMoney, BigDecimal debitAmount,
                         BigDecimal feeRate, String feeMode) {
    }
}
