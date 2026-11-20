/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 用户团队统计只读结果。
 */
@Getter
@Setter
public class MemberTeamStatResult {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "直推人数")
    private Integer directCount;

    @Schema(description = "伞下人数不含自己")
    private Integer teamCount;

    @Schema(description = "伞下业绩")
    private BigDecimal teamAmount;

    @Schema(description = "闭包状态 READY/REBUILDING")
    private String closureStatus;
}
