/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 红包全局规则
 */
@Getter
@Setter
public class FinanceRedPacketRulesResult {

    @Schema(description = "单次红包最低金额")
    private BigDecimal minAmount;

    @Schema(description = "单次红包最高金额")
    private BigDecimal maxAmount;

    @Schema(description = "每千元订单金额可抽次数")
    private Integer drawTimesPerThousand;

    @Schema(description = "红包有效期（天）")
    private Integer validDays;

    @Schema(description = "预算预警阈值（%使用率）")
    private Integer budgetWarningRate;

    @Schema(description = "抽奖时机：PAY_SUCCESS 支付成功，ORDER_RECEIVE 确认收货")
    private String lotteryTrigger;

    /** 以下字段为签到包兼容配置，不在财务红包规则页面展示。 */
    @Schema(description = "每日可签次数")
    private Integer dailySignLimit;

    @Schema(description = "新建商品默认余额比例%")
    private Integer defaultBalanceRatio;

    @Schema(description = "新建商品默认代金券比例%")
    private Integer defaultVoucherRatio;

    @Schema(description = "新建商品默认签到天数")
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
        @Schema(description = "倍率")
        private Double multiplier;
        @Schema(description = "权重")
        private Integer weight;
    }

    @Getter
    @Setter
    public static class DynamicRule {
        @Schema(description = "规则类型，如 MISS_CONSECUTIVE_DAYS")
        private String type;
        @Schema(description = "连续未签天数阈值")
        private Integer days;
        @Schema(description = "额外签到次数")
        private Integer extraSignTimes;
        @Schema(description = "是否启用")
        private Boolean enabled;
    }
}
