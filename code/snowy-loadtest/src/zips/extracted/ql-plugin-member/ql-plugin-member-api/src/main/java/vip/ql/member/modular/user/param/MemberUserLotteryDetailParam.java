/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员抽奖明细参数
 */
@Getter
@Setter
public class MemberUserLotteryDetailParam {

    @NotNull(message = "id不能为空")
    @Schema(description = "签到包ID")
    private Long id;

    @NotNull(message = "userId不能为空")
    @Schema(description = "用户ID")
    private Long userId;
}
