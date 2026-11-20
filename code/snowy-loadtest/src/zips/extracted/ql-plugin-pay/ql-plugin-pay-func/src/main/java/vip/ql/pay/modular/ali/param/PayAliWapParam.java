/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.ali.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 支付宝WAP支付参数
 *
 * @author xuyuxiang
 */
@Getter
@Setter
public class PayAliWapParam {

    /** 商户订单编号 */
    @Schema(description = "商户订单编号")
    @NotBlank(message = "outTradeNo不能为空")
    private String outTradeNo;

    /** 支付完成浏览器回跳，空则沿用支付宝应用配置 */
    @Schema(description = "支付完成回跳地址")
    private String returnUrl;
}
