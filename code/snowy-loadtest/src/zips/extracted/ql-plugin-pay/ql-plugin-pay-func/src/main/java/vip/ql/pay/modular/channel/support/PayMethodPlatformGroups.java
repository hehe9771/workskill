/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.support;

import java.util.List;

/**
 * C 端支付方法到通道产品码分组
 */
public final class PayMethodPlatformGroups {

    private static final List<String> WECHAT = List.of(
            "LESHUA_WX", "SAOMAFU", "JOINPAY_WX", "CHINAUMS", "WXPAY");
    private static final List<String> ALIPAY = List.of(
            "LESHUA_ALI", "SAOMAFU_ALI", "JOINPAY_ALI", "ALIPAY");
    private static final List<String> BALANCE = List.of("BALANCE");

    private PayMethodPlatformGroups() {
    }

    public static List<String> platformsOf(String payMethod) {
        if (payMethod == null) {
            return List.of();
        }
        return switch (payMethod) {
            case "WECHAT" -> WECHAT;
            case "ALIPAY" -> ALIPAY;
            case "BALANCE" -> BALANCE;
            default -> List.of();
        };
    }
}
