/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

/**
 * 创建订单参数
 *
 * @author xuyuxiang
 */
@Getter
@Setter
public class PayOrderCreateParam {

    /** 支付平台 */
    @Schema(description = "payPlatform")
    @NotBlank(message = "payPlatform不能为空")
    private String payPlatform;
}
