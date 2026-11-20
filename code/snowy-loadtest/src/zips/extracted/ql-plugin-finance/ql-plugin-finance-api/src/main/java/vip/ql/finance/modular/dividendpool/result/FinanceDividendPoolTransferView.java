/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 财务Dividend资金池转赠View
 */
@Getter
@Setter
public class FinanceDividendPoolTransferView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "划拨单号")
    private String transferNo;

    @Schema(description = "所属月份")
    private String periodMonth;

    @Schema(description = "源池类型")
    private String fromPoolType;

    @Schema(description = "源池类型名称")
    private String fromPoolTypeName;

    @Schema(description = "目标池类型")
    private String toPoolType;

    @Schema(description = "目标池名称")
    private String toPoolName;

    @Schema(description = "划拨金额")
    private BigDecimal amount;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "操作人")
    private String operatorName;

    @Schema(description = "操作时间")
    private Date createTime;
}
