/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.paymethod.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * 收款支付方式明细
 */
@Getter
@Setter
public class PayMethodReceiptMethodItem {

    @Schema(description = "支付方式 code")
    private String payMethod;

    @Schema(description = "展示名称")
    private String label;

    @Schema(description = "rollup")
    private String rollup;

    @Schema(description = "订单收款金额")
    private BigDecimal orderAmount;

    @Schema(description = "订单笔数")
    private Long orderCount;

    @Schema(description = "线下收款金额")
    private BigDecimal offlineAmount;

    @Schema(description = "线下笔数")
    private Long offlineCount;

    @Schema(description = "合计金额")
    private BigDecimal totalAmount;

    @Schema(description = "合计笔数")
    private Long totalCount;
}
