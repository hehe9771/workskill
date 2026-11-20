/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.points.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import vip.ql.marketing.modular.points.param.MarketingPointsSignRuleParam;

import java.util.List;

/**
 * 营销积分签到Status出参
 */
@Getter
@Setter
public class MarketingPointsSignStatusResult {

    @Schema(description = "是否开启")
    private Boolean enabled;

    @Schema(description = "今日是否已签")
    private Boolean signedToday;

    @Schema(description = "当前连续天数（今日已签则为今日值，否则为昨日连续）")
    private Integer consecutiveDays;

    @Schema(description = "今日可得/已得积分")
    private Integer todayPoints;

    @Schema(description = "明日预告积分（未签时按签到后连续天数算）")
    private Integer tomorrowPoints;

    @Schema(description = "周期天数")
    private Integer cycleDays;

    @Schema(description = "阶梯规则")
    private List<MarketingPointsSignRuleParam> rules;
}
