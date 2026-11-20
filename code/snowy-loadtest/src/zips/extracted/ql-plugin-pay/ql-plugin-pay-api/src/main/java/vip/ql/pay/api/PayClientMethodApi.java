/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api;

/**
 * C端支付方式开关 API，供订单等业务插件调用。
 *
 * @author lyq
 */
public interface PayClientMethodApi {

    /**
     * 校验场景是否支持指定单一支付方式。
     */
    void validate(String scene, String payMethod);

    /**
     * 校验场景是否支持指定通道及余额组合。
     */
    void validateCombined(String scene, String payMethod, boolean useBalance);
}
