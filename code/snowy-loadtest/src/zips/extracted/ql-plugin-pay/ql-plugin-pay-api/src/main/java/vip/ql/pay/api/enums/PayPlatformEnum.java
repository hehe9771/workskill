/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.enums;

import lombok.Getter;
import vip.ql.common.exception.CommonException;

import java.util.Arrays;

/**
 * 对外支付平台枚举
 *
 * @author yubaoshan
 **/
@Getter
public enum PayPlatformEnum {

    /** 支付宝 */
    ALIPAY("ALIPAY"),

    /** 微信支付 */
    WXPAY("WXPAY"),

    /** 会员余额支付（站内钱包，同步扣款） */
    BALANCE("BALANCE"),

    /** 乐刷微信 */
    LESHUA_WX("LESHUA_WX"),

    /** 乐刷支付宝 */
    LESHUA_ALI("LESHUA_ALI"),

    /** 扫码富微信 */
    SAOMAFU("SAOMAFU"),

    /** 扫码富支付宝 */
    SAOMAFU_ALI("SAOMAFU_ALI"),

    /** 快钱微信 */
    FAST_MONEY("FAST_MONEY"),

    /** 快钱支付宝 */
    FAST_ALIPAY("FAST_ALIPAY"),

    /** 快钱快捷 */
    QUICK_PAY("QUICK_PAY"),

    /** 中金支付 */
    ZJZF("ZJZF"),

    /** 银联商务 */
    CHINAUMS("CHINAUMS"),

    /** 汇聚微信 */
    JOINPAY_WX("JOINPAY_WX"),

    /** 汇聚支付宝 */
    JOINPAY_ALI("JOINPAY_ALI"),

    /** 银联商务云闪付 */
    CHINAUMS_YSF("CHINAUMS_YSF"),

    /** 汇聚支付 */
    JOINPAY("JOINPAY");

    private final String value;

    PayPlatformEnum(String value) {
        this.value = value;
    }

    public static PayPlatformEnum of(String value) {
        return Arrays.stream(values())
                .filter(item -> item.getValue().equals(value))
                .findFirst()
                .orElseThrow(() -> new CommonException("不支持的支付平台：{}", value));
    }

    public static void validate(String value) {
        of(value);
    }
}
