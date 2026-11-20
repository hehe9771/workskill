/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.EqualsAndHashCode;

/**
 * 平台收入支付方式构成查询参数：date 单日优先（对账抽屉使用），
 * 否则按 periodType/startDate/endDate 解析区间（与收支汇总一致）。
 */
@Getter
@Setter
@EqualsAndHashCode(callSuper = true)
public class FinanceIncomeExpensePayMethodQueryParam extends FinanceIncomeExpenseQueryParam {

    @Schema(description = "单日统计日期 yyyy-MM-dd（优先于 periodType 区间）")
    private String date;
}
