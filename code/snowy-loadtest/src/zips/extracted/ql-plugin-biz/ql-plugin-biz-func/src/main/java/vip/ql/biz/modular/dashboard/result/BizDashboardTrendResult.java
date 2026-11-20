/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 经营驾驶舱趋势结果
 **/
@Getter
@Setter
public class BizDashboardTrendResult {

    @Schema(description = "横轴标签")
    private List<String> labels;

    @Schema(description = "订单数序列")
    private List<Long> orderCounts;

    @Schema(description = "新增会员序列")
    private List<Long> memberCounts;

    @Schema(description = "GMV 序列")
    private List<BigDecimal> gmvAmounts;

    @Schema(description = "首单体验订单数序列")
    private List<Long> firstOrderCounts;

    @Schema(description = "复购订单数序列")
    private List<Long> repurchaseCounts;

    @Schema(description = "活跃用户数控件（周期内下单去重用户数）")
    private List<Long> activeUserCounts;
}
