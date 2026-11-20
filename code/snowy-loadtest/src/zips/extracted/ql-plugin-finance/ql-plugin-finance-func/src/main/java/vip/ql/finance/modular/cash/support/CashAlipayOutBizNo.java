package vip.ql.finance.modular.cash.support;

/**
 * 支付宝提现商户单号。同一笔提现的同一次尝试永远用同一个号。
 */
public final class CashAlipayOutBizNo {

    private CashAlipayOutBizNo() {
    }

    public static String of(Long cashId, int attempt) {
        return "C" + cashId + "A" + attempt;
    }
}
