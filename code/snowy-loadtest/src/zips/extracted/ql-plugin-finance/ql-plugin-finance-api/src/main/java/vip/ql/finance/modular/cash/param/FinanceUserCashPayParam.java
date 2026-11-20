/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 提现打款参数
 */
@Getter
@Setter
public class FinanceUserCashPayParam {

    @Schema(description = "主键")
    @NotNull(message = "id不能为空")
    private Long id;

    @Schema(description = "打款通道")
    private String payChannel;

    @Schema(description = "打款通道单号")
    private String payChannelNo;

    @Schema(description = "服务费流水号")
    private String serviceFeeFlowNo;
}
