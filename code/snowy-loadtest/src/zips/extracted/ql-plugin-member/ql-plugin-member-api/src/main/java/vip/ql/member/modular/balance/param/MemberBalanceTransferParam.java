/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 余额转账参数
 */
@Getter
@Setter
public class MemberBalanceTransferParam {

    @Schema(description = "客户端幂等键")
    @NotBlank(message = "clientRequestId不能为空")
    @Size(max = 64, message = "clientRequestId长度不能超过64")
    private String clientRequestId;

    @Schema(description = "转出用户ID（管理端必填，C端可省略）")
    private Long fromUserId;

    @Schema(description = "转入用户ID")
    @NotNull(message = "转入用户不能为空")
    private Long toUserId;

    @Schema(description = "转账金额")
    @NotNull(message = "转账金额不能为空")
    @DecimalMin(value = "0.01", message = "转账金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "服务端采集的客户端IP", accessMode = Schema.AccessMode.READ_ONLY)
    private String clientIp;

    @Schema(description = "服务端采集的设备标识", accessMode = Schema.AccessMode.READ_ONLY)
    private String deviceId;
}
