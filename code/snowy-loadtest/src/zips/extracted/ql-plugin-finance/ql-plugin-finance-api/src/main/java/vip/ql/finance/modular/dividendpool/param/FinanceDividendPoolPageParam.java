/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Dividend资金池分页查询参数
 */
@Getter
@Setter
public class FinanceDividendPoolPageParam {

    @Schema(description = "池类型 shareholder/cofounder")
    private String poolType;

    @Schema(description = "状态 open/closed")
    private String status;
}
