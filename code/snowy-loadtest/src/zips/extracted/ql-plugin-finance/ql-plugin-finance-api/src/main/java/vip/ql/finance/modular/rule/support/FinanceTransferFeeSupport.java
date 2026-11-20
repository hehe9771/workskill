/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * 财务转赠Fee支撑
 *
 * @author lyq
 */
public final class FinanceTransferFeeSupport {
    public static final String MODE_RATE = "RATE";
    public static final String MODE_FIXED = "FIXED";

    private FinanceTransferFeeSupport() {}

    public static FinanceTransferFeeItemResult defaults() {
        FinanceTransferFeeItemResult r = new FinanceTransferFeeItemResult();
        r.setMode(MODE_RATE);
        r.setRatePercent(BigDecimal.ZERO);
        r.setFixedAmount(BigDecimal.ZERO);
        r.setMinAmount(BigDecimal.ZERO);
        r.setMaxAmount(BigDecimal.ZERO);
        return r;
    }

    /**
     * 计算手续费：固定额或按比例，结果保留两位。
     */
    public static BigDecimal calcFee(FinanceTransferFeeItemResult item, BigDecimal amount) {
        FinanceTransferFeeItemResult safe = mergeItem(item);
        if (MODE_FIXED.equals(safe.getMode())) {
            return scale2(safe.getFixedAmount());
        }
        return amount.multiply(safe.getRatePercent())
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /**
     * 转账前校验金额上下限，手续费不能把到账额吃光。
     */
    public static void validateForTransfer(FinanceTransferFeeItemResult item, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转账金额必须大于0");
        }
        FinanceTransferFeeItemResult safe = mergeItem(item);
        if (safe.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(safe.getMinAmount()) < 0) {
            throw new CommonException("转出金额不能低于最低转出金额 ¥{}",
                    safe.getMinAmount().setScale(2, RoundingMode.HALF_UP));
        }
        if (safe.getMaxAmount().compareTo(BigDecimal.ZERO) > 0
                && amount.compareTo(safe.getMaxAmount()) > 0) {
            throw new CommonException("转出金额不能超过最多转出金额 ¥{}",
                    safe.getMaxAmount().setScale(2, RoundingMode.HALF_UP));
        }
        BigDecimal fee = calcFee(safe, amount);
        if (fee.compareTo(amount) >= 0) {
            throw new CommonException("手续费过高，到账金额必须大于0");
        }
    }

    public static BigDecimal arriveAmount(BigDecimal amount, BigDecimal fee) {
        return amount.subtract(fee).setScale(2, RoundingMode.HALF_UP);
    }

    public static FinanceTransferFeeItemResult mergeItem(FinanceTransferFeeItemResult raw) {
        FinanceTransferFeeItemResult d = defaults();
        if (raw == null) {
            return d;
        }
        if (MODE_FIXED.equalsIgnoreCase(StrUtil.blankToDefault(raw.getMode(), MODE_RATE))) {
            d.setMode(MODE_FIXED);
        } else {
            d.setMode(MODE_RATE);
        }
        d.setRatePercent(nullToZero(raw.getRatePercent()));
        d.setFixedAmount(nullToZero(raw.getFixedAmount()));
        d.setMinAmount(nullToZero(raw.getMinAmount()));
        d.setMaxAmount(nullToZero(raw.getMaxAmount()));
        return d;
    }

    /**
     * 保存手续费规则：比例 0–100，固定额必须小于最低转出额。
     */
    public static void validateForSave(FinanceTransferFeeItemResult raw) {
        FinanceTransferFeeItemResult item = mergeItem(raw);
        if (item.getRatePercent().compareTo(BigDecimal.ZERO) < 0
                || item.getRatePercent().compareTo(new BigDecimal("100")) >= 0) {
            throw new CommonException("手续费比例须在0–100之间");
        }
        if (item.getFixedAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("固定手续费不能小于0");
        }
        if (item.getMinAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("最低转出金额不能小于0");
        }
        if (item.getMaxAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("最多转出金额不能小于0");
        }
        if (item.getMaxAmount().compareTo(BigDecimal.ZERO) > 0
                && item.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                && item.getMaxAmount().compareTo(item.getMinAmount()) < 0) {
            throw new CommonException("最多转出金额不能低于最低转出金额");
        }
        if (MODE_FIXED.equals(item.getMode())
                && item.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                && item.getMinAmount().compareTo(item.getFixedAmount()) <= 0) {
            throw new CommonException("固定手续费必须小于最低转出金额");
        }
    }

    private static BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private static BigDecimal scale2(BigDecimal value) {
        return nullToZero(value).setScale(2, RoundingMode.HALF_UP);
    }
}
