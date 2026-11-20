/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 用户团队闭包（复合主键 ancestor_id + descendant_id，删除/插入用 Wrapper）
 */
@Getter
@Setter
@TableName("user_team_closure")
public class UserTeamClosure {

    @Schema(description = "祖先用户ID")
    private Long ancestorId;

    @Schema(description = "后代用户ID")
    private Long descendantId;

    @Schema(description = "深度 1直推 >1间推 无自反")
    private Integer depth;

    @Schema(description = "租户ID")
    private String tenantId;
}
