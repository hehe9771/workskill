/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.deposit.param;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员押金退还Audit入参
 */
@Getter
@Setter
public class MemberDepositReturnAuditParam {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotBlank(message = "auditStatus不能为空")
    private String auditStatus;
    private String auditRemark;
}
