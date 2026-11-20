/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.currency.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务CurrencyAssetOption出参
 */
@Getter
@Setter
public class FinanceCurrencyAssetOptionResult {

    @Schema(description = "资产货币编码")
    private String value;

    @Schema(description = "资产货币名称")
    private String label;
}
