/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端提现申请参数
 */
@Getter
@Setter
public class FinanceUserCashClientApplyParam {

    @Schema(description = "提现金额")
    @NotNull(message = "提现金额不能为空")
    @DecimalMin(value = "0.01", message = "提现金额必须大于0")
    private BigDecimal money;

    @Schema(description = "资产类型 BALANCE/REFUND_CREDIT，空则按余额提现")
    private String assetType;

    @Schema(description = "收款账户ID")
    private String payeeId;

    @Schema(description = "客户端幂等键，试算返回的 requestNo")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;

    @Schema(description = "服务端采集的客户端IP", accessMode = Schema.AccessMode.READ_ONLY)
    private String clientIp;

    @Schema(description = "服务端采集的设备标识", accessMode = Schema.AccessMode.READ_ONLY)
    private String deviceId;
}
