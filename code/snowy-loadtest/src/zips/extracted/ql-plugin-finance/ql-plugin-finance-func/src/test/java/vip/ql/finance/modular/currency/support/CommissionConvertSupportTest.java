package vip.ql.finance.modular.currency.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CommissionConvertSupportTest {

    @Test
    void balanceConvertKeepsTheConfiguredFee() {
        FinanceTransferFeeItemResult fee = new FinanceTransferFeeItemResult();
        fee.setMode("RATE");
        fee.setRatePercent(new BigDecimal("10"));
        CommissionConvertSupport.Quote quote = CommissionConvertSupport.quote("balance", new BigDecimal("20"), fee, subsidyFee("1.50"));
        assertEquals(CommissionConvertSupport.BALANCE, quote.target());
        assertEquals(0, new BigDecimal("20.00").compareTo(quote.amount()));
        assertEquals(0, new BigDecimal("2.00").compareTo(quote.fee()));
        assertEquals(0, new BigDecimal("18.00").compareTo(quote.arriveAmount()));
        assertEquals(CommissionConvertSupport.BIZ_TO_BALANCE, CommissionConvertSupport.bizType("BALANCE"));
    }

    @Test
    void subsidyConvertArrivesInFullWhenFeeIsUnset() {
        CommissionConvertSupport.Quote quote = CommissionConvertSupport.quote("SUBSIDY", new BigDecimal("8.5"), rateFee("10"), null);
        assertEquals(CommissionConvertSupport.SUBSIDY, quote.target());
        assertEquals(0, BigDecimal.ZERO.setScale(2).compareTo(quote.fee()));
        assertEquals(0, new BigDecimal("8.50").compareTo(quote.arriveAmount()));
        assertEquals(CommissionConvertSupport.BIZ_TO_SUBSIDY, CommissionConvertSupport.bizType("subsidy"));
    }

    @Test
    void subsidyConvertUsesItsOwnFee() {
        CommissionConvertSupport.Quote quote = CommissionConvertSupport.quote(
                "SUBSIDY", new BigDecimal("20"), rateFee("10"), subsidyFee("1.50"));
        assertEquals(CommissionConvertSupport.SUBSIDY, quote.target());
        assertEquals(0, new BigDecimal("20.00").compareTo(quote.amount()));
        assertEquals(0, new BigDecimal("1.50").compareTo(quote.fee()));
        assertEquals(0, new BigDecimal("18.50").compareTo(quote.arriveAmount()));
    }

    @Test
    void subsidyConvertHonorsMinAmount() {
        FinanceTransferFeeItemResult subsidy = subsidyFee("0");
        subsidy.setMinAmount(new BigDecimal("10"));
        assertThrows(CommonException.class,
                () -> CommissionConvertSupport.quote("SUBSIDY", new BigDecimal("8.50"), null, subsidy));
    }

    private static FinanceTransferFeeItemResult rateFee(String percent) {
        FinanceTransferFeeItemResult fee = new FinanceTransferFeeItemResult();
        fee.setMode("RATE");
        fee.setRatePercent(new BigDecimal(percent));
        return fee;
    }

    private static FinanceTransferFeeItemResult subsidyFee(String fixedAmount) {
        FinanceTransferFeeItemResult fee = new FinanceTransferFeeItemResult();
        fee.setMode("FIXED");
        fee.setFixedAmount(new BigDecimal(fixedAmount));
        return fee;
    }

    @Test
    void rejectsUnknownTarget() {
        assertThrows(CommonException.class, () -> CommissionConvertSupport.normalizeTarget("POINTS"));
    }
}
