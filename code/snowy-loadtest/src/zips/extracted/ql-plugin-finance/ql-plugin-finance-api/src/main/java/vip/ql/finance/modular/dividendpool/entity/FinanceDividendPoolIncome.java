/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 财务Dividend资金池收入
 */
@Getter
@Setter
@TableName("finance_dividend_pool_income")
public class FinanceDividendPoolIncome extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "池类型 shareholder/cofounder")
    private String poolType;

    @Schema(description = "关联分红池ID")
    private Long poolId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "订单号")
    private String orderNo;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "分红池商品组ID")
    private Long groupId;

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

    @Schema(description = "备注")
    private String remark;
}
