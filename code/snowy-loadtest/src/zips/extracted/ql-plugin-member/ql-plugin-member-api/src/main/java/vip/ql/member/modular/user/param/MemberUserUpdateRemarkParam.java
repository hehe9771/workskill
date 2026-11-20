/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户UpdateRemark入参
 */
@Getter
@Setter
public class MemberUserUpdateRemarkParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "备注")
    private String remark;
}
