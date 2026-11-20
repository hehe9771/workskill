/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 财务DividendDistributionConfirm入参
 */
@Getter
@Setter
public class FinanceDividendDistributionConfirmParam {

    @NotEmpty(message = "请选择发放记录")
    @Schema(description = "发放记录ID列表")
    private List<Long> ids;
}
