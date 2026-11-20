/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.api.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付平台路由参数
 *
 * @author lyq
 */
@Getter
@Setter
public class PayResolveParam {

    @Schema(description = "支付方式：WECHAT/ALIPAY/BALANCE")
    private String payMethod;

    @Schema(description = "支付场景")
    private String payScene;

    @Schema(description = "订单金额，单位元，字符串类型，如 0.01")
    private String orderAmount;

    @Schema(description = "显式支付平台；可选，传入时仅校验该平台")
    private String payPlatform;

    @Schema(description = "用户分流 NEW新用户 OLD老用户，空则只匹配不限用户的规则")
    private String userCohort;

    @Schema(description = "订单分流 EXPERIENCE体验单 NORMAL非体验单，空则只匹配不限订单的规则")
    private String orderKind;
}
