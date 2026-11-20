/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.risk.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 风控预警分页参数
 */
@Getter
@Setter
public class FinanceRiskAlertPageParam {

    @Schema(description = "来源类型")
    private String sourceType;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户ID或姓名")
    private String keyword;

    @Schema(description = "风险等级")
    private String level;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "规则编码")
    private String ruleCode;

    @Schema(description = "创建开始时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeStart;

    @Schema(description = "创建结束时间 yyyy-MM-dd HH:mm:ss")
    private String createTimeEnd;
}
