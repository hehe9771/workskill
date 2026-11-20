/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.support;

import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;

/**
 * 退款金去向：空或非法值回落到退款金。
 * @author lyq
 */
public final class FinanceRefundFundSupport {

    private FinanceRefundFundSupport() {
    }

    public static String nonBalanceDest(FinanceRefundFundRulesResult rules) {
        if (rules == null) {
            return FinanceRefundFundRulesResult.REFUND_CREDIT;
        }
        return coerce(rules.getAfterSaleNonBalanceDest());
    }

    public static String depositDest(FinanceRefundFundRulesResult rules) {
        if (rules == null) {
            return FinanceRefundFundRulesResult.REFUND_CREDIT;
        }
        return coerce(rules.getDepositDest());
    }

    private static String coerce(String dest) {
        if (FinanceRefundFundRulesResult.BALANCE.equals(dest)
                || FinanceRefundFundRulesResult.REFUND_CREDIT.equals(dest)) {
            return dest;
        }
        return FinanceRefundFundRulesResult.REFUND_CREDIT;
    }
}
