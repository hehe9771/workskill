/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 会员抽奖机会订单分页参数
 */
@Getter
@Setter
public class MemberUserLotteryPageParam {

    @NotNull(message = "userId不能为空")
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;
}
