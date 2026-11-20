/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务风控AlertView
 */
@Getter
@Setter
public class FinanceRiskAlertView {

    @Schema(description = "ID")
    private Long id;

    @Schema(description = "用户")
    private String user;

    @Schema(description = "类型")
    private String type;

    @Schema(description = "时间")
    private String time;

    @Schema(description = "等级 high/medium/low")
    private String level;

    @Schema(description = "状态 pending/processing/resolved")
    private String status;
}
