/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.fundpoolday.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 资金池分类日汇总实体
 */
@Getter
@Setter
@TableName("finance_fund_pool_day_stat")
public class FinanceFundPoolDayStat extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "统计日")
    private LocalDate statDate;

    @Schema(description = "池类型")
    private String poolType;

    @Schema(description = "INCOME/EXPENSE")
    private String flowType;

    @Schema(description = "分类名")
    private String category;

    @Schema(description = "金额")
    private BigDecimal amount;

    @Schema(description = "笔数")
    private Integer txnCount;
}
