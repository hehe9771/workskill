package vip.ql.finance.modular.rule.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class FinanceTransferFeeSupportTest {

    @Test
    void rateModeCalculatesTwoScaleHalfUp() {
        FinanceTransferFeeItemResult item = item("RATE", "1.5", "0", "0", "0");
        assertEquals(0, new BigDecimal("1.50").compareTo(
                FinanceTransferFeeSupport.calcFee(item, new BigDecimal("100"))));
    }

    @Test
    void fixedModeUsesFixedAmount() {
        FinanceTransferFeeItemResult item = item("FIXED", "0", "2.00", "0", "0");
        assertEquals(0, new BigDecimal("2.00").compareTo(
                FinanceTransferFeeSupport.calcFee(item, new BigDecimal("100"))));
    }

    @Test
    void rejectsBelowMinAmount() {
        FinanceTransferFeeItemResult item = item("RATE", "0", "0", "50", "0");
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForTransfer(item, new BigDecimal("49.99")));
    }

    @Test
    void rejectsFeeNotLessThanAmount() {
        FinanceTransferFeeItemResult item = item("FIXED", "0", "100", "0", "0");
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForTransfer(item, new BigDecimal("100")));
    }

    @Test
    void zeroFeeAllowed() {
        FinanceTransferFeeItemResult item = item("RATE", "0", "0", "0", "0");
        assertDoesNotThrow(() -> FinanceTransferFeeSupport.validateForTransfer(item, new BigDecimal("10")));
        assertEquals(0, BigDecimal.ZERO.compareTo(
                FinanceTransferFeeSupport.calcFee(item, new BigDecimal("10"))));
    }

    @Test
    void saveRejectsRateAtOneHundredPercent() {
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForSave(item("RATE", "100", "0", "0", "0")));
    }

    @Test
    void saveRejectsFixedFeeAtOrAboveMinimumAmount() {
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForSave(item("FIXED", "0", "10", "10", "0")));
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForSave(item("FIXED", "0", "10", "9.99", "0")));
    }

    @Test
    void rejectsAboveMaxAmount() {
        FinanceTransferFeeItemResult item = item("RATE", "0", "0", "0", "100");
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForTransfer(item, new BigDecimal("100.01")));
    }

    @Test
    void zeroMaxAmountMeansUnlimited() {
        FinanceTransferFeeItemResult item = item("RATE", "0", "0", "0", "0");
        assertDoesNotThrow(() -> FinanceTransferFeeSupport.validateForTransfer(item, new BigDecimal("99999")));
    }

    @Test
    void saveRejectsMaxBelowMin() {
        assertThrows(CommonException.class,
                () -> FinanceTransferFeeSupport.validateForSave(item("RATE", "0", "0", "50", "40")));
    }

    @Test
    void mergeCopiesMaxAmount() {
        FinanceTransferFeeItemResult raw = item("RATE", "1", "0", "10", "200");
        assertEquals(0, new BigDecimal("200").compareTo(FinanceTransferFeeSupport.mergeItem(raw).getMaxAmount()));
    }

    private static FinanceTransferFeeItemResult item(String mode, String rate, String fixed, String min, String max) {
        FinanceTransferFeeItemResult r = new FinanceTransferFeeItemResult();
        r.setMode(mode);
        r.setRatePercent(new BigDecimal(rate));
        r.setFixedAmount(new BigDecimal(fixed));
        r.setMinAmount(new BigDecimal(min));
        r.setMaxAmount(new BigDecimal(max));
        return r;
    }
}
