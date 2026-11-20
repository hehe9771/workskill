/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务Dividend资金池View
 */
@Getter
@Setter
public class FinanceDividendPoolView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "分红池编号")
    private String poolNo;

    @Schema(description = "分红池名称")
    private String poolName;

    @Schema(description = "池类型")
    private String poolType;

    @Schema(description = "池类型名称")
    private String poolTypeName;

    @Schema(description = "周期标签")
    private String periodLabel;

    @Schema(description = "池总额")
    private BigDecimal totalAmount;

    @Schema(description = "已分配")
    private BigDecimal distributedAmount;

    @Schema(description = "可用余额")
    private BigDecimal availableAmount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "创建时间")
    private Date createTime;
}
