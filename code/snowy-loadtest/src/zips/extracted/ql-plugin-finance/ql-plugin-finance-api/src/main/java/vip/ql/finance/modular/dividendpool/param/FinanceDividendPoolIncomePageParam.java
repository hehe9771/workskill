/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Dividend资金池收入分页查询参数
 */
@Getter
@Setter
public class FinanceDividendPoolIncomePageParam {

    @Schema(description = "统计月 YYYY-MM，空则返回全部分月")
    private String periodMonth;

    @Schema(description = "当前页")
    private Integer current;

    @Schema(description = "每页条数")
    private Integer size;
}
