package vip.ql.pay.modular.order.support;

/**
 * doRefund 把已经决定的渠道退款单号传给各通道，避免通道内部再生成新单号。
 */
public final class PayRefundNoHolder {

    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private PayRefundNoHolder() {
    }

    public static void set(String refundNo) {
        CURRENT.set(refundNo);
    }

    public static String get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}
