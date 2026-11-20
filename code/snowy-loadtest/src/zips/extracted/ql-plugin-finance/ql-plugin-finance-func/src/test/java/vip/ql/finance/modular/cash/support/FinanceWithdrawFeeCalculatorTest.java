/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FinanceWithdrawFeeCalculatorTest {

    @Test
    void included_floorsArrivalAndKeepsDebitAtRequest() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("10.01"), new BigDecimal("6"), FinancePlatformWithdrawRulesResult.FEE_INCLUDED);
        assertEquals(new BigDecimal("0.61"), result.serviceFee());
        assertEquals(new BigDecimal("9.40"), result.actualMoney());
        assertEquals(new BigDecimal("10.01"), result.debitAmount());
    }

    @Test
    void extra_ceilsFeeAndDebitsRequestPlusFee() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("1.01"), new BigDecimal("0.01"), FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        assertEquals(new BigDecimal("0.01"), result.serviceFee());
        assertEquals(new BigDecimal("1.01"), result.actualMoney());
        assertEquals(new BigDecimal("1.02"), result.debitAmount());
    }

    @Test
    void included_rejectsWhenArrivalIsZero() {
        assertThrows(CommonException.class, () -> FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("5.00"), new BigDecimal("100"), FinancePlatformWithdrawRulesResult.FEE_INCLUDED));
    }

    @Test
    void blankFeeMode_defaultsToIncluded() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("100.00"), null, null);
        assertEquals(new BigDecimal("0.00"), result.serviceFee());
        assertEquals(new BigDecimal("100.00"), result.actualMoney());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_INCLUDED, result.feeMode());
    }

    @Test
    void included_specExample_100at6Percent() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("100.00"), new BigDecimal("6"), FinancePlatformWithdrawRulesResult.FEE_INCLUDED);
        assertEquals(new BigDecimal("6.00"), result.serviceFee());
        assertEquals(new BigDecimal("94.00"), result.actualMoney());
        assertEquals(new BigDecimal("100.00"), result.debitAmount());
    }

    @Test
    void extra_specExample_5at6Percent() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("5.00"), new BigDecimal("6"), FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        assertEquals(new BigDecimal("0.30"), result.serviceFee());
        assertEquals(new BigDecimal("5.00"), result.actualMoney());
        assertEquals(new BigDecimal("5.30"), result.debitAmount());
    }

    @Test
    void extra_zeroRate_noFee() {
        BigDecimal request = new BigDecimal("12.34");
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                request, BigDecimal.ZERO, FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        assertEquals(new BigDecimal("0.00"), result.serviceFee());
        assertEquals(request, result.actualMoney());
        assertEquals(request, result.debitAmount());
    }

    @Test
    void blankStringFeeMode_defaultsToIncluded() {
        FinanceWithdrawFeeCalculator.Result result = FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("100.00"), new BigDecimal("6"), "   ");
        assertEquals(new BigDecimal("6.00"), result.serviceFee());
        assertEquals(new BigDecimal("94.00"), result.actualMoney());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_INCLUDED, result.feeMode());
    }

    @Test
    void unknownFeeMode_throws() {
        assertThrows(CommonException.class, () -> FinanceWithdrawFeeCalculator.calculate(
                new BigDecimal("100.00"), new BigDecimal("6"), "OTHER"));
    }
}
