/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 会员抽奖机会订单行
 */
@Getter
@Setter
public class MemberUserLotteryItemResult {

    @Schema(description = "签到包ID")
    private Long id;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单编号")
    private String orderNo;

    @Schema(description = "总抽奖次数")
    private Integer totalChance;

    @Schema(description = "已抽次数")
    private Integer usedChance;

    @Schema(description = "剩余次数")
    private Integer remainingChance;

    @Schema(description = "已发放金额")
    private BigDecimal grantedAmount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusLabel;

    @Schema(description = "创建时间（yyyy-MM-dd HH:mm:ss）")
    private String createTime;
}
