/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * B端管理员代充参数
 */
@Getter
@Setter
public class FinanceRechargeAdminCreateParam {

    @Schema(description = "用户ID")
    @NotNull(message = "用户不能为空")
    private Long userId;

    @Schema(description = "充值金额")
    @NotNull(message = "充值金额不能为空")
    @DecimalMin(value = "0.01", message = "充值金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "资产类型 BALANCE/POINTS/VOUCHER/SUBSIDY/REFUND_CREDIT/RECHARGE_CREDIT，缺省余额")
    private String assetType;

    @Schema(description = "方向 INCREASE/DECREASE，缺省增加")
    private String direction;

    @Schema(description = "支付方式 PAY_METHOD，仅增加时填写")
    private String payMethod;

    @Schema(description = "备注")
    private String remark;
}
