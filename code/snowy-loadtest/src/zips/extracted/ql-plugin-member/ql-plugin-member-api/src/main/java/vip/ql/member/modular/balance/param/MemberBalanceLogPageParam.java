/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 余额流水分页参数
 */
@Getter
@Setter
public class MemberBalanceLogPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "场景")
    private String scene;

    @Schema(description = "订单ID或订单号")
    private String orderKeyword;

    @Schema(description = "起始时间")
    private String startTime;

    @Schema(description = "结束时间")
    private String endTime;

    @Schema(description = "当前页")
    private Long current;

    @Schema(description = "每页条数")
    private Long size;
}
