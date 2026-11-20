/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 团队成员闭包 keyset 分页参数。
 */
@Getter
@Setter
public class MemberTeamMembersParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "祖先用户ID")
    private Long userId;

    @Schema(description = "上一页最后 descendantId，首次不传或 0")
    private Long afterId;

    @Schema(description = "每页条数，默认 50，最大 200")
    private Integer limit;
}
