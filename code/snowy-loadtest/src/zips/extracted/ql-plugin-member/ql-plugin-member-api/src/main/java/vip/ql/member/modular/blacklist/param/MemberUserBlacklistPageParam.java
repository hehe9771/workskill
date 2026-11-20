/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户黑名单分页查询参数
 */
@Getter
@Setter
public class MemberUserBlacklistPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "用户ID")
    private Long userId;
}
