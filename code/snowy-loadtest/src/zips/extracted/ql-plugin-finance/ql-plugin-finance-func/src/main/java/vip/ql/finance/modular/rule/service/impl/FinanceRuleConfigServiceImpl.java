/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.rule.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.cash.support.FinanceBalanceWithdrawAmount;
import vip.ql.finance.modular.cash.support.FinanceCommissionWithdrawRules;
import vip.ql.finance.modular.currency.support.CommissionRoleButtonSupport;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRevenueRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceOrderPayRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReconciliationRulesResult;
import vip.ql.finance.modular.rule.result.FinanceReportPushRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.finance.modular.rule.support.FinanceTransferFeeSupport;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 财务规则配置服务实现
 *
 * @author lyq
 */
@Service
public class FinanceRuleConfigServiceImpl implements FinanceRuleConfigService {

    private static final String MODE_AUTO = "WITHDRAW_AUTO_AUDIT";
    private static final String MODE_FIXED = "FIXED";
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final List<String> WITHDRAW_METHODS = List.of(
            "wechat", "alipay", "bank", "saomafu_bank", "kuaiqian", "zjzf", "qrcode");

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Override
    public FinanceRedPacketRulesResult getRedPacketRules() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue());
        return mergeRedPacketDefaults(json);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRedPacketRules(FinanceRedPacketRulesResult rules) {
        if (rules == null) {
            throw new CommonException("红包规则不能为空");
        }
        FinanceRedPacketRulesResult merged = mergeRedPacketDefaults(JSONUtil.parseObj(JSONUtil.toJsonStr(rules)));
        validateRedPacket(merged);
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue(),
                JSONUtil.parseObj(JSONUtil.toJsonStr(merged)));
    }

    @Override
    public FinanceRiskRulesResult getRiskRules() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RISK.getValue());
        return mergeRiskDefaults(json);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRiskRules(FinanceRiskRulesResult rules) {
        if (rules == null) {
            throw new CommonException("风控规则不能为空");
        }
        FinanceRiskRulesResult merged = mergeRiskDefaults(JSONUtil.parseObj(JSONUtil.toJsonStr(rules)));
        validateRisk(merged);
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.FINANCE_RISK.getValue(),
                JSONUtil.parseObj(JSONUtil.toJsonStr(merged)));
    }

    @Override
    public FinancePlatformWithdrawRulesResult getPlatformWithdrawRules() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue());
        return mergePlatformWithdrawDefaults(json);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void savePlatformWithdrawRules(FinancePlatformWithdrawRulesResult rules) {
        if (rules == null) {
            throw new CommonException("平台提现规则不能为空");
        }
        FinancePlatformWithdrawRulesResult merged = mergePlatformWithdrawDefaults(JSONUtil.parseObj(JSONUtil.toJsonStr(rules)));
        validatePlatformWithdraw(merged);
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue(),
                JSONUtil.parseObj(JSONUtil.toJsonStr(merged)));
    }

    @Override
    public FinanceRevenueRulesResult getRevenueRules() {
        return mergeRevenueDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_REVENUE_RULE.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRevenueRules(FinanceRevenueRulesResult rules) {
        FinanceRevenueRulesResult merged = mergeRevenueDefaults(toJson(rules, "佣金规则不能为空"));
        validateNonNegativeDays(merged.getShopOrderDays(), "商城订单");
        validateNonNegativeDays(merged.getDeliveryOrderDays(), "配送订单");
        validateNonNegativeDays(merged.getBusinessOrderDays(), "业务订单");
        validateNonNegativeDays(merged.getPromotionCommissionDays(), "推广佣金");
        validateNonNegativeDays(merged.getDeliveryFeeDays(), "配送费");
        saveJson(ShopConfigSettingKeyEnum.FINANCE_REVENUE_RULE, merged);
    }

    @Override
    public FinanceTransferLimitRulesResult getTransferLimitRules() {
        return mergeTransferDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_TRANSFER_LIMIT.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveTransferLimitRules(FinanceTransferLimitRulesResult rules) {
        FinanceTransferLimitRulesResult merged = mergeTransferDefaults(toJson(rules, "转账限额配置不能为空"));
        validatePositive(merged.getSingleLimit(), "单笔转账上限");
        validatePositive(merged.getDailyLimit(), "日累计上限");
        validatePositive(merged.getMonthlyLimit(), "月累计上限");
        if (merged.getDailyLimit().compareTo(merged.getSingleLimit()) < 0
                || merged.getMonthlyLimit().compareTo(merged.getDailyLimit()) < 0) {
            throw new CommonException("转账限额须满足单笔上限≤日累计上限≤月累计上限");
        }
        saveJson(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_LIMIT, merged);
    }

    @Override
    public FinanceTransferFeeRulesResult getTransferFeeRules() {
        return mergeTransferFeeDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveTransferFeeRules(FinanceTransferFeeRulesResult rules) {
        FinanceTransferFeeRulesResult merged = mergeTransferFeeDefaults(toJson(rules, "转账手续费规则不能为空"));
        FinanceTransferFeeSupport.validateForSave(merged.getCommissionToBalance());
        FinanceTransferFeeSupport.validateForSave(merged.getCommissionToSubsidy());
        FinanceTransferFeeSupport.validateForSave(merged.getBalanceTransfer());
        validateTransferLimits(merged.getRefundGoldToBalance());
        validateTransferLimits(merged.getRefundGoldToRecharge());
        FinanceTransferFeeSupport.validateForSave(merged.getRefundGoldWithdraw());
        if (merged.getRefundToBalanceRate() == null
                || merged.getRefundToBalanceRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("汇率必须大于0");
        }
        if (merged.getRefundToBalanceScale() == null
                || merged.getRefundToBalanceScale() < 0
                || merged.getRefundToBalanceScale() > 8) {
            throw new CommonException("兑换精度须在0–8之间");
        }
        if (merged.getRefundToRechargeRate() == null
                || merged.getRefundToRechargeRate().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("退款金转充值金汇率必须大于0");
        }
        if (merged.getRefundToRechargeScale() == null
                || merged.getRefundToRechargeScale() < 0
                || merged.getRefundToRechargeScale() > 8) {
            throw new CommonException("退款金转充值金兑换精度须在0–8之间");
        }
        saveJson(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE, merged);
    }

    @Override
    public FinanceRefundFundRulesResult getRefundFundRules() {
        return mergeRefundFundDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_REFUND_FUND.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveRefundFundRules(FinanceRefundFundRulesResult rules) {
        FinanceRefundFundRulesResult merged = mergeRefundFundDefaults(toJson(rules, "退款金去向配置不能为空"));
        validateRefundFundDest(merged.getAfterSaleNonBalanceDest());
        validateRefundFundDest(merged.getDepositDest());
        saveJson(ShopConfigSettingKeyEnum.FINANCE_REFUND_FUND, merged);
    }

    @Override
    public FinanceOrderPayRulesResult getOrderPayRules() {
        return mergeOrderPayDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_ORDER_PAY.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveOrderPayRules(FinanceOrderPayRulesResult rules) {
        FinanceOrderPayRulesResult merged = mergeOrderPayDefaults(toJson(rules, "订单支付配置不能为空"));
        if (merged.getMaxAmount() == null || merged.getMaxAmount().compareTo(new BigDecimal("0.01")) < 0) {
            throw new CommonException("立减上限不能小于0.01元");
        }
        saveJson(ShopConfigSettingKeyEnum.FINANCE_ORDER_PAY, merged);
    }

    @Override
    public FinanceReconciliationRulesResult getReconciliationRules() {
        return mergeReconciliationDefaults(shopConfigSettingService.getJson(
                ShopConfigSettingKeyEnum.FINANCE_RECONCILIATION_RULE.getValue()));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveReconciliationRules(FinanceReconciliationRulesResult rules) {
        FinanceReconciliationRulesResult merged = mergeReconciliationDefaults(toJson(rules, "自动对账配置不能为空"));
        parseWithdrawTime(merged.getRunTime(), "自动对账时间");
        if (merged.getWarningThreshold() == null || merged.getWarningThreshold().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("差异预警阈值不能小于0");
        }
        if (!List.of("ALWAYS", "ABNORMAL", "NONE").contains(merged.getNotificationMode())) {
            throw new CommonException("对账结果通知方式不正确");
        }
        saveJson(ShopConfigSettingKeyEnum.FINANCE_RECONCILIATION_RULE, merged);
    }

    @Override
    public FinanceReportPushRulesResult getReportPushRules() {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_REPORT_PUSH.getValue());
        FinanceReportPushRulesResult result = new FinanceReportPushRulesResult();
        JSONArray rows = json.getJSONArray("pushConfigs");
        if (ObjectUtil.isEmpty(rows)) {
            result.setPushConfigs(defaultReportPushConfigs());
        } else {
            result.setPushConfigs(JSONUtil.toList(rows, FinanceReportPushRulesResult.PushItem.class));
        }
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveReportPushRules(FinanceReportPushRulesResult rules) {
        if (rules == null || ObjectUtil.isEmpty(rules.getPushConfigs())) {
            throw new CommonException("报表推送配置不能为空");
        }
        saveJson(ShopConfigSettingKeyEnum.FINANCE_REPORT_PUSH, rules);
    }

    private List<FinanceReportPushRulesResult.PushItem> defaultReportPushConfigs() {
        List<FinanceReportPushRulesResult.PushItem> rows = new ArrayList<>();
        rows.add(reportPush("财务日报", "财务总监、财务专员A"));
        rows.add(reportPush("财务周报", "财务总监"));
        rows.add(reportPush("财务月报", "财务总监、CEO"));
        return rows;
    }

    private FinanceReportPushRulesResult.PushItem reportPush(String name, String recipients) {
        FinanceReportPushRulesResult.PushItem item = new FinanceReportPushRulesResult.PushItem();
        item.setName(name);
        item.setRecipients(recipients);
        item.setEnabled(true);
        return item;
    }

    private JSONObject toJson(Object rules, String emptyMessage) {
        if (rules == null) {
            throw new CommonException(emptyMessage);
        }
        return JSONUtil.parseObj(JSONUtil.toJsonStr(rules));
    }

    private void saveJson(ShopConfigSettingKeyEnum key, Object value) {
        shopConfigSettingService.setJson(key.getValue(), JSONUtil.parseObj(JSONUtil.toJsonStr(value)));
    }

    private void validateNonNegativeDays(Integer value, String label) {
        if (value == null || value < 0 || value > 365) {
            throw new CommonException("{}入账天数须在0至365天之间", label);
        }
    }

    private void validatePositive(BigDecimal value, String label) {
        if (value == null || value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("{}须大于0", label);
        }
    }

    private void validateTransferLimits(FinanceTransferFeeItemResult item) {
        FinanceTransferFeeItemResult safe = FinanceTransferFeeSupport.mergeItem(item);
        if (safe.getMinAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("最低转出金额不能小于0");
        }
        if (safe.getMaxAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("最多转出金额不能小于0");
        }
        if (safe.getMaxAmount().compareTo(BigDecimal.ZERO) > 0
                && safe.getMinAmount().compareTo(BigDecimal.ZERO) > 0
                && safe.getMaxAmount().compareTo(safe.getMinAmount()) < 0) {
            throw new CommonException("最多转出金额不能低于最低转出金额");
        }
    }

    private void validateRedPacket(FinanceRedPacketRulesResult rules) {
        if (rules.getMinAmount() == null || rules.getMinAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("单次红包最低金额须大于0");
        }
        if (rules.getMaxAmount() == null || rules.getMaxAmount().compareTo(rules.getMinAmount()) < 0) {
            throw new CommonException("单次红包最高金额不能小于最低金额");
        }
        if (rules.getDrawTimesPerThousand() == null || rules.getDrawTimesPerThousand() < 1) {
            throw new CommonException("每笔订单可抽次数至少为1次/千元");
        }
        if (rules.getValidDays() == null || rules.getValidDays() < 1) {
            throw new CommonException("红包有效期至少为1天");
        }
        if (rules.getBudgetWarningRate() == null || rules.getBudgetWarningRate() < 1
                || rules.getBudgetWarningRate() > 100) {
            throw new CommonException("预算预警阈值须在1%至100%之间");
        }
        if (!"PAY_SUCCESS".equals(rules.getLotteryTrigger())
                && !"ORDER_RECEIVE".equals(rules.getLotteryTrigger())) {
            throw new CommonException("抽奖时机只能是支付成功或确认收货");
        }
        if (rules.getDailySignLimit() == null || rules.getDailySignLimit() < 1) {
            throw new CommonException("每日可签次数至少为1");
        }
        int balance = ObjectUtil.defaultIfNull(rules.getDefaultBalanceRatio(), 0);
        int voucher = ObjectUtil.defaultIfNull(rules.getDefaultVoucherRatio(), 0);
        if (balance + voucher != 100) {
            throw new CommonException("默认余额%与代金券%之和须为100");
        }
        if (ObjectUtil.isEmpty(rules.getLotteryTiers())) {
            throw new CommonException("抽奖档位不能为空");
        }
        int weightSum = 0;
        for (FinanceRedPacketRulesResult.LotteryTier tier : rules.getLotteryTiers()) {
            if (tier.getMultiplier() == null || tier.getMultiplier() <= 0) {
                throw new CommonException("抽奖倍率须大于0");
            }
            if (tier.getWeight() == null || tier.getWeight() < 0) {
                throw new CommonException("抽奖权重不能为负");
            }
            weightSum += tier.getWeight();
        }
        if (weightSum <= 0) {
            throw new CommonException("抽奖权重总和须大于0");
        }
        if (ObjectUtil.isNotEmpty(rules.getDynamicRules())) {
            for (FinanceRedPacketRulesResult.DynamicRule rule : rules.getDynamicRules()) {
                if (rule == null || ObjectUtil.isEmpty(rule.getType())) {
                    throw new CommonException("动态签到规则类型不能为空");
                }
                if (rule.getDays() == null || rule.getDays() < 1) {
                    throw new CommonException("动态签到规则天数至少为1");
                }
                if (rule.getExtraSignTimes() == null || rule.getExtraSignTimes() < 1) {
                    throw new CommonException("动态签到额外次数至少为1");
                }
            }
        }
        if (rules.getOneClickBatchCount() == null || rules.getOneClickBatchCount() < 1) {
            throw new CommonException("一键批量次数至少为1");
        }
    }

    private void validateRisk(FinanceRiskRulesResult rules) {
        if (ObjectUtil.isEmpty(rules.getRules())) {
            throw new CommonException("风控规则不能为空");
        }
        for (FinanceRiskRulesResult.RuleItem item : rules.getRules()) {
            if (item == null || ObjectUtil.isEmpty(item.getRuleCode()) || ObjectUtil.isEmpty(item.getRuleName())) {
                throw new CommonException("风控规则编码和名称不能为空");
            }
            if (!List.of("high", "medium", "low").contains(item.getRiskLevel())) {
                throw new CommonException("预警等级仅支持高危、中危、低危");
            }
            if (!List.of("ALERT", "LIMIT_WITHDRAW", "FREEZE_ACCOUNT").contains(item.getAutoAction())) {
                throw new CommonException("自动处置类型不正确");
            }
            if (item.getPrimaryValue() == null || item.getPrimaryValue().compareTo(BigDecimal.ZERO) <= 0) {
                throw new CommonException("风控规则触发值须大于0");
            }
        }
        String mode = rules.getThresholdMode();
        if (!MODE_AUTO.equals(mode) && !MODE_FIXED.equals(mode)) {
            throw new CommonException("阈值模式仅支持 WITHDRAW_AUTO_AUDIT 或 FIXED");
        }
        if (MODE_FIXED.equals(mode) && (rules.getFixedThreshold() == null
                || rules.getFixedThreshold().compareTo(BigDecimal.ZERO) <= 0)) {
            throw new CommonException("FIXED 模式下固定阈值须大于0");
        }
        if (rules.getHighMultiple() == null || rules.getHighMultiple().compareTo(BigDecimal.ONE) < 0) {
            throw new CommonException("高风险倍数至少为1");
        }
    }

    private void validatePlatformWithdraw(FinancePlatformWithdrawRulesResult rules) {
        assertHintLength(rules.getArrivalHint(), "提现到账提示");
        assertHintLength(rules.getResultHint(), "结果页到账提示");
        if (rules.getClosedNoticeImage() != null && rules.getClosedNoticeImage().length() > 1000) {
            throw new CommonException("不可提现图片说明地址过长");
        }
        if (rules.getDailyTotalCap() == null || rules.getDailyTotalCap().compareTo(BigDecimal.ZERO) <= 0) {
            throw new CommonException("平台每日提现总额上限须大于0");
        }
        validateTimezone(rules.getTimezone());
        if (!FinancePlatformWithdrawRulesResult.FEE_INCLUDED.equals(rules.getFeeMode())
                && !FinancePlatformWithdrawRulesResult.FEE_EXTRA.equals(rules.getFeeMode())) {
            throw new CommonException("手续费扣除方式仅支持不另算或另算");
        }
        if (ObjectUtil.isEmpty(rules.getWithdrawMethods())) {
            throw new CommonException("至少选择一种提现方式");
        }
        if (rules.getAliCashType() == null || (rules.getAliCashType() != 1 && rules.getAliCashType() != 2)) {
            throw new CommonException("支付宝打款方式仅支持手动打款或审核通过自动转账");
        }
        for (String method : rules.getWithdrawMethods()) {
            if (!WITHDRAW_METHODS.contains(method)) {
                throw new CommonException("提现方式不正确");
            }
        }
        if (rules.getAlipayRate() != null
                && (rules.getAlipayRate().compareTo(BigDecimal.ZERO) < 0
                || rules.getAlipayRate().compareTo(new BigDecimal("100")) > 0)) {
            throw new CommonException("支付宝提现比例须在0–100之间");
        }
        if (rules.getRefundServiceRate() != null
                && (rules.getRefundServiceRate().compareTo(BigDecimal.ZERO) < 0
                || rules.getRefundServiceRate().compareTo(new BigDecimal("100")) > 0)) {
            throw new CommonException("退款金费率须在0–100之间");
        }
        assertNonNegative(rules.getAlipaySingleMax(), "单笔支付宝最高提现金额");
        assertNonNegative(rules.getAlipayUserDailyMax(), "单个用户每天支付宝最高提现金额");
        assertNonNegative(rules.getAlipayPlatformDailyMax(), "平台每天支付宝可提现额度");
        assertNonNegative(rules.getMinAmount(), "单笔最低提现金额");
        if (rules.getAmountMultiple() != null && rules.getAmountMultiple() < 0) {
            throw new CommonException("提现金额倍率不能为负数");
        }
        FinanceBalanceWithdrawAmount.assertConfig(rules);
        FinanceCommissionWithdrawRules.assertConfig(rules);
        if (rules.getIpLimitDays() != null && rules.getIpLimitDays() < 0) {
            throw new CommonException("同一IP限制天数不能为负数");
        }
        if (rules.getPayeeSuccessDays() != null && rules.getPayeeSuccessDays() < 0) {
            throw new CommonException("同一收款账户限制天数不能为负数");
        }
        if (ObjectUtil.isEmpty(rules.getWeekdays())) {
            throw new CommonException("至少选择一个提现星期");
        }
        for (Integer weekday : rules.getWeekdays()) {
            if (weekday == null || weekday < 1 || weekday > 7) {
                throw new CommonException("提现星期须为周一至周日");
            }
        }
        validateBlackoutRanges(rules.getBlackoutRanges());
        if (!Boolean.FALSE.equals(rules.getTimeLimitEnabled())) {
            validateTimeWindows(rules.getTimeWindows());
        }
    }

    private void assertHintLength(String value, String label) {
        if (value != null && value.length() > 500) {
            throw new CommonException("{}不能超过500字", label);
        }
    }

    private void assertNonNegative(BigDecimal value, String label) {
        if (value != null && value.compareTo(BigDecimal.ZERO) < 0) {
            throw new CommonException("{}不能为负数", label);
        }
    }

    private void validateBlackoutRanges(List<FinancePlatformWithdrawRulesResult.DateRange> ranges) {
        if (ObjectUtil.isEmpty(ranges)) {
            return;
        }
        for (FinancePlatformWithdrawRulesResult.DateRange range : ranges) {
            LocalDate start = parseWithdrawDate(range == null ? null : range.getStart(), "开始日期");
            LocalDate end = parseWithdrawDate(range == null ? null : range.getEnd(), "结束日期");
            if (start.isAfter(end)) {
                throw new CommonException("指定不提现日期开始须不晚于结束");
            }
        }
    }

    private void validateTimeWindows(List<FinancePlatformWithdrawRulesResult.TimeWindow> windows) {
        if (ObjectUtil.isEmpty(windows)) {
            throw new CommonException("平台提现时间窗口不能为空");
        }
        List<LocalTime[]> parsed = new ArrayList<>();
        for (FinancePlatformWithdrawRulesResult.TimeWindow window : windows) {
            LocalTime start = parseWithdrawTime(window == null ? null : window.getStart(), "开始时间");
            LocalTime end = parseWithdrawTime(window == null ? null : window.getEnd(), "结束时间");
            if (!start.isBefore(end)) {
                throw new CommonException("平台提现时间窗口开始时间须早于结束时间");
            }
            parsed.add(new LocalTime[] {start, end});
        }
        parsed.sort((left, right) -> left[0].compareTo(right[0]));
        for (int i = 1; i < parsed.size(); i++) {
            if (parsed.get(i)[0].isBefore(parsed.get(i - 1)[1])) {
                throw new CommonException("平台提现时间窗口不能重叠");
            }
        }
    }

    private LocalDate parseWithdrawDate(String value, String label) {
        if (ObjectUtil.isEmpty(value) || !value.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new CommonException("指定不提现日期{}格式须为yyyy-MM-dd", label);
        }
        try {
            return LocalDate.parse(value, DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new CommonException("指定不提现日期{}格式须为yyyy-MM-dd", label);
        }
    }

    private void validateTimezone(String timezone) {
        try {
            ZoneId.of(timezone);
        } catch (Exception e) {
            throw new CommonException("平台提现规则时区不正确");
        }
    }

    private LocalTime parseWithdrawTime(String value, String label) {
        if (ObjectUtil.isEmpty(value) || !value.matches("\\d{2}:\\d{2}")) {
            throw new CommonException("平台提现时间窗口{}格式须为HH:mm", label);
        }
        try {
            return LocalTime.parse(value, TIME_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new CommonException("平台提现时间窗口{}格式须为HH:mm", label);
        }
    }

    private FinanceRedPacketRulesResult mergeRedPacketDefaults(JSONObject json) {
        FinanceRedPacketRulesResult result = new FinanceRedPacketRulesResult();
        result.setMinAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("minAmount"), new BigDecimal("10")));
        result.setMaxAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("maxAmount"), new BigDecimal("288")));
        result.setDrawTimesPerThousand(json.getInt("drawTimesPerThousand", 1));
        result.setValidDays(json.getInt("validDays", 30));
        result.setBudgetWarningRate(json.getInt("budgetWarningRate", 80));
        result.setLotteryTrigger(StrUtil.blankToDefault(json.getStr("lotteryTrigger"), "PAY_SUCCESS"));
        result.setDailySignLimit(json.getInt("dailySignLimit", 1));
        result.setDefaultBalanceRatio(json.getInt("defaultBalanceRatio", 93));
        result.setDefaultVoucherRatio(json.getInt("defaultVoucherRatio", 7));
        result.setDefaultSignTimes(json.getInt("defaultSignTimes", 24));
        result.setLastDayPayoutRemain(json.getBool("lastDayPayoutRemain", true));
        JSONArray tiers = json.getJSONArray("lotteryTiers");
        if (ObjectUtil.isEmpty(tiers)) {
            result.setLotteryTiers(defaultLotteryTiers());
        } else {
            result.setLotteryTiers(JSONUtil.toList(tiers, FinanceRedPacketRulesResult.LotteryTier.class));
        }
        JSONArray dynamicRules = json.getJSONArray("dynamicRules");
        if (ObjectUtil.isEmpty(dynamicRules)) {
            result.setDynamicRules(defaultDynamicRules());
        } else {
            result.setDynamicRules(JSONUtil.toList(dynamicRules, FinanceRedPacketRulesResult.DynamicRule.class));
        }
        String button = json.getStr("oneClickButtonText");
        result.setOneClickButtonText(StrUtil.blankToDefault(button, "一键签到"));
        result.setOneClickUseTodayRemaining(json.getBool("oneClickUseTodayRemaining", true));
        result.setOneClickBatchCount(json.getInt("oneClickBatchCount", 1));
        result.setOneClickMember(json.getBool("oneClickMember", false));
        result.setOneClickPromoter(json.getBool("oneClickPromoter", false));
        result.setOneClickStation(json.getBool("oneClickStation", false));
        return result;
    }

    private FinanceRiskRulesResult mergeRiskDefaults(JSONObject json) {
        FinanceRiskRulesResult result = new FinanceRiskRulesResult();
        JSONArray ruleArray = json.getJSONArray("rules");
        result.setRules(ObjectUtil.isEmpty(ruleArray)
                ? defaultRiskRules()
                : JSONUtil.toList(ruleArray, FinanceRiskRulesResult.RuleItem.class));
        FinanceRiskRulesResult.RuleItem withdrawRule = result.getRules().stream()
                .filter(item -> "LARGE_WITHDRAW".equals(item.getRuleCode())).findFirst().orElse(null);
        result.setEnabled(json.getBool("enabled", true));
        result.setThresholdMode(json.getStr("thresholdMode", MODE_FIXED));
        result.setFixedThreshold(withdrawRule == null
                ? ObjectUtil.defaultIfNull(json.getBigDecimal("fixedThreshold"), new BigDecimal("50000"))
                : withdrawRule.getPrimaryValue());
        result.setHighMultiple(ObjectUtil.defaultIfNull(json.getBigDecimal("highMultiple"), new BigDecimal("2")));
        result.setTriggerOnApply(json.getBool("triggerOnApply", true));
        result.setTriggerOnAuditPass(json.getBool("triggerOnAuditPass", true));
        return result;
    }

    private List<FinanceRiskRulesResult.RuleItem> defaultRiskRules() {
        List<FinanceRiskRulesResult.RuleItem> list = new ArrayList<>();
        list.add(riskRule("LARGE_WITHDRAW", "大额提现预警", "SINGLE_WITHDRAW_AMOUNT",
                "50000", null, null, "high", "LIMIT_WITHDRAW", true));
        list.add(riskRule("FREQUENT_TRANSFER", "频繁转账预警", "TRANSFER_FREQUENCY",
                "50", "10", "5", "medium", "ALERT", true));
        list.add(riskRule("ABNORMAL_AMOUNT", "异常金额模式", "DAILY_WITHDRAW_HISTORY_MULTIPLE",
                "3", null, null, "high", "LIMIT_WITHDRAW", true));
        list.add(riskRule("SAME_IP_MULTI_ACCOUNT", "同IP多账户操作", "IP_ACCOUNT_COUNT",
                "24", "3", null, "high", "FREEZE_ACCOUNT", true));
        list.add(riskRule("BALANCE_SURGE", "账户余额突增", "DAILY_CREDIT_BALANCE_MULTIPLE",
                "5", null, null, "medium", "ALERT", true));
        list.add(riskRule("NEW_ACCOUNT_LARGE_OPERATION", "新账户大额操作", "NEW_ACCOUNT_OPERATION",
                "7", "20000", null, "medium", "ALERT", false));
        return list;
    }

    private FinanceRiskRulesResult.RuleItem riskRule(String code, String name, String conditionType,
                                                       String primary, String secondary, String tertiary,
                                                       String level, String action, boolean enabled) {
        FinanceRiskRulesResult.RuleItem item = new FinanceRiskRulesResult.RuleItem();
        item.setRuleCode(code);
        item.setRuleName(name);
        item.setConditionType(conditionType);
        item.setPrimaryValue(new BigDecimal(primary));
        item.setSecondaryValue(secondary == null ? null : new BigDecimal(secondary));
        item.setTertiaryValue(tertiary == null ? null : new BigDecimal(tertiary));
        item.setRiskLevel(level);
        item.setAutoAction(action);
        item.setEnabled(enabled);
        return item;
    }

    private FinancePlatformWithdrawRulesResult mergePlatformWithdrawDefaults(JSONObject json) {
        FinancePlatformWithdrawRulesResult result = new FinancePlatformWithdrawRulesResult();
        result.setWithdrawEnabled(resolveWithdrawEnabled(json));
        result.setFeeMode(json.getStr("feeMode", FinancePlatformWithdrawRulesResult.FEE_INCLUDED));
        result.setWithdrawMethods(readStringList(json, "withdrawMethods", List.of("wechat", "alipay", "bank")));
        result.setAliCashType(readAliCashType(json));
        result.setAlipayRate(json.containsKey("alipayRate") ? json.getBigDecimal("alipayRate") : null);
        result.setRefundServiceRate(ObjectUtil.defaultIfNull(
                json.getBigDecimal("refundServiceRate"), BigDecimal.ZERO));
        result.setAlipaySingleMax(ObjectUtil.defaultIfNull(json.getBigDecimal("alipaySingleMax"), BigDecimal.ZERO));
        result.setAlipayUserDailyMax(ObjectUtil.defaultIfNull(json.getBigDecimal("alipayUserDailyMax"), BigDecimal.ZERO));
        result.setAlipayPlatformDailyMax(ObjectUtil.defaultIfNull(json.getBigDecimal("alipayPlatformDailyMax"), BigDecimal.ZERO));
        result.setMinAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("minAmount"), BigDecimal.ZERO));
        result.setAmountMultiple(json.getInt("amountMultiple", 0));
        result.setBalanceMinAmount(ObjectUtil.defaultIfNull(
                json.getBigDecimal("balanceMinAmount"), FinanceBalanceWithdrawAmount.DEFAULT_MIN));
        result.setBalanceMultiple(json.getInt("balanceMultiple", FinanceBalanceWithdrawAmount.DEFAULT_MULTIPLE));
        result.setBalanceMaxAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("balanceMaxAmount"), BigDecimal.ZERO));
        result.setBalanceUserDailyMax(ObjectUtil.defaultIfNull(json.getBigDecimal("balanceUserDailyMax"), BigDecimal.ZERO));
        result.setCommissionWithdrawEnabled(json.getBool("commissionWithdrawEnabled", true));
        result.setCommissionMinAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("commissionMinAmount"), BigDecimal.ZERO));
        result.setCommissionMaxAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("commissionMaxAmount"), BigDecimal.ZERO));
        result.setCommissionServiceRate(json.containsKey("commissionServiceRate")
                ? json.getBigDecimal("commissionServiceRate") : null);
        result.setCommissionUserDailyCount(json.getInt("commissionUserDailyCount", 0));
        result.setCommissionUserDailyMax(ObjectUtil.defaultIfNull(
                json.getBigDecimal("commissionUserDailyMax"), BigDecimal.ZERO));
        result.setLevelLimitEnabled(json.getBool("levelLimitEnabled", true));
        result.setMemberAuditEnabled(json.getBool("memberAuditEnabled", true));
        result.setTimeLimitEnabled(json.getBool("timeLimitEnabled", true));
        result.setWeekdays(readWeekdays(json));
        result.setBlackoutRanges(readBlackoutRanges(json));
        result.setIpLimitEnabled(json.getBool("ipLimitEnabled", false));
        result.setIpLimitDays(json.getInt("ipLimitDays", 3));
        result.setPayeeSuccessLimitEnabled(json.getBool("payeeSuccessLimitEnabled", false));
        result.setPayeeSuccessDays(json.getInt("payeeSuccessDays", 3));
        result.setDailyTotalCap(ObjectUtil.defaultIfNull(json.getBigDecimal("dailyTotalCap"), new BigDecimal("1000000")));
        result.setTimezone(json.getStr("timezone", "Asia/Shanghai"));
        result.setTimeWindows(readTimeWindows(json, result.getTimeLimitEnabled()));
        result.setArrivalHint(readHint(json, "arrivalHint", FinancePlatformWithdrawRulesResult.DEFAULT_ARRIVAL_HINT));
        result.setResultHint(readHint(json, "resultHint", FinancePlatformWithdrawRulesResult.DEFAULT_RESULT_HINT));
        result.setClosedNoticeImage(StrUtil.trim(json.getStr("closedNoticeImage")));
        return result;
    }

    private String readHint(JSONObject json, String key, String defaultHint) {
        String value = StrUtil.trim(json.getStr(key));
        return StrUtil.isBlank(value) ? defaultHint : value;
    }

    private Boolean resolveWithdrawEnabled(JSONObject json) {
        if (json.containsKey("withdrawEnabled") && json.get("withdrawEnabled") != null) {
            return json.getBool("withdrawEnabled");
        }
        JSONObject store = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue());
        if (store == null || ObjectUtil.isEmpty(store.get("withdrawEnable"))) {
            return true;
        }
        String enabled = String.valueOf(store.get("withdrawEnable"));
        return !("0".equals(enabled) || "N".equalsIgnoreCase(enabled) || "false".equalsIgnoreCase(enabled));
    }

    /** 1 手动，2 审核通过自动转账。缺省或非法值按自动。 */
    private Integer readAliCashType(JSONObject json) {
        Integer aliCashType = json.getInt("aliCashType");
        if (aliCashType != null && (aliCashType == 1 || aliCashType == 2)) {
            return aliCashType;
        }
        return 2;
    }

    private List<String> readStringList(JSONObject json, String key, List<String> defaults) {
        if (!json.containsKey(key) || json.get(key) == null) {
            return new ArrayList<>(defaults);
        }
        JSONArray array = json.getJSONArray(key);
        if (ObjectUtil.isEmpty(array)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(array, String.class);
    }

    private List<Integer> readWeekdays(JSONObject json) {
        if (!json.containsKey("weekdays") || json.get("weekdays") == null) {
            return List.of(1, 2, 3, 4, 5, 6, 7);
        }
        JSONArray array = json.getJSONArray("weekdays");
        if (ObjectUtil.isEmpty(array)) {
            return new ArrayList<>();
        }
        Set<Integer> days = new LinkedHashSet<>();
        for (Object item : array) {
            days.add(Integer.valueOf(String.valueOf(item)));
        }
        return new ArrayList<>(days);
    }

    private List<FinancePlatformWithdrawRulesResult.DateRange> readBlackoutRanges(JSONObject json) {
        JSONArray ranges = json.getJSONArray("blackoutRanges");
        if (ObjectUtil.isEmpty(ranges)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(ranges, FinancePlatformWithdrawRulesResult.DateRange.class);
    }

    private List<FinancePlatformWithdrawRulesResult.TimeWindow> readTimeWindows(JSONObject json, Boolean timeLimitEnabled) {
        if (!json.containsKey("timeWindows") || json.get("timeWindows") == null) {
            return defaultPlatformWithdrawWindows();
        }
        JSONArray windows = json.getJSONArray("timeWindows");
        if (ObjectUtil.isEmpty(windows)) {
            return Boolean.FALSE.equals(timeLimitEnabled) ? new ArrayList<>() : new ArrayList<>();
        }
        return JSONUtil.toList(windows, FinancePlatformWithdrawRulesResult.TimeWindow.class);
    }

    private FinanceRevenueRulesResult mergeRevenueDefaults(JSONObject json) {
        FinanceRevenueRulesResult result = new FinanceRevenueRulesResult();
        result.setShopOrderDays(json.getInt("shopOrderDays", 7));
        result.setDeliveryOrderDays(json.getInt("deliveryOrderDays", 3));
        result.setBusinessOrderDays(json.getInt("businessOrderDays", 5));
        result.setPromotionCommissionDays(json.getInt("promotionCommissionDays", 7));
        result.setDeliveryFeeDays(json.getInt("deliveryFeeDays", 1));
        return result;
    }

    private FinanceTransferLimitRulesResult mergeTransferDefaults(JSONObject json) {
        FinanceTransferLimitRulesResult result = new FinanceTransferLimitRulesResult();
        result.setSingleLimit(ObjectUtil.defaultIfNull(json.getBigDecimal("singleLimit"), new BigDecimal("50000")));
        result.setDailyLimit(ObjectUtil.defaultIfNull(json.getBigDecimal("dailyLimit"), new BigDecimal("200000")));
        result.setMonthlyLimit(ObjectUtil.defaultIfNull(json.getBigDecimal("monthlyLimit"), new BigDecimal("2000000")));
        return result;
    }

    private FinanceTransferFeeRulesResult mergeTransferFeeDefaults(JSONObject json) {
        FinanceTransferFeeRulesResult result = new FinanceTransferFeeRulesResult();
        result.setCommissionToBalance(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "commissionToBalance")));
        result.setCommissionToSubsidy(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "commissionToSubsidy")));
        result.setBalanceTransfer(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "balanceTransfer")));
        result.setRefundGoldToBalance(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "refundGoldToBalance")));
        result.setRefundGoldToRecharge(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "refundGoldToRecharge")));
        result.setRefundGoldWithdraw(FinanceTransferFeeSupport.mergeItem(parseTransferFeeItem(json, "refundGoldWithdraw")));
        result.setRefundToBalanceRate(ObjectUtil.defaultIfNull(
                json.getBigDecimal("refundToBalanceRate"), BigDecimal.ONE));
        result.setRefundToBalanceScale(json.getInt("refundToBalanceScale", 2));
        result.setRefundToRechargeRate(ObjectUtil.defaultIfNull(
                json.getBigDecimal("refundToRechargeRate"), BigDecimal.ONE));
        result.setRefundToRechargeScale(json.getInt("refundToRechargeScale", 2));
        result.setGiftEnabled(json.getBool("giftEnabled", false));
        result.setRechargeCreditWithdrawEnabled(json.getBool("rechargeCreditWithdrawEnabled", false));
        result.setBalanceWithdrawEnabled(json.getBool("balanceWithdrawEnabled", true));
        result.setRechargeCreditTransferEnabled(json.getBool("rechargeCreditTransferEnabled", false));
        List<String> balanceRoles = readCommissionRoleCodes(json, "commissionToBalanceRoleCodes",
                json.getBool("commissionToBalanceEnabled", false));
        List<String> subsidyRoles = readCommissionRoleCodes(json, "commissionToSubsidyRoleCodes",
                json.getBool("commissionToSubsidyEnabled", false));
        result.setCommissionToBalanceRoleCodes(balanceRoles);
        result.setCommissionToSubsidyRoleCodes(subsidyRoles);
        result.setCommissionToBalanceEnabled(CommissionRoleButtonSupport.allows(balanceRoles, CommissionRoleButtonSupport.ORDINARY_MEMBER));
        result.setCommissionToSubsidyEnabled(CommissionRoleButtonSupport.allows(subsidyRoles, CommissionRoleButtonSupport.ORDINARY_MEMBER));
        result.setCommissionTransferToOthersEnabled(json.getBool("commissionTransferToOthersEnabled", false));
        JSONArray giftCodes = json.getJSONArray("giftRoleCodes");
        result.setGiftRoleCodes(ObjectUtil.isEmpty(giftCodes)
                ? new ArrayList<>()
                : JSONUtil.toList(giftCodes, String.class));
        return result;
    }

    /** 新名单优先。旧数据只有普通会员开关时，开着就当成只勾了 USER。 */
    private List<String> readCommissionRoleCodes(JSONObject json, String key, Boolean legacyEnabled) {
        if (json.containsKey(key) && json.get(key) != null) {
            JSONArray codes = json.getJSONArray(key);
            if (ObjectUtil.isEmpty(codes)) {
                return new ArrayList<>();
            }
            return JSONUtil.toList(codes, String.class);
        }
        if (Boolean.TRUE.equals(legacyEnabled)) {
            return new ArrayList<>(List.of(CommissionRoleButtonSupport.ORDINARY_MEMBER));
        }
        return new ArrayList<>();
    }

    private FinanceTransferFeeItemResult parseTransferFeeItem(JSONObject json, String key) {
        JSONObject itemJson = json.getJSONObject(key);
        if (itemJson == null) {
            return null;
        }
        return JSONUtil.toBean(itemJson, FinanceTransferFeeItemResult.class);
    }

    private FinanceRefundFundRulesResult mergeRefundFundDefaults(JSONObject json) {
        FinanceRefundFundRulesResult result = new FinanceRefundFundRulesResult();
        result.setAfterSaleNonBalanceDest(json.getStr("afterSaleNonBalanceDest",
                FinanceRefundFundRulesResult.REFUND_CREDIT));
        result.setDepositDest(json.getStr("depositDest", FinanceRefundFundRulesResult.REFUND_CREDIT));
        result.setCashOnlyRefundGold(Boolean.TRUE.equals(json.getBool("cashOnlyRefundGold")));
        return result;
    }

    private FinanceOrderPayRulesResult mergeOrderPayDefaults(JSONObject json) {
        FinanceOrderPayRulesResult result = new FinanceOrderPayRulesResult();
        result.setEnabled(Boolean.TRUE.equals(json.getBool("enabled")));
        result.setMaxAmount(ObjectUtil.defaultIfNull(json.getBigDecimal("maxAmount"), new BigDecimal("0.10")));
        return result;
    }

    private void validateRefundFundDest(String dest) {
        if (!FinanceRefundFundRulesResult.BALANCE.equals(dest)
                && !FinanceRefundFundRulesResult.REFUND_CREDIT.equals(dest)) {
            throw new CommonException("退款金去向只能是余额或退款金");
        }
    }

    private FinanceReconciliationRulesResult mergeReconciliationDefaults(JSONObject json) {
        FinanceReconciliationRulesResult result = new FinanceReconciliationRulesResult();
        result.setRunTime(json.getStr("runTime", "23:59"));
        result.setWarningThreshold(ObjectUtil.defaultIfNull(json.getBigDecimal("warningThreshold"), new BigDecimal("0.01")));
        result.setNotificationMode(json.getStr("notificationMode", "ABNORMAL"));
        return result;
    }

    private List<FinanceRedPacketRulesResult.LotteryTier> defaultLotteryTiers() {
        List<FinanceRedPacketRulesResult.LotteryTier> list = new ArrayList<>();
        list.add(tier(0.3, 10));
        list.add(tier(0.5, 25));
        list.add(tier(1.0, 40));
        list.add(tier(1.5, 15));
        list.add(tier(2.0, 8));
        list.add(tier(3.0, 2));
        return list;
    }

    private List<FinanceRedPacketRulesResult.DynamicRule> defaultDynamicRules() {
        FinanceRedPacketRulesResult.DynamicRule rule = new FinanceRedPacketRulesResult.DynamicRule();
        rule.setType("MISS_CONSECUTIVE_DAYS");
        rule.setDays(3);
        rule.setExtraSignTimes(1);
        rule.setEnabled(true);
        return List.of(rule);
    }

    private FinanceRedPacketRulesResult.LotteryTier tier(double multiplier, int weight) {
        FinanceRedPacketRulesResult.LotteryTier t = new FinanceRedPacketRulesResult.LotteryTier();
        t.setMultiplier(multiplier);
        t.setWeight(weight);
        return t;
    }

    private List<FinancePlatformWithdrawRulesResult.TimeWindow> defaultPlatformWithdrawWindows() {
        FinancePlatformWithdrawRulesResult.TimeWindow window = new FinancePlatformWithdrawRulesResult.TimeWindow();
        window.setStart("08:00");
        window.setEnd("23:59");
        return List.of(window);
    }
}
