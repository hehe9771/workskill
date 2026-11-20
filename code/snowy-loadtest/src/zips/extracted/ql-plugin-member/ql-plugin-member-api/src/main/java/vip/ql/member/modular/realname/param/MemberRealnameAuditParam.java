/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员实名Audit入参
 */
@Getter
@Setter
public class MemberRealnameAuditParam {

    @Schema(description = "用户id")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "驳回原因")
    private String rejectReason;
}
