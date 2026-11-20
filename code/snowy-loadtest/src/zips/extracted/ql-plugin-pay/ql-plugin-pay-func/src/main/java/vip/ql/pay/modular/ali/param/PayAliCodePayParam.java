/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.ali.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付宝付款码支付参数
 *
 * @author xuyuxiang
 */
@Getter
@Setter
public class PayAliCodePayParam {

    /** 付款码 */
    @Schema(description = "付款码")
    @NotBlank(message = "authCode不能为空")
    private String authCode;

    /** 商户订单编号 */
    @Schema(description = "商户订单编号")
    @NotBlank(message = "outTradeNo不能为空")
    private String outTradeNo;
}
