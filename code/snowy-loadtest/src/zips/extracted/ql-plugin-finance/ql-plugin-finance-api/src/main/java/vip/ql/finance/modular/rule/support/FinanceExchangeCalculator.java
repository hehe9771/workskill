/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.support;

import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class FinanceExchangeCalculator {

    private FinanceExchangeCalculator() {
    }

    public static BigDecimal targetAmount(BigDecimal source, BigDecimal rate, int scale) {
        if (source == null || source.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("转出金额必须大于0");
        }
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("汇率必须大于0");
        }
        if (scale < 0 || scale > 8) {
            throw new CommonException("兑换精度须在0–8之间");
        }
        BigDecimal target = source.multiply(rate).setScale(scale, RoundingMode.DOWN);
        if (target.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("兑换后金额为0");
        }
        return target;
    }
}
