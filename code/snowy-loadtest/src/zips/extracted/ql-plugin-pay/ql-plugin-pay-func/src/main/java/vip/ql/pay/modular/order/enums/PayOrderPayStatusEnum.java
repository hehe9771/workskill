/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.enums;

import lombok.Getter;

/**
 * 订单支付状态枚举，此枚举仅记录了最终状态
 *
 * @author xuyuxiang
 **/
@Getter
public enum PayOrderPayStatusEnum {

    /**
     * 已下单：只是下单了商品，还没创建交易
     */
    NO_TRADE("NO_TRADE"),
    /**
     * 交易关闭：未付款交易超时关闭，未付款主动关闭，或支付完成后全额退款
     */
    TRADE_CLOSED("TRADE_CLOSED");

    private final String value;

    PayOrderPayStatusEnum(String value) {
        this.value = value;
    }

    /**
     * 关单时仅待支付/支付中状态才允许改本地 TRADE_CLOSED，避免覆盖已付单。
     */
    public static boolean isPendingPayStatus(String status) {
        if (status == null || status.isEmpty() || NO_TRADE.value.equals(status)) {
            return true;
        }
        return switch (status) {
            case "NOTPAY", "WAIT_PAY", "TRADE_WAIT_BUYER_PAY", "WAIT_BUYER_PAY", "USERPAYING" -> true;
            case "SUCCESS", "TRADE_SUCCESS", "TRADE_FINISHED", "TRADE_CLOSED", "CLOSED", "REVOKED", "PAYERROR" ->
                    false;
            default -> false;
        };
    }
}
