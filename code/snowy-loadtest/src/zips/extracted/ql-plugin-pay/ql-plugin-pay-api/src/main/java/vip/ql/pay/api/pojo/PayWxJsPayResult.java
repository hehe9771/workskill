/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付微信Js支付出参
 */
@Getter
@Setter
@Schema(description = "微信小程序支付准备结果")
public class PayWxJsPayResult {

    private Boolean paid;

    private String appId;

    private String timeStamp;

    private String nonceStr;

    private String packageValue;

    private String signType;

    private String paySign;
}
