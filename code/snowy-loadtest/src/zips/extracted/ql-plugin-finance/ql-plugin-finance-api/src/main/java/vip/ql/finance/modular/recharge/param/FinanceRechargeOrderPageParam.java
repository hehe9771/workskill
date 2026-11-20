/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recharge.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 充值单分页参数
 */
@Getter
@Setter
public class FinanceRechargeOrderPageParam {

    @Schema(description = "充值单号")
    private String orderNo;

    @Schema(description = "用户ID，优先按用户编号匹配")
    private Long userId;

    @Schema(description = "用户昵称")
    private String userName;

    @Schema(description = "手机号码，精确匹配")
    private String phone;

    @Schema(description = "支付状态")
    private String payStatus;

    @Schema(description = "货币类型 BALANCE/RECHARGE_CREDIT/VOUCHER 等")
    private String assetType;
}
