/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.refundfund.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端退款金资料（余额 + 转余额/提现费率预览）
 */
@Getter
@Setter
public class MemberRefundFundProfileResult {

    @Schema(description = "当前退款金")
    private BigDecimal balance;

    @Schema(description = "转余额到账比例 0–100；RATE 时 = 100 − ratePercent")
    private BigDecimal conversionRatio;

    @Schema(description = "转余额手续费模式 RATE/FIXED")
    private String convertFeeMode;

    @Schema(description = "转余额固定手续费")
    private BigDecimal convertFixedFee;

    @Schema(description = "退款金转余额汇率")
    private BigDecimal exchangeRate;

    @Schema(description = "退款金转余额精度")
    private Integer exchangeScale;

    @Schema(description = "转余额最低转出金额")
    private BigDecimal convertMinAmount;

    @Schema(description = "转余额最多转出金额")
    private BigDecimal convertMaxAmount;

    @Schema(description = "退款金转充值金汇率")
    private BigDecimal rechargeExchangeRate;

    @Schema(description = "退款金转充值金精度")
    private Integer rechargeExchangeScale;

    @Schema(description = "转充值金最低转出金额")
    private BigDecimal rechargeConvertMinAmount;

    @Schema(description = "转充值金最多转出金额")
    private BigDecimal rechargeConvertMaxAmount;

    @Schema(description = "提现到账比例 0–100；RATE 时 = 100 − ratePercent")
    private BigDecimal withdrawConversionRatio;

    @Schema(description = "提现手续费模式 RATE/FIXED")
    private String withdrawFeeMode;

    @Schema(description = "提现固定手续费")
    private BigDecimal withdrawFixedFee;

    @Schema(description = "提现最低转出金额")
    private BigDecimal withdrawMinAmount;

    @Schema(description = "提现最多转出金额")
    private BigDecimal withdrawMaxAmount;
}
