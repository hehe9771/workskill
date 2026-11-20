/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Dividend资金池转赠分页查询参数
 */
@Getter
@Setter
public class FinanceDividendPoolTransferPageParam {

    @Schema(description = "源池类型")
    private String fromPoolType;

    @Schema(description = "所属月份 YYYY-MM")
    private String periodMonth;

    @Schema(description = "划拨单号")
    private String transferNo;

    @Schema(description = "开始时间")
    private String createTimeStart;

    @Schema(description = "结束时间")
    private String createTimeEnd;
}
