/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 用户维度资金溯源结果
 */
@Getter
@Setter
public class FinanceTraceUserResult {

    @Schema(description = "用户ID（雪花ID）")
    private Long userId;

    @Schema(description = "用户编号（CID）")
    private Integer cid;

    @Schema(description = "昵称")
    private String userName;

    @Schema(description = "账号")
    private String account;

    @Schema(description = "身份标签")
    private String identity;

    @Schema(description = "当前余额")
    private BigDecimal balance;

    @Schema(description = "总收入")
    private BigDecimal totalIncome;

    @Schema(description = "总支出")
    private BigDecimal totalExpense;

    @Schema(description = "溯源事件列表")
    private List<FinanceTraceItemResult> items;
}
