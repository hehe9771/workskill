/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 推荐人变更审核
 */
@Getter
@Setter
public class MemberReferrerChangeAuditParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "申请ID")
    private Long id;

    @Schema(description = "驳回原因")
    private String rejectReason;
}
