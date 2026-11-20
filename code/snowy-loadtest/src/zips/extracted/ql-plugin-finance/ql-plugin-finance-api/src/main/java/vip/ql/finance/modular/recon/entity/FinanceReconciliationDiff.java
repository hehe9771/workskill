/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 财务对账差异明细实体
 */
@Getter
@Setter
@TableName("finance_reconciliation_diff")
public class FinanceReconciliationDiff extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "日对账单ID")
    private Long dayId;

    @Schema(description = "差异类型")
    private String diffType;

    @Schema(description = "差异金额")
    private BigDecimal amount;

    @Schema(description = "差异原因")
    private String reason;

    @Schema(description = "处理人")
    private String handler;

    @Schema(description = "状态 PENDING/HANDLED")
    private String status;

    @Schema(description = "处理备注")
    private String remark;

	@TableField(exist = false)
	@Schema(description = "对账日期")
	private LocalDate reconDate;
}
