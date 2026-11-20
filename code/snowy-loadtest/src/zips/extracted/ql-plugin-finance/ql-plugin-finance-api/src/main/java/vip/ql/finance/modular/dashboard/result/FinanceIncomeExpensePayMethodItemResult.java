/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 平台收入支付方式构成明细行
 */
@Getter
@Setter
public class FinanceIncomeExpensePayMethodItemResult {

    @Schema(description = "支付方式编码: WECHAT/ALIPAY/THIRD_PARTY/BANK/CASH")
    private String payMethod;

    @Schema(description = "支付方式名称")
    private String label;

    @Schema(description = "笔数")
    private Long count;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "是否计入现金收入")
    private Boolean cash;
}
