/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端充值金互转参数，转出用户由登录态绑定。
 */
@Getter
@Setter
public class MemberRechargeFundTransferParam {

    @Schema(description = "转入用户ID")
    @NotNull(message = "转入用户不能为空")
    private Long toUserId;

    @Schema(description = "转入用户手机号，须与用户编号为同一人")
    @NotBlank(message = "请输入用户的手机号码")
    @Size(max = 20, message = "手机号码格式不正确")
    private String toPhone;

    @Schema(description = "互转金额")
    @NotNull(message = "互转金额不能为空")
    @DecimalMin(value = "0.01", message = "互转金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;
}
