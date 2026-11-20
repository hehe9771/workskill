/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceExchangeCalculatorTest {

    @Test
    void targetAmountTruncatesAtConfiguredScale() {
        BigDecimal result = FinanceExchangeCalculator.targetAmount(
                new BigDecimal("10"), new BigDecimal("0.994"), 2);

        assertEquals(0, new BigDecimal("9.94").compareTo(result));
    }

    @Test
    void targetAmountRejectsResultTruncatedToZero() {
        CommonException exception = assertThrows(CommonException.class,
                () -> FinanceExchangeCalculator.targetAmount(
                        BigDecimal.ONE, new BigDecimal("0.0001"), 2));

        assertTrue(exception.getMessage().contains("兑换后金额为0"));
    }

    @Test
    void targetAmountRejectsNonPositiveRate() {
        assertThrows(CommonException.class,
                () -> FinanceExchangeCalculator.targetAmount(BigDecimal.TEN, BigDecimal.ZERO, 2));
    }

    @Test
    void targetAmountRejectsScaleAboveEight() {
        assertThrows(CommonException.class,
                () -> FinanceExchangeCalculator.targetAmount(BigDecimal.TEN, BigDecimal.ONE, 9));
    }
}
