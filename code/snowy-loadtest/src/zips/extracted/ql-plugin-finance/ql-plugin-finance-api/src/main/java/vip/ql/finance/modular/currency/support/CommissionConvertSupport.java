package vip.ql.finance.modular.currency.support;

import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.support.FinanceTransferFeeSupport;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 普通用户佣金转余额、转补贴券的金额计算。
 */
public final class CommissionConvertSupport {

    public static final String COMMISSION = "COMMISSION";
    public static final String BALANCE = "BALANCE";
    public static final String SUBSIDY = "SUBSIDY";
    public static final String BIZ_TO_BALANCE = "COMMISSION_TO_BALANCE";
    public static final String BIZ_TO_SUBSIDY = "COMMISSION_TO_SUBSIDY";
    public static final String WALLET_SCENE = "COMMISSION_CONVERT";

    private CommissionConvertSupport() {
    }

    public static String normalizeTarget(String target) {
        if (target == null) {
            throw new CommonException("转出目标不正确");
        }
        String normalized = target.trim().toUpperCase();
        if (!BALANCE.equals(normalized) && !SUBSIDY.equals(normalized)) {
            throw new CommonException("转出目标不正确");
        }
        return normalized;
    }

    public static String bizType(String target) {
        return BALANCE.equals(normalizeTarget(target)) ? BIZ_TO_BALANCE : BIZ_TO_SUBSIDY;
    }

    public static Quote quote(String target, BigDecimal amount, FinanceTransferFeeItemResult balanceFee,
                              FinanceTransferFeeItemResult subsidyFee) {
        String normalized = normalizeTarget(target);
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转出金额必须大于0");
        }
        BigDecimal money = amount.setScale(2, RoundingMode.HALF_UP);
        FinanceTransferFeeItemResult rule = FinanceTransferFeeSupport.mergeItem(
                BALANCE.equals(normalized) ? balanceFee : subsidyFee);
        FinanceTransferFeeSupport.validateForTransfer(rule, money);
        BigDecimal fee = FinanceTransferFeeSupport.calcFee(rule, money);
        return new Quote(normalized, money, fee, FinanceTransferFeeSupport.arriveAmount(money, fee));
    }

    public record Quote(String target, BigDecimal amount, BigDecimal fee, BigDecimal arriveAmount) {
    }
}
