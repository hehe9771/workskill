/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.param;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员押金退还申请入参
 */
@Getter
@Setter
public class MemberDepositReturnApplyParam {
    @NotNull(message = "productId不能为空")
    private Long productId;
    @NotNull(message = "returnCount不能为空")
    @Min(value = 1, message = "returnCount至少为1")
    private Integer returnCount;
    private String remark;
}
