/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 分红池入账流水
 */
@Getter
@Setter
public class FinanceDividendPoolIncomeLedgerView {

    @Schema(description = "主键")
    private Long id;

    @Schema(description = "池类型")
    private String poolType;

    @Schema(description = "池类型名称")
    private String poolTypeName;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "每件计提金额")
    private BigDecimal perUnitAmount;

    @Schema(description = "本单入池金额")
    private BigDecimal incomeAmount;

    @Schema(description = "参与分配人数")
    private Integer beneficiaryCount;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "状态名称")
    private String statusName;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "入账时间")
    private Date createTime;
}
