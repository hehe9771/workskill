/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.voucher.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 抵扣券流水分页参数
 */
@Getter
@Setter
public class MemberVoucherLogPageParam {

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
}
