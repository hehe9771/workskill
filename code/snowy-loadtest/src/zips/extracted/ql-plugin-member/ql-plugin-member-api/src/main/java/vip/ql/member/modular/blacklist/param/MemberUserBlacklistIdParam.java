/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.blacklist.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员用户黑名单主键参数
 */
@Getter
@Setter
public class MemberUserBlacklistIdParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "主键")
    private Long id;
}
