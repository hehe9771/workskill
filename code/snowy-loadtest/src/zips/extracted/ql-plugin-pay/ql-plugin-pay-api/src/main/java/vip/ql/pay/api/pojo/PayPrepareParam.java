/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 统一调起支付参数
 */
@Getter
@Setter
public class PayPrepareParam {

    @Schema(description = "支付来源：wx/mp/h5/android/ios/zfb")
    private String paySource;

    @Schema(description = "微信小程序/公众号登录 code，用于换取 openId")
    private String code;

    @Schema(description = "买家 openId / buyerId，已获取时可直接传入")
    private String openId;

    @Schema(description = "支付用户ID（余额支付扣款人，代付时为代付人）")
    private String payUserId;

    @Schema(description = "客户端 IP")
    private String clientIp;

    @Schema(description = "前端回跳地址")
    private String returnUrl;

    @Schema(description = "调起场景：JSAPI/H5/APP/NATIVE/WAP/PC，可选")
    private String tradeType;
}
