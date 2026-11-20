/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 结算记录分页参数
 */
@Getter
@Setter
public class FinanceOrderSettledPageParam {

    @Schema(description = "当前页码")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "买家用户编号（CID）或内部用户ID")
    private Long userId;

    @Schema(description = "结算状态 PENDING/SETTLED/REFUNDED")
    private String settleStatus;

    @Schema(description = "结算时间起（实际结算时间）")
    private Date settleTimeStart;

    @Schema(description = "结算时间止（实际结算时间）")
    private Date settleTimeEnd;
}
