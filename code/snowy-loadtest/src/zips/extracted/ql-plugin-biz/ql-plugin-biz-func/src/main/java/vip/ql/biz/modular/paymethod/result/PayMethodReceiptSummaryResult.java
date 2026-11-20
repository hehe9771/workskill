/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 支付方式收款汇总
 */
@Getter
@Setter
public class PayMethodReceiptSummaryResult {

    @Schema(description = "收款合计")
    private BigDecimal totalAmount;

    @Schema(description = "笔数合计")
    private Long totalCount;

    @Schema(description = "按 rollup 汇总")
    private List<PayMethodReceiptRollupItem> rollupItems;

    @Schema(description = "按支付方式明细（含第三方下钻）")
    private List<PayMethodReceiptMethodItem> methodItems;

    @Schema(description = "统计开始时间")
    private String startTime;

    @Schema(description = "统计结束时间")
    private String endTime;
}
