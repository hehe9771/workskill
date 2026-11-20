/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.account.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 账户统计
 */
@Getter
@Setter
public class FinanceAccountSummaryResult {

    @Schema(description = "账户总数")
    private Long totalCount;

    @Schema(description = "正常账户")
    private Long activeCount;

    @Schema(description = "冻结账户")
    private Long frozenCount;

    @Schema(description = "欠款账户")
    private Long debtCount;
}
