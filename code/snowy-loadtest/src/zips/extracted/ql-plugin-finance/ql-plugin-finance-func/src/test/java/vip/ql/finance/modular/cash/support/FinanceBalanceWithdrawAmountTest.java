package vip.ql.finance.modular.cash.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceBalanceWithdrawAmountTest {

    @Test
    void acceptsAnyIntegerBetweenMinAndMax() {
        FinancePlatformWithdrawRulesResult rules = rules("30", "500");

        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("30"), rules);
        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("31"), rules);
        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("40"), rules);
        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("60.00"), rules);
    }

    @Test
    void rejectsDecimalsAmountsBelowMinAndAboveMax() {
        FinancePlatformWithdrawRulesResult rules = rules("30", "500");

        assertMessage("只能是整数", new BigDecimal("30.5"), rules);
        assertMessage("最低提现金额为 30 元", new BigDecimal("20"), rules);
        assertMessage("单笔最高提现 500 元", new BigDecimal("510"), rules);
    }

    @Test
    void storedMultipleDoesNotRestrictTheAmount() {
        FinancePlatformWithdrawRulesResult rules = rules("30", "500");
        rules.setBalanceMultiple(2);

        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("30"), rules);
        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("31"), rules);
    }

    @Test
    void zeroMinimumOnlyRequiresAnInteger() {
        FinancePlatformWithdrawRulesResult rules = rules("0", "0");

        FinanceBalanceWithdrawAmount.assertAmount(new BigDecimal("7"), rules);
        assertMessage("只能是整数", new BigDecimal("7.2"), rules);
    }

    private static void assertMessage(String part, BigDecimal money, FinancePlatformWithdrawRulesResult rules) {
        CommonException error = assertThrows(CommonException.class,
                () -> FinanceBalanceWithdrawAmount.assertAmount(money, rules));
        assertTrue(error.getMessage().contains(part), error.getMessage());
    }

    private static FinancePlatformWithdrawRulesResult rules(String min, String max) {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setBalanceMinAmount(new BigDecimal(min));
        rules.setBalanceMaxAmount(new BigDecimal(max));
        return rules;
    }
}
