/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.fundpoolday.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务资金资金池日统计Run入参
 */
@Getter
@Setter
public class FinanceFundPoolDayStatRunParam {

    @Schema(description = "单日 yyyy-MM-dd；与 from/to 二选一")
    private String statDate;

    @Schema(description = "回填起")
    private String fromDate;

    @Schema(description = "回填止")
    private String toDate;
}
