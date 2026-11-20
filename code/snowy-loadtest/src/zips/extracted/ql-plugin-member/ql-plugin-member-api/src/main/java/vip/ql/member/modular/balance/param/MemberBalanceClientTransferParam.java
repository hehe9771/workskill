/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端余额转账参数，转出用户由登录态绑定。
 */
@Getter
@Setter
public class MemberBalanceClientTransferParam {

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;

    @Schema(description = "转入用户ID")
    @NotNull(message = "转入用户不能为空")
    private Long toUserId;

    @Schema(description = "转账金额")
    @NotNull(message = "转账金额不能为空")
    @DecimalMin(value = "0.01", message = "转账金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    public MemberBalanceTransferParam toTransferParam() {
        MemberBalanceTransferParam result = new MemberBalanceTransferParam();
        result.setClientRequestId(clientRequestId);
        result.setToUserId(toUserId);
        result.setAmount(amount);
        result.setRemark(remark);
        return result;
    }
}
