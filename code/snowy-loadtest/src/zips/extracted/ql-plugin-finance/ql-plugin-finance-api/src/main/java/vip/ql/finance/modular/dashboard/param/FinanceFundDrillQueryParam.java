/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务资金Drill查询参数
 */
@Getter
@Setter
public class FinanceFundDrillQueryParam {

    @Schema(description = "资金池类型")
    private String poolType;

    @Schema(description = "角色/身份编码")
    private String roleCode;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "用户ID关键词（人员列表筛选）")
    private String keyword;

    @Schema(description = "开始日期 yyyy-MM-dd")
    private String dateStart;

    @Schema(description = "结束日期 yyyy-MM-dd")
    private String dateEnd;

    @Schema(description = "业务类型筛选")
    private String bizType;
}
