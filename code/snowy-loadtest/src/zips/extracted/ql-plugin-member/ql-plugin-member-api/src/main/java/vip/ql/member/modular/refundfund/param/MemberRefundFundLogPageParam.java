/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 退款金流水分页参数
 */
@Getter
@Setter
public class MemberRefundFundLogPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "流水方向 income/expense")
    private String flowType;

    @Schema(description = "起始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;
}
