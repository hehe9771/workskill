/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 红包签到包分页参数
 */
@Getter
@Setter
public class FinanceRedPacketOrderPageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "用户身份")
    private String roleCode;

    @Schema(description = "开始日期")
    private String startDate;

    @Schema(description = "结束日期")
    private String endDate;
}
