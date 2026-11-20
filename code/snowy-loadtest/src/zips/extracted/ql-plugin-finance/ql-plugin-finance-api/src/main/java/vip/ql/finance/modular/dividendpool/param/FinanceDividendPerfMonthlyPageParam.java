/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Dividend业绩Monthly分页查询参数
 */
@Getter
@Setter
public class FinanceDividendPerfMonthlyPageParam {

    private Integer current;
    private Integer size;

    @Schema(description = "统计月 YYYY-MM")
    private String periodMonth;

    @Schema(description = "shareholder/cofounder")
    private String poolType;

    private Long userId;
}
