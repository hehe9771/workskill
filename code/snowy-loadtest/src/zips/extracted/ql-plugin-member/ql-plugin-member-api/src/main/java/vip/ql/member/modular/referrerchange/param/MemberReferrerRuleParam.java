/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 推荐人规则
 */
@Getter
@Setter
public class MemberReferrerRuleParam {

    @NotNull(message = "请选择是否允许更改推荐人")
    @Schema(description = "是否允许更改推荐人")
    private Boolean allowChangeReferrer;
}
