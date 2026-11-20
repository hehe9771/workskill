/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Currency流水分页查询参数
 */
@Getter
@Setter
public class FinanceCurrencyFlowPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "货币编码")
    private String currencyCode;

    @Schema(description = "业务类型")
    private String bizType;

    @Schema(description = "交易状态")
    private String tradeStatus;
}
