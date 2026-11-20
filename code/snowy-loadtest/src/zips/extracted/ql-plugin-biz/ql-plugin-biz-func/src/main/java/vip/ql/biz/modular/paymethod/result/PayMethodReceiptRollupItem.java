/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 收款 rollup 汇总项
 */
@Getter
@Setter
public class PayMethodReceiptRollupItem {

    @Schema(description = "rollup 键")
    private String rollup;

    @Schema(description = "展示名称")
    private String label;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "笔数")
    private Long count;

    @Schema(description = "占比")
    private BigDecimal ratio;
}
