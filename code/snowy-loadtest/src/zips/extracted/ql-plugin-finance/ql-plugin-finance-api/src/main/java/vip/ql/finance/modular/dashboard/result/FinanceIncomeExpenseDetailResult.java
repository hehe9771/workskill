/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 财务收入支出详情出参
 */
@Getter
@Setter
public class FinanceIncomeExpenseDetailResult {

    @Schema(description = "业务时间 yyyy-MM-dd HH:mm:ss")
    private String bizTime;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "来源单号")
    private String orderNo;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "收款户名，佣金提现使用")
    private String accountName;
}
