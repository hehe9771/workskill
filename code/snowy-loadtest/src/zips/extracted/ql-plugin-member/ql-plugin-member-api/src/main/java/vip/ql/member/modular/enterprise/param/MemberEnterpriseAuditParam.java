/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.enterprise.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员企业Audit入参
 */
@Getter
@Setter
public class MemberEnterpriseAuditParam {

    @NotNull(message = "userId不能为空")
    private Long userId;
    private String rejectReason;
}
