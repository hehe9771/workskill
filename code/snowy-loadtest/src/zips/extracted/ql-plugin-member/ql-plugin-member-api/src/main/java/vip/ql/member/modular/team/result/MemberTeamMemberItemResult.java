/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 闭包团队成员 keyset 单项。
 */
@Getter
@Setter
public class MemberTeamMemberItemResult {

    @Schema(description = "后代用户ID")
    private Long userId;

    @Schema(description = "相对祖先深度，1=直推")
    private Integer depth;
}
