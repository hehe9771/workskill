/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.enums;

import lombok.Getter;
import vip.ql.pay.api.enums.PayPlatformEnum;

/**
 * 订单支付平台枚举（与 API 层 PayPlatformEnum 对齐）
 *
 * @author xuyuxiang
 **/
@Getter
public enum PayOrderPayPlatformEnum {

    ALIPAY(PayPlatformEnum.ALIPAY.getValue()),
    WXPAY(PayPlatformEnum.WXPAY.getValue()),
    BALANCE(PayPlatformEnum.BALANCE.getValue()),
    LESHUA_WX(PayPlatformEnum.LESHUA_WX.getValue()),
    LESHUA_ALI(PayPlatformEnum.LESHUA_ALI.getValue()),
    SAOMAFU(PayPlatformEnum.SAOMAFU.getValue()),
    SAOMAFU_ALI(PayPlatformEnum.SAOMAFU_ALI.getValue()),
    FAST_MONEY(PayPlatformEnum.FAST_MONEY.getValue()),
    FAST_ALIPAY(PayPlatformEnum.FAST_ALIPAY.getValue()),
    QUICK_PAY(PayPlatformEnum.QUICK_PAY.getValue()),
    ZJZF(PayPlatformEnum.ZJZF.getValue()),
    CHINAUMS(PayPlatformEnum.CHINAUMS.getValue()),
    JOINPAY(PayPlatformEnum.JOINPAY.getValue());

    private final String value;

    PayOrderPayPlatformEnum(String value) {
        this.value = value;
    }

    public static void validate(String value) {
        PayPlatformEnum.validate(value);
    }
}
