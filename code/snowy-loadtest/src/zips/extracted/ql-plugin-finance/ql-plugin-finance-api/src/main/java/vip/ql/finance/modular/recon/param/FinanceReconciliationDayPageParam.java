/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 日对账单分页参数
 */
@Getter
@Setter
public class FinanceReconciliationDayPageParam {

    @Schema(description = "状态")
    private String status;

    @Schema(description = "对账开始日期 yyyy-MM-dd")
    private String reconDateStart;

    @Schema(description = "对账结束日期 yyyy-MM-dd")
    private String reconDateEnd;
}
