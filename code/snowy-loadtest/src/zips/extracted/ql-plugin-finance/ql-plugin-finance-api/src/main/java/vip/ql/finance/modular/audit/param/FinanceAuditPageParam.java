/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.audit.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务审计分页参数
 */
@Getter
@Setter
public class FinanceAuditPageParam {

    @Schema(description = "操作类型关键词")
    private String opType;

    @Schema(description = "操作人")
    private String opUser;

    @Schema(description = "执行状态 SUCCESS/FAIL")
    private String exeStatus;

    @Schema(description = "开始时间")
    private String opTimeStart;

    @Schema(description = "结束时间")
    private String opTimeEnd;
}
