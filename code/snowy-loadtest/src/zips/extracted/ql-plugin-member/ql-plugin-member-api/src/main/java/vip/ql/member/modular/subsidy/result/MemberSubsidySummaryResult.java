/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.subsidy.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * C端补贴券汇总
 */
@Getter
@Setter
public class MemberSubsidySummaryResult {

    @Schema(description = "当前补贴券余额")
    private BigDecimal subsidyBalance;

    @Schema(description = "累计收入")
    private BigDecimal incomeTotal;

    @Schema(description = "累计支出（绝对值）")
    private BigDecimal expenseTotal;
}
