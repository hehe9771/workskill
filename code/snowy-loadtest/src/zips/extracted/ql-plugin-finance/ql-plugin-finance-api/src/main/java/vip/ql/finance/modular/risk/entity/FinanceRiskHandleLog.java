/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.common.pojo.CommonEntity;

/**
 * 财务风控处理日志实体
 */
@Getter
@Setter
@TableName("finance_risk_handle_log")
public class FinanceRiskHandleLog extends CommonEntity {

    @TableId
    @Schema(description = "主键")
    private Long id;

    @Schema(description = "预警ID")
    private Long alertId;

    @Schema(description = "操作 HANDLE/IGNORE")
    private String action;

    @Schema(description = "处理人")
    private String handler;

    @Schema(description = "备注")
    private String remark;
}
