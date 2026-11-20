/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.result;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

/**
 * 平台提现规则
 */
@Getter
@Setter
public class FinancePlatformWithdrawRulesResult {

    public static final String FEE_INCLUDED = "INCLUDED";
    public static final String FEE_EXTRA = "EXTRA";
    public static final String DEFAULT_ARRIVAL_HINT = "预计1-3个工作日到账，具体以收款机构处理为准";
    public static final String DEFAULT_RESULT_HINT = "预计1-3个工作日到账，可在资金明细中查看进度";

    @Schema(description = "是否开启提现")
    private Boolean withdrawEnabled;

    @Schema(description = "允许提现的身份编码，来自提现规则")
    private List<String> allowedRoleCodes;

    @Schema(description = "手续费扣除方式 INCLUDED不另算 / EXTRA另算")
    private String feeMode;

    @Schema(description = "允许的提现方式")
    private List<String> withdrawMethods;

    @Schema(description = "支付宝打款方式：1手动打款，2审核通过自动转账")
    private Integer aliCashType;

    @Schema(description = "支付宝提现比例（%），空则沿用角色服务费率")
    private BigDecimal alipayRate;

    @Schema(description = "退款金提现费率（%），0表示不收")
    private BigDecimal refundServiceRate;

    @Schema(description = "现金收益提现费率（%），默认0，范围0-100，收费方式跟平台feeMode")
    private BigDecimal cashEarningsRate;

    @Schema(description = "单笔支付宝最高提现金额，0不限")
    private BigDecimal alipaySingleMax;

    @Schema(description = "单个用户每天支付宝最高提现金额，0不限")
    private BigDecimal alipayUserDailyMax;

    @Schema(description = "平台每天支付宝可提现额度，0不限")
    private BigDecimal alipayPlatformDailyMax;

    @Schema(description = "全局单笔最低提现金额，0表示只看角色最低额")
    private BigDecimal minAmount;

    @Schema(description = "提现金额整数倍（元），0或1不限制")
    private Integer amountMultiple;

    @Schema(description = "余额提现起提金额（元），仅余额提现。0 表示不限制")
    private BigDecimal balanceMinAmount;

    @Schema(description = "已停用。余额提现不再按倍数限制，保留字段只为兼容旧配置")
    private Integer balanceMultiple;

    @Schema(description = "余额提现单笔最高（元），仅余额提现。0 表示不限制")
    private BigDecimal balanceMaxAmount;

    @Schema(description = "余额每日最大提现额度（元），仅该用户当天的余额提现。0 表示不限制")
    private BigDecimal balanceUserDailyMax;

    @Schema(description = "是否开启佣金提现。关闭后角色佣金不能提现，不影响余额")
    private Boolean commissionWithdrawEnabled;

    @Schema(description = "佣金起提金额（元）。0 表示不另设，仍看全局最低额和角色表")
    private BigDecimal commissionMinAmount;

    @Schema(description = "佣金单笔最高（元）。0 表示不限制")
    private BigDecimal commissionMaxAmount;

    @Schema(description = "佣金手续费（%）。空则沿用角色服务费率")
    private BigDecimal commissionServiceRate;

    @Schema(description = "同一用户当天最多佣金提现次数。0 表示不限制")
    private Integer commissionUserDailyCount;

    @Schema(description = "同一用户当天佣金提现合计上限（元）。0 表示不限制")
    private BigDecimal commissionUserDailyMax;

    @Schema(description = "是否开启等级提现限制")
    private Boolean levelLimitEnabled;

    @Schema(description = "是否开启会员提现审批")
    private Boolean memberAuditEnabled;

    @Schema(description = "是否开启提现时间限制")
    private Boolean timeLimitEnabled;

    @Schema(description = "允许提现的星期，1周一至7周日")
    private List<Integer> weekdays;

    @Schema(description = "指定不提现日期")
    private List<DateRange> blackoutRanges;

    @Schema(description = "同一IP限制")
    private Boolean ipLimitEnabled;

    @Schema(description = "同一IP限制天数")
    private Integer ipLimitDays;

    @Schema(description = "同一收款账户限制")
    private Boolean payeeSuccessLimitEnabled;

    @Schema(description = "同一收款账户成功间隔天数")
    private Integer payeeSuccessDays;

    @Schema(description = "平台每日提现总额上限")
    private BigDecimal dailyTotalCap;

    @Schema(description = "允许提现时间窗口")
    private List<TimeWindow> timeWindows;

    @Schema(description = "时区")
    private String timezone;

    @Schema(description = "申请页到账提示，空白则用默认文案")
    private String arrivalHint;

    @Schema(description = "结果页到账提示，空白则用默认文案")
    private String resultHint;

    @Schema(description = "不可提现图片说明。关闭提现后，用户点击确认提现或提交提现申请时，在弹窗中展示这张图")
    private String closedNoticeImage;

    @Getter
    @Setter
    public static class TimeWindow {
        @Schema(description = "开始时间，HH:mm")
        private String start;
        @Schema(description = "结束时间，HH:mm")
        private String end;
    }

    @Getter
    @Setter
    public static class DateRange {
        @Schema(description = "开始日期，yyyy-MM-dd")
        private String start;
        @Schema(description = "结束日期，yyyy-MM-dd")
        private String end;
    }
}
