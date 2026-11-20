/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员列表当前页抽奖汇总。
 */
@Getter
@Setter
public class MemberUserLotteryStatResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "已抽奖金额")
    private BigDecimal lotteryAmount;

    @Schema(description = "抽奖次数")
    private Integer lotteryCount;
}
