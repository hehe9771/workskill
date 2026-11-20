/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.order.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 订单退款参数
 *
 * @author xuyuxiang
 */
@Getter
@Setter
public class PayOrderRefundParam {

    /** id */
    @Schema(description = "id")
    @NotNull(message = "id不能为空")
    private Long id;

    /** 退款金额 */
    @Schema(description = "退款金额")
    @NotBlank(message = "refundAmount不能为空")
    private String refundAmount;

    @Schema(description = "渠道退款单号。空则新开一笔；已有处理中退款时必须为空或等于该单号")
    private String outRefundNo;
}
