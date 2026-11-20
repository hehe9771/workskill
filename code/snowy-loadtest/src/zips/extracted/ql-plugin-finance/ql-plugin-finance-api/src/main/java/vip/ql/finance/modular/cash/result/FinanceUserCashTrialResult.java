/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端提现试算结果。
 */
@Getter
@Setter
public class FinanceUserCashTrialResult {

    @Schema(description = "请求号，可作为申请时的客户端幂等键")
    private String requestNo;

    @Schema(description = "服务费")
    private BigDecimal serviceFee;

    @Schema(description = "实到金额")
    private BigDecimal actualMoney;

    @Schema(description = "实际扣款")
    private BigDecimal debitAmount;

    @Schema(description = "手续费模式 INCLUDED/EXTRA")
    private String feeMode;

    @Schema(description = "手续费率百分数")
    private BigDecimal feeRate;

    @Schema(description = "当前可用资产")
    private BigDecimal available;
}
