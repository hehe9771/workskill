/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 分红池入账流水分页查询参数
 */
@Getter
@Setter
public class FinanceDividendPoolIncomeLedgerPageParam {

    @Schema(description = "池类型 shareholder/cofounder")
    private String poolType;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "状态 recorded")
    private String status;

    @Schema(description = "所属月份 YYYY-MM")
    private String periodMonth;

    @Schema(description = "开始时间")
    private String createTimeStart;

    @Schema(description = "结束时间")
    private String createTimeEnd;
}
