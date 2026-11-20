/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员余额异步转账入参
 */
@Getter
@Setter
public class MemberBalanceAsyncTransferParam {

    @Schema(description = "转出角色ID（扣角色可用余额）")
    @NotNull(message = "转出角色不能为空")
    private Long fromRoleId;

    @Schema(description = "转入用户ID（入用户余额）")
    @NotNull(message = "转入用户不能为空")
    private Long toUserId;

    @Schema(description = "转账金额")
    @NotNull(message = "转账金额不能为空")
    @DecimalMin(value = "0.01", message = "转账金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    private String clientRequestId;
}
