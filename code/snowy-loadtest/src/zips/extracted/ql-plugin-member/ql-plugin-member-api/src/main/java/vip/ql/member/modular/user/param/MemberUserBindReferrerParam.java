/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户Bind推荐人入参
 */
@Getter
@Setter
public class MemberUserBindReferrerParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "会员用户ID")
    private Long userId;

    @NotNull(message = "parentUserId不能为空")
    @Schema(description = "推荐人用户ID")
    private Long parentUserId;
}
