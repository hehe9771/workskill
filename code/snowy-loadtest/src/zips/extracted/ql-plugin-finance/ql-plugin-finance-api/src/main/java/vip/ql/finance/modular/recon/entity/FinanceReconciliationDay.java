/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.recon.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 财务日对账单实体
 */
@Getter
@Setter
@TableName("finance_reconciliation_day")
public class FinanceReconciliationDay extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "对账日期")
    private LocalDate reconDate;

    @Schema(description = "今日平台收入（当日四源收入合计）")
    private BigDecimal sysBalance;

    @Schema(description = "当日现金类收入合计（银行对账基准）")
    private BigDecimal cashIncome;

    @Schema(description = "收款方式明细快照（JSON，生成/完成对账时固化）")
    private String payMethodDetail;

    @Schema(description = "银行当日入账合计")
    private BigDecimal accountBalance;

    @Schema(description = "差异金额")
    private BigDecimal diffAmount;

    @Schema(description = "状态 PENDING/BALANCED/DIFF")
    private String status;
}
