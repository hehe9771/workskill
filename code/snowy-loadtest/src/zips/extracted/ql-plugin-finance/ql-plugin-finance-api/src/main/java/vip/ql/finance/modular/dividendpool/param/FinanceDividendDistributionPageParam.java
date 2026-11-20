/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dividendpool.param;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

/**
 * 财务DividendDistribution分页查询参数
 */
@Getter
@Setter
public class FinanceDividendDistributionPageParam {

    @Schema(description = "分红池ID")
    private Long poolId;

    @Schema(description = "统计月 YYYY-MM")
    private String periodMonth;

    @Schema(description = "批次号")
    private String batchNo;

    @Schema(description = "池类型 shareholder/cofounder")
    private String poolType;

    @Schema(description = "角色编码 shareholder/cofounder")
    private String beneficiaryCode;

    @Schema(description = "状态 pending/paid")
    private String status;

    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "开始时间")
    private String createTimeStart;

    @Schema(description = "结束时间")
    private String createTimeEnd;
}
