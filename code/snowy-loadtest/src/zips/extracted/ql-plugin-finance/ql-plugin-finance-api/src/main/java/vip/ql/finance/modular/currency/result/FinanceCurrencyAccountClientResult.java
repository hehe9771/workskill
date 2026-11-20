/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;

import java.math.BigDecimal;

/**
 * C端货币账户结果。
 */
@Getter
@Setter
public class FinanceCurrencyAccountClientResult {

    @Schema(description = "主键")
    private Long id;
    @Schema(description = "货币编码")
    private String currencyCode;
    @Schema(description = "可用余额")
    private BigDecimal balance;
    @Schema(description = "冻结余额")
    private BigDecimal frozenBalance;
    @Schema(description = "状态")
    private String status;

    public static FinanceCurrencyAccountClientResult from(FinanceUserCurrencyAccount source) {
        FinanceCurrencyAccountClientResult result = new FinanceCurrencyAccountClientResult();
        result.setId(source.getId());
        result.setCurrencyCode(source.getCurrencyCode());
        result.setBalance(source.getBalance());
        result.setFrozenBalance(source.getFrozenBalance());
        result.setStatus(source.getStatus());
        return result;
    }
}
