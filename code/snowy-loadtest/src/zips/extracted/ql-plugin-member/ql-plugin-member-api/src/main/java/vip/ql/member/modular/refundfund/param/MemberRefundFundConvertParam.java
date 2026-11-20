/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端退款金转余额参数
 */
@Getter
@Setter
public class MemberRefundFundConvertParam {

    @Schema(description = "转出本金")
    @NotNull(message = "转出金额不能为空")
    @DecimalMin(value = "0.01", message = "转出金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;
}
