/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.revenue.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 入账明细分页参数
 */
@Getter
@Setter
public class FinanceRevenuePageParam {

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "角色编码")
    private String roleCode;

    @Schema(description = "结算状态 PENDING/SETTLED/FAILED")
    private String settleStatus;

    @Schema(description = "省份")
    private String regionProvince;

    @Schema(description = "城市")
    private String regionCity;

    @Schema(description = "区县")
    private String regionDistrict;

    @Schema(description = "开始时间")
    private String createTimeStart;

    @Schema(description = "结束时间")
    private String createTimeEnd;
}
