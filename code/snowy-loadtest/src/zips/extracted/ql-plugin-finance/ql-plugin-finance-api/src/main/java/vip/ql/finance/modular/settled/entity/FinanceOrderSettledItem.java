/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.settled.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;

/**
 * 订单结算供应商拆分明细实体
 */
@Getter
@Setter
@TableName("finance_order_settled_item")
public class FinanceOrderSettledItem extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "结算快照ID")
    private Long settledId;

    @Schema(description = "订单ID")
    private Long orderId;

    @Schema(description = "供应商ID")
    private Long supplierId;

    @Schema(description = "供应商应结金额")
    private BigDecimal amount;
}
