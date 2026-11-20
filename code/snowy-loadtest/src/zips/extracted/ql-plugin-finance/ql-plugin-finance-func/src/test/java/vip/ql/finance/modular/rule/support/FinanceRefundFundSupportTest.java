/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.support;

import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 退款金去向：空或非法值回落到退款金。
 */
class FinanceRefundFundSupportTest {

    @Test
    void nonBalanceDestNullRulesCoercesToRefundCredit() {
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.nonBalanceDest(null));
    }

    @Test
    void nonBalanceDestBlankCoercesToRefundCredit() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setAfterSaleNonBalanceDest("");
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.nonBalanceDest(rules));
    }

    @Test
    void nonBalanceDestIllegalCoercesToRefundCredit() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setAfterSaleNonBalanceDest("FOO");
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.nonBalanceDest(rules));
    }

    @Test
    void depositDestNullRulesCoercesToRefundCredit() {
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.depositDest(null));
    }

    @Test
    void depositDestBlankCoercesToRefundCredit() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setDepositDest("");
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.depositDest(rules));
    }

    @Test
    void depositDestIllegalCoercesToRefundCredit() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setDepositDest("FOO");
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT,
                FinanceRefundFundSupport.depositDest(rules));
    }
}
