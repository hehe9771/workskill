/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.todo.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 财务待办实体
 */
@Getter
@Setter
@TableName("finance_todo")
public class FinanceTodo extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "租户ID")
    private String tenantId;

    @Schema(description = "来源类型 REVENUE_FAIL/RISK_ALERT/RECON_DIFF/CASH_PAY_FAIL")
    private String sourceType;

    @Schema(description = "来源业务ID")
    private Long sourceId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "状态 PENDING/DONE")
    private String status;
}
