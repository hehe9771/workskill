/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

/**
 * 签到红包规则（从财务红包配置映射，避免 signin 依赖 finance 包）。
 */
@Getter
@Setter
public class SignInRules {

    @Schema(description = "每日可签次数")
    private Integer dailySignLimit;

    @Schema(description = "默认余额比例%")
    private Integer defaultBalanceRatio;

    @Schema(description = "默认代金券比例%")
    private Integer defaultVoucherRatio;

    @Schema(description = "默认签到天数")
    private Integer defaultSignTimes;

    @Schema(description = "最后一天是否补齐剩余")
    private Boolean lastDayPayoutRemain;

    @Schema(description = "抽奖档位")
    private List<LotteryTier> lotteryTiers;

    @Schema(description = "动态签到规则")
    private List<DynamicRule> dynamicRules;

    @Schema(description = "一键签到按钮文案")
    private String oneClickButtonText;

    @Schema(description = "一键是否用完当日剩余次数")
    private Boolean oneClickUseTodayRemaining;

    @Schema(description = "一键批量次数")
    private Integer oneClickBatchCount;

    @Schema(description = "会员是否开启一键")
    private Boolean oneClickMember;

    @Schema(description = "推广员是否开启一键")
    private Boolean oneClickPromoter;

    @Schema(description = "驿站是否开启一键")
    private Boolean oneClickStation;

    @Getter
    @Setter
    public static class LotteryTier {
        private Double multiplier;
        private Integer weight;
    }

    @Getter
    @Setter
    public static class DynamicRule {
        private String type;
        private Integer days;
        private Integer extraSignTimes;
        private Boolean enabled;
    }
}
