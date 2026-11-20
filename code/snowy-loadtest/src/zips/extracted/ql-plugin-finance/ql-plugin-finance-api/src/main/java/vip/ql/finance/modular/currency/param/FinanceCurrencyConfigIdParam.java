/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.param;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务Currency配置主键参数
 */
@Getter
@Setter
public class FinanceCurrencyConfigIdParam {
    @NotNull(message = "id不能为空")
    private Long id;
}
