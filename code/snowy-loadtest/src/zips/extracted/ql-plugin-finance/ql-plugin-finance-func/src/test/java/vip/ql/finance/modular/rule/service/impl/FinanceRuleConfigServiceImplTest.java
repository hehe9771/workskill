package vip.ql.finance.modular.rule.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.rule.result.FinanceOrderPayRulesResult;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRedPacketRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRefundFundRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class FinanceRuleConfigServiceImplTest {

    private ShopConfigSettingService shopConfigSettingService;
    private FinanceRuleConfigServiceImpl service;

    @BeforeEach
    void setUp() {
        shopConfigSettingService = mock(ShopConfigSettingService.class);
        service = new FinanceRuleConfigServiceImpl();
        ReflectionTestUtils.setField(service, "shopConfigSettingService", shopConfigSettingService);
    }

    @Test
    void getPlatformWithdrawRulesUsesDefaultsWhenConfigIsEmpty() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinancePlatformWithdrawRulesResult result = service.getPlatformWithdrawRules();

        assertEquals(0, new BigDecimal("1000000").compareTo(result.getDailyTotalCap()));
        assertEquals("Asia/Shanghai", result.getTimezone());
        assertEquals(1, result.getTimeWindows().size());
        assertEquals("08:00", result.getTimeWindows().get(0).getStart());
        assertEquals("23:59", result.getTimeWindows().get(0).getEnd());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_INCLUDED, result.getFeeMode());
        assertEquals(List.of("wechat", "alipay", "bank"), result.getWithdrawMethods());
        assertEquals(2, result.getAliCashType());
        assertTrue(result.getLevelLimitEnabled());
        assertTrue(result.getMemberAuditEnabled());
        assertTrue(result.getTimeLimitEnabled());
        assertFalse(result.getIpLimitEnabled());
        assertFalse(result.getPayeeSuccessLimitEnabled());
        assertEquals(List.of(1, 2, 3, 4, 5, 6, 7), result.getWeekdays());
        assertNull(result.getAlipayRate());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRefundServiceRate()));
        assertTrue(result.getWithdrawEnabled());
        assertEquals(FinancePlatformWithdrawRulesResult.DEFAULT_ARRIVAL_HINT, result.getArrivalHint());
        assertEquals(FinancePlatformWithdrawRulesResult.DEFAULT_RESULT_HINT, result.getResultHint());
        assertEquals(0, new BigDecimal("30").compareTo(result.getBalanceMinAmount()));
        assertEquals(1, result.getBalanceMultiple());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceMaxAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceUserDailyMax()));
        assertTrue(result.getCommissionWithdrawEnabled());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionMinAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionMaxAmount()));
        assertNull(result.getCommissionServiceRate());
        assertEquals(0, result.getCommissionUserDailyCount());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionUserDailyMax()));
    }

    @Test
    void savePlatformWithdrawRulesPersistsAndReadsArrivalHint() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setArrivalHint("  预计当天到账\n节假日顺延  ");
        rules.setResultHint(" 已提交，请留意资金明细 ");

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals("预计当天到账\n节假日顺延", jsonCaptor.getValue().getStr("arrivalHint"));
        assertEquals("已提交，请留意资金明细", jsonCaptor.getValue().getStr("resultHint"));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()))
                .thenReturn(jsonCaptor.getValue());
        assertEquals("预计当天到账\n节假日顺延", service.getPlatformWithdrawRules().getArrivalHint());
        assertEquals("已提交，请留意资金明细", service.getPlatformWithdrawRules().getResultHint());
    }

    @Test
    void savePlatformWithdrawRulesPersistsClosedNoticeImage() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setClosedNoticeImage("  https://cdn.example.com/withdraw-closed.png  ");

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals("https://cdn.example.com/withdraw-closed.png", jsonCaptor.getValue().getStr("closedNoticeImage"));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()))
                .thenReturn(jsonCaptor.getValue());
        assertEquals("https://cdn.example.com/withdraw-closed.png",
                service.getPlatformWithdrawRules().getClosedNoticeImage());
    }

    @Test
    void blankArrivalHintUsesDefault() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setArrivalHint(" \n\t ");
        rules.setResultHint(" ");

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals(FinancePlatformWithdrawRulesResult.DEFAULT_ARRIVAL_HINT,
                jsonCaptor.getValue().getStr("arrivalHint"));
        assertEquals(FinancePlatformWithdrawRulesResult.DEFAULT_RESULT_HINT,
                jsonCaptor.getValue().getStr("resultHint"));
    }

    @Test
    void arrivalHintLengthIsLimitedTo500() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setArrivalHint("提".repeat(500));
        service.savePlatformWithdrawRules(rules);

        rules.setArrivalHint("提".repeat(501));
        CommonException error = assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(rules));
        assertEquals("提现到账提示不能超过500字", error.getMessage());
    }

    @Test
    void savePlatformWithdrawRulesPersistsAndReadsRefundServiceRate() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setRefundServiceRate(new BigDecimal("6.5"));

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()))
                .thenReturn(jsonCaptor.getValue());
        assertEquals(0, new BigDecimal("6.5").compareTo(
                service.getPlatformWithdrawRules().getRefundServiceRate()));
    }

    @Test
    void savePlatformWithdrawRulesRejectsRefundServiceRateOutsideZeroToHundred() {
        FinancePlatformWithdrawRulesResult negative = basePlatformRules();
        negative.setRefundServiceRate(new BigDecimal("-1"));
        CommonException negativeError = assertThrows(CommonException.class,
                () -> service.savePlatformWithdrawRules(negative));
        assertEquals("退款金费率须在0–100之间", negativeError.getMessage());

        FinancePlatformWithdrawRulesResult overHundred = basePlatformRules();
        overHundred.setRefundServiceRate(new BigDecimal("101"));
        CommonException overHundredError = assertThrows(CommonException.class,
                () -> service.savePlatformWithdrawRules(overHundred));
        assertEquals("退款金费率须在0–100之间", overHundredError.getMessage());
    }

    @Test
    void savePlatformWithdrawRulesPersistsValidatedJsonToPlatformKey() {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setDailyTotalCap(new BigDecimal("2000000"));
        rules.setTimezone("Asia/Shanghai");
        FinancePlatformWithdrawRulesResult.TimeWindow window = new FinancePlatformWithdrawRulesResult.TimeWindow();
        window.setStart("10:00");
        window.setEnd("18:30");
        rules.setTimeWindows(List.of(window));

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals(new BigDecimal("2000000"), jsonCaptor.getValue().getBigDecimal("dailyTotalCap"));
        assertEquals("Asia/Shanghai", jsonCaptor.getValue().getStr("timezone"));
        assertEquals("10:00", jsonCaptor.getValue().getJSONArray("timeWindows").getJSONObject(0).getStr("start"));
        assertEquals("18:30", jsonCaptor.getValue().getJSONArray("timeWindows").getJSONObject(0).getStr("end"));
    }

    @Test
    void savePlatformWithdrawRulesRejectsInvalidTimeWindow() {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setDailyTotalCap(new BigDecimal("1000000"));
        rules.setTimezone("Asia/Shanghai");
        FinancePlatformWithdrawRulesResult.TimeWindow window = new FinancePlatformWithdrawRulesResult.TimeWindow();
        window.setStart("18:00");
        window.setEnd("09:00");
        rules.setTimeWindows(List.of(window));

        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(rules));
    }

    @Test
    void savePlatformWithdrawRulesPersistsFeeModeWindowsWeekdaysAndBlackout() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setFeeMode(FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        rules.setWeekdays(List.of(1, 3, 5));
        FinancePlatformWithdrawRulesResult.TimeWindow morning = window("09:00", "12:00");
        FinancePlatformWithdrawRulesResult.TimeWindow afternoon = window("14:00", "18:00");
        rules.setTimeWindows(List.of(morning, afternoon));
        FinancePlatformWithdrawRulesResult.DateRange holiday = new FinancePlatformWithdrawRulesResult.DateRange();
        holiday.setStart("2026-10-01");
        holiday.setEnd("2026-10-07");
        rules.setBlackoutRanges(List.of(holiday));

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals("EXTRA", jsonCaptor.getValue().getStr("feeMode"));
        assertEquals(2, jsonCaptor.getValue().getJSONArray("timeWindows").size());
        assertEquals(3, jsonCaptor.getValue().getJSONArray("weekdays").size());
        assertEquals("2026-10-01", jsonCaptor.getValue().getJSONArray("blackoutRanges").getJSONObject(0).getStr("start"));
    }

    @Test
    void savePlatformWithdrawRulesRejectsUnknownFeeModeMethodWeekdayRateAndBlackout() {
        FinancePlatformWithdrawRulesResult badFee = basePlatformRules();
        badFee.setFeeMode("OTHER");
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(badFee));

        FinancePlatformWithdrawRulesResult badMethod = basePlatformRules();
        badMethod.setWithdrawMethods(List.of("paypal"));
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(badMethod));

        FinancePlatformWithdrawRulesResult badWeekday = basePlatformRules();
        badWeekday.setWeekdays(List.of(8));
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(badWeekday));

        FinancePlatformWithdrawRulesResult badRate = basePlatformRules();
        badRate.setAlipayRate(new BigDecimal("101"));
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(badRate));

        FinancePlatformWithdrawRulesResult badDate = basePlatformRules();
        FinancePlatformWithdrawRulesResult.DateRange range = new FinancePlatformWithdrawRulesResult.DateRange();
        range.setStart("2026-10-08");
        range.setEnd("2026-10-01");
        badDate.setBlackoutRanges(List.of(range));
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(badDate));

        FinancePlatformWithdrawRulesResult overlap = basePlatformRules();
        overlap.setTimeWindows(List.of(window("09:00", "12:00"), window("11:00", "13:00")));
        assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(overlap));
    }

    @Test
    void savePlatformWithdrawRulesPersistsBalanceWithdrawLimits() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setBalanceMinAmount(new BigDecimal("30"));
        rules.setBalanceMultiple(1);
        rules.setBalanceMaxAmount(new BigDecimal("500"));

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals(0, new BigDecimal("30").compareTo(jsonCaptor.getValue().getBigDecimal("balanceMinAmount")));
        assertEquals(1, jsonCaptor.getValue().getInt("balanceMultiple"));
        assertEquals(0, new BigDecimal("500").compareTo(jsonCaptor.getValue().getBigDecimal("balanceMaxAmount")));
    }

    @Test
    void savePlatformWithdrawRulesPersistsCommissionLimits() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setCommissionWithdrawEnabled(false);
        rules.setCommissionMinAmount(new BigDecimal("50"));
        rules.setCommissionMaxAmount(new BigDecimal("2000"));
        rules.setCommissionServiceRate(new BigDecimal("6"));
        rules.setCommissionUserDailyCount(2);
        rules.setCommissionUserDailyMax(new BigDecimal("5000"));
        rules.setBalanceUserDailyMax(new BigDecimal("800"));

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals(Boolean.FALSE, jsonCaptor.getValue().getBool("commissionWithdrawEnabled"));
        assertEquals(0, new BigDecimal("50").compareTo(jsonCaptor.getValue().getBigDecimal("commissionMinAmount")));
        assertEquals(0, new BigDecimal("2000").compareTo(jsonCaptor.getValue().getBigDecimal("commissionMaxAmount")));
        assertEquals(0, new BigDecimal("6").compareTo(jsonCaptor.getValue().getBigDecimal("commissionServiceRate")));
        assertEquals(2, jsonCaptor.getValue().getInt("commissionUserDailyCount"));
        assertEquals(0, new BigDecimal("5000").compareTo(jsonCaptor.getValue().getBigDecimal("commissionUserDailyMax")));
        assertEquals(0, new BigDecimal("800").compareTo(jsonCaptor.getValue().getBigDecimal("balanceUserDailyMax")));
    }

    @Test
    void savePlatformWithdrawRulesRejectsCommissionFeeAboveHundred() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setCommissionServiceRate(new BigDecimal("120"));

        CommonException error = assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(rules));
        assertTrue(error.getMessage().contains("佣金手续费"));
    }

    @Test
    void savePlatformWithdrawRulesRejectsBalanceMaxBelowMin() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setBalanceMinAmount(new BigDecimal("30"));
        rules.setBalanceMaxAmount(new BigDecimal("20"));

        CommonException error = assertThrows(CommonException.class, () -> service.savePlatformWithdrawRules(rules));
        assertTrue(error.getMessage().contains("不能小于起提金额"));
    }

    @Test
    void savePlatformWithdrawRulesAllowsEmptyWindowsWhenTimeLimitDisabled() {
        FinancePlatformWithdrawRulesResult rules = basePlatformRules();
        rules.setTimeLimitEnabled(false);
        rules.setTimeWindows(List.of());

        service.savePlatformWithdrawRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_WITHDRAW_PLATFORM.getValue()),
                jsonCaptor.capture());
        assertEquals(0, jsonCaptor.getValue().getJSONArray("timeWindows").size());
    }

    private FinancePlatformWithdrawRulesResult basePlatformRules() {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setDailyTotalCap(new BigDecimal("1000000"));
        rules.setTimezone("Asia/Shanghai");
        rules.setTimeWindows(List.of(window("08:00", "23:59")));
        return rules;
    }

    private FinancePlatformWithdrawRulesResult.TimeWindow window(String start, String end) {
        FinancePlatformWithdrawRulesResult.TimeWindow timeWindow = new FinancePlatformWithdrawRulesResult.TimeWindow();
        timeWindow.setStart(start);
        timeWindow.setEnd(end);
        return timeWindow;
    }

    @Test
    void getRedPacketRulesIncludesDefaultDynamicRules() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinanceRedPacketRulesResult result = service.getRedPacketRules();

        assertEquals(1, result.getDynamicRules().size());
        FinanceRedPacketRulesResult.DynamicRule rule = result.getDynamicRules().get(0);
        assertEquals("MISS_CONSECUTIVE_DAYS", rule.getType());
        assertEquals(3, rule.getDays());
        assertEquals(1, rule.getExtraSignTimes());
        assertTrue(Boolean.TRUE.equals(rule.getEnabled()));
    }

    @Test
    void getRedPacketRulesPreservesConfiguredDynamicRules() {
        JSONObject json = JSONUtil.createObj()
                .set("dynamicRules", JSONUtil.createArray().put(JSONUtil.createObj()
                        .set("type", "MISS_CONSECUTIVE_DAYS")
                        .set("days", 5)
                        .set("extraSignTimes", 2)
                        .set("enabled", false)));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()))
                .thenReturn(json);

        FinanceRedPacketRulesResult result = service.getRedPacketRules();

        assertEquals(1, result.getDynamicRules().size());
        assertEquals(5, result.getDynamicRules().get(0).getDays());
        assertEquals(2, result.getDynamicRules().get(0).getExtraSignTimes());
        assertEquals(false, result.getDynamicRules().get(0).getEnabled());
    }

    @Test
    void saveRedPacketRulesPersistsDynamicRules() {
        FinanceRedPacketRulesResult rules = new FinanceRedPacketRulesResult();
        rules.setMinAmount(new BigDecimal("10"));
        rules.setMaxAmount(new BigDecimal("288"));
        rules.setDrawTimesPerThousand(1);
        rules.setValidDays(30);
        rules.setBudgetWarningRate(80);
        rules.setDailySignLimit(1);
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultVoucherRatio(7);
        rules.setDefaultSignTimes(24);
        rules.setLastDayPayoutRemain(true);
        FinanceRedPacketRulesResult.LotteryTier tier = new FinanceRedPacketRulesResult.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(10);
        rules.setLotteryTiers(List.of(tier));
        FinanceRedPacketRulesResult.DynamicRule dynamicRule = new FinanceRedPacketRulesResult.DynamicRule();
        dynamicRule.setType("MISS_CONSECUTIVE_DAYS");
        dynamicRule.setDays(3);
        dynamicRule.setExtraSignTimes(1);
        dynamicRule.setEnabled(true);
        rules.setDynamicRules(List.of(dynamicRule));

        service.saveRedPacketRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()),
                jsonCaptor.capture());
        assertEquals("MISS_CONSECUTIVE_DAYS",
                jsonCaptor.getValue().getJSONArray("dynamicRules").getJSONObject(0).getStr("type"));
        assertEquals(3, jsonCaptor.getValue().getJSONArray("dynamicRules").getJSONObject(0).getInt("days"));
    }

    @Test
    void getTransferFeeRulesUsesDefaultsWhenConfigIsEmpty() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinanceTransferFeeRulesResult result = service.getTransferFeeRules();

        assertEquals("RATE", result.getCommissionToBalance().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToBalance().getRatePercent()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToBalance().getFixedAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToBalance().getMinAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToBalance().getMaxAmount()));
        assertEquals("RATE", result.getCommissionToSubsidy().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToSubsidy().getRatePercent()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToSubsidy().getFixedAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToSubsidy().getMinAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getCommissionToSubsidy().getMaxAmount()));
        assertEquals("RATE", result.getBalanceTransfer().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceTransfer().getRatePercent()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceTransfer().getFixedAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceTransfer().getMinAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getBalanceTransfer().getMaxAmount()));
        assertEquals("RATE", result.getRefundGoldToBalance().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRefundGoldToBalance().getMaxAmount()));
        assertEquals("RATE", result.getRefundGoldWithdraw().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRefundGoldWithdraw().getMaxAmount()));
        assertEquals(0, BigDecimal.ONE.compareTo(result.getRefundToBalanceRate()));
        assertEquals(Integer.valueOf(2), result.getRefundToBalanceScale());
        assertEquals("RATE", result.getRefundGoldToRecharge().getMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRefundGoldToRecharge().getMinAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getRefundGoldToRecharge().getMaxAmount()));
        assertEquals(0, BigDecimal.ONE.compareTo(result.getRefundToRechargeRate()));
        assertEquals(Integer.valueOf(2), result.getRefundToRechargeScale());
        assertEquals(Boolean.FALSE, result.getGiftEnabled());
        assertEquals(Boolean.TRUE, result.getBalanceWithdrawEnabled());
        assertTrue(result.getGiftRoleCodes() == null || result.getGiftRoleCodes().isEmpty());
    }

    @Test
    void saveTransferFeeRulesPersistsToTransferFeeKey() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        FinanceTransferFeeItemResult commission = new FinanceTransferFeeItemResult();
        commission.setMode("RATE");
        commission.setRatePercent(new BigDecimal("1.5"));
        commission.setFixedAmount(BigDecimal.ZERO);
        commission.setMinAmount(BigDecimal.ZERO);
        rules.setCommissionToBalance(commission);
        FinanceTransferFeeItemResult subsidy = new FinanceTransferFeeItemResult();
        subsidy.setMode("FIXED");
        subsidy.setRatePercent(BigDecimal.ZERO);
        subsidy.setFixedAmount(new BigDecimal("1.20"));
        subsidy.setMinAmount(new BigDecimal("5"));
        subsidy.setMaxAmount(new BigDecimal("300"));
        rules.setCommissionToSubsidy(subsidy);
        FinanceTransferFeeItemResult balance = new FinanceTransferFeeItemResult();
        balance.setMode("FIXED");
        balance.setRatePercent(BigDecimal.ZERO);
        balance.setFixedAmount(new BigDecimal("2.00"));
        balance.setMinAmount(new BigDecimal("10"));
        rules.setBalanceTransfer(balance);
        FinanceTransferFeeItemResult refundToBalance = new FinanceTransferFeeItemResult();
        refundToBalance.setMode("RATE");
        refundToBalance.setRatePercent(new BigDecimal("2"));
        refundToBalance.setFixedAmount(BigDecimal.ZERO);
        refundToBalance.setMinAmount(BigDecimal.ZERO);
        refundToBalance.setMaxAmount(new BigDecimal("500"));
        rules.setRefundGoldToBalance(refundToBalance);
        FinanceTransferFeeItemResult refundWithdraw = new FinanceTransferFeeItemResult();
        refundWithdraw.setMode("FIXED");
        refundWithdraw.setRatePercent(BigDecimal.ZERO);
        refundWithdraw.setFixedAmount(new BigDecimal("1.00"));
        refundWithdraw.setMinAmount(new BigDecimal("20"));
        refundWithdraw.setMaxAmount(new BigDecimal("200"));
        rules.setRefundGoldWithdraw(refundWithdraw);
        rules.setRefundToBalanceRate(new BigDecimal("0.994"));
        rules.setRefundToBalanceScale(3);
        FinanceTransferFeeItemResult refundToRecharge = new FinanceTransferFeeItemResult();
        refundToRecharge.setMode("RATE");
        refundToRecharge.setRatePercent(BigDecimal.ZERO);
        refundToRecharge.setFixedAmount(BigDecimal.ZERO);
        refundToRecharge.setMinAmount(new BigDecimal("1"));
        refundToRecharge.setMaxAmount(new BigDecimal("800"));
        rules.setRefundGoldToRecharge(refundToRecharge);
        rules.setRefundToRechargeRate(new BigDecimal("0.95"));
        rules.setRefundToRechargeScale(2);
        rules.setGiftEnabled(true);
        rules.setGiftRoleCodes(List.of("USER", "providerB"));

        service.saveTransferFeeRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()),
                jsonCaptor.capture());
        assertEquals("RATE", jsonCaptor.getValue().getJSONObject("commissionToBalance").getStr("mode"));
        assertEquals(0, new BigDecimal("1.5").compareTo(
                jsonCaptor.getValue().getJSONObject("commissionToBalance").getBigDecimal("ratePercent")));
        assertEquals("FIXED", jsonCaptor.getValue().getJSONObject("commissionToSubsidy").getStr("mode"));
        assertEquals(0, new BigDecimal("1.20").compareTo(
                jsonCaptor.getValue().getJSONObject("commissionToSubsidy").getBigDecimal("fixedAmount")));
        assertEquals(0, new BigDecimal("5").compareTo(
                jsonCaptor.getValue().getJSONObject("commissionToSubsidy").getBigDecimal("minAmount")));
        assertEquals(0, new BigDecimal("300").compareTo(
                jsonCaptor.getValue().getJSONObject("commissionToSubsidy").getBigDecimal("maxAmount")));
        assertEquals("FIXED", jsonCaptor.getValue().getJSONObject("balanceTransfer").getStr("mode"));
        assertEquals(0, new BigDecimal("2.00").compareTo(
                jsonCaptor.getValue().getJSONObject("balanceTransfer").getBigDecimal("fixedAmount")));
        assertEquals(0, new BigDecimal("10").compareTo(
                jsonCaptor.getValue().getJSONObject("balanceTransfer").getBigDecimal("minAmount")));
        assertEquals("RATE", jsonCaptor.getValue().getJSONObject("refundGoldToBalance").getStr("mode"));
        assertEquals(0, new BigDecimal("500").compareTo(
                jsonCaptor.getValue().getJSONObject("refundGoldToBalance").getBigDecimal("maxAmount")));
        assertEquals("FIXED", jsonCaptor.getValue().getJSONObject("refundGoldWithdraw").getStr("mode"));
        assertEquals(0, new BigDecimal("200").compareTo(
                jsonCaptor.getValue().getJSONObject("refundGoldWithdraw").getBigDecimal("maxAmount")));
        assertEquals(0, new BigDecimal("0.994").compareTo(
                jsonCaptor.getValue().getBigDecimal("refundToBalanceRate")));
        assertEquals(Integer.valueOf(3), jsonCaptor.getValue().getInt("refundToBalanceScale"));
        assertEquals(0, new BigDecimal("800").compareTo(
                jsonCaptor.getValue().getJSONObject("refundGoldToRecharge").getBigDecimal("maxAmount")));
        assertEquals(0, new BigDecimal("0.95").compareTo(
                jsonCaptor.getValue().getBigDecimal("refundToRechargeRate")));
        assertEquals(Integer.valueOf(2), jsonCaptor.getValue().getInt("refundToRechargeScale"));
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("giftEnabled"));
        assertEquals("USER", jsonCaptor.getValue().getJSONArray("giftRoleCodes").getStr(0));
        assertEquals("providerB", jsonCaptor.getValue().getJSONArray("giftRoleCodes").getStr(1));
    }

    @Test
    void saveTransferFeeRulesRejectsNonPositiveRefundExchangeRate() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setRefundToBalanceRate(BigDecimal.ZERO);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.saveTransferFeeRules(rules));

        assertTrue(exception.getMessage().contains("汇率必须大于0"));
    }

    @Test
    void saveTransferFeeRulesRejectsRefundExchangeScaleAboveEight() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setRefundToBalanceScale(9);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.saveTransferFeeRules(rules));

        assertTrue(exception.getMessage().contains("兑换精度须在0–8之间"));
    }

    @Test
    void getTransferFeeRulesDefaultsRechargeCreditSwitchesOffWhenKeysAbsent() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinanceTransferFeeRulesResult result = service.getTransferFeeRules();

        assertEquals(Boolean.FALSE, result.getRechargeCreditWithdrawEnabled());
        assertEquals(Boolean.FALSE, result.getRechargeCreditTransferEnabled());
        assertEquals(Boolean.FALSE, result.getCommissionToBalanceEnabled());
        assertEquals(Boolean.FALSE, result.getCommissionToSubsidyEnabled());
        assertEquals(Boolean.FALSE, result.getCommissionTransferToOthersEnabled());
        assertEquals(List.of(), result.getCommissionToBalanceRoleCodes());
        assertEquals(List.of(), result.getCommissionToSubsidyRoleCodes());
    }

    @Test
    void getTransferFeeRulesMapsLegacyCommissionSwitchToOrdinaryMember() {
        JSONObject json = JSONUtil.createObj();
        json.set("commissionToBalanceEnabled", true);
        json.set("commissionToSubsidyEnabled", false);
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()))
                .thenReturn(json);

        FinanceTransferFeeRulesResult result = service.getTransferFeeRules();

        assertEquals(List.of("USER"), result.getCommissionToBalanceRoleCodes());
        assertEquals(List.of(), result.getCommissionToSubsidyRoleCodes());
        assertEquals(Boolean.TRUE, result.getCommissionToBalanceEnabled());
    }

    @Test
    void saveTransferFeeRulesPersistsRechargeCreditSwitches() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setRechargeCreditWithdrawEnabled(true);
        rules.setRechargeCreditTransferEnabled(true);

        service.saveTransferFeeRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()),
                jsonCaptor.capture());
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("rechargeCreditWithdrawEnabled"));
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("rechargeCreditTransferEnabled"));
    }

    @Test
    void saveTransferFeeRulesPersistsBalanceWithdrawSwitch() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setBalanceWithdrawEnabled(false);

        service.saveTransferFeeRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()),
                jsonCaptor.capture());
        assertEquals(Boolean.FALSE, jsonCaptor.getValue().getBool("balanceWithdrawEnabled"));
    }

    @Test
    void saveTransferFeeRulesPersistsCommissionConvertSwitches() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setCommissionToBalanceEnabled(true);
        rules.setCommissionToSubsidyEnabled(true);
        rules.setCommissionTransferToOthersEnabled(true);

        service.saveTransferFeeRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_TRANSFER_FEE.getValue()),
                jsonCaptor.capture());
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("commissionToBalanceEnabled"));
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("commissionToSubsidyEnabled"));
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("commissionTransferToOthersEnabled"));
    }

    @Test
    void getRefundFundRulesUsesDefaultsWhenConfigIsEmpty() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_REFUND_FUND.getValue()))
                .thenReturn(JSONUtil.createObj());

        FinanceRefundFundRulesResult result = service.getRefundFundRules();

        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT, result.getAfterSaleNonBalanceDest());
        assertEquals(FinanceRefundFundRulesResult.REFUND_CREDIT, result.getDepositDest());
    }

    @Test
    void saveRefundFundRulesPersistsToRefundFundKey() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setAfterSaleNonBalanceDest(FinanceRefundFundRulesResult.BALANCE);
        rules.setDepositDest(FinanceRefundFundRulesResult.REFUND_CREDIT);

        service.saveRefundFundRules(rules);

        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_REFUND_FUND.getValue()),
                jsonCaptor.capture());
        assertEquals("BALANCE", jsonCaptor.getValue().getStr("afterSaleNonBalanceDest"));
        assertEquals("REFUND_CREDIT", jsonCaptor.getValue().getStr("depositDest"));
    }

    @Test
    void saveRefundFundRulesRejectsInvalidDest() {
        FinanceRefundFundRulesResult rules = new FinanceRefundFundRulesResult();
        rules.setAfterSaleNonBalanceDest("FOO");
        rules.setDepositDest(FinanceRefundFundRulesResult.REFUND_CREDIT);

        assertThrows(CommonException.class, () -> service.saveRefundFundRules(rules));
    }

    @Test
    void getOrderPayRulesUsesDefaultsWhenConfigIsEmpty() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_ORDER_PAY.getValue()))
                .thenReturn(JSONUtil.createObj());
        FinanceOrderPayRulesResult result = service.getOrderPayRules();
        assertEquals(Boolean.FALSE, result.getEnabled());
        assertEquals(0, new BigDecimal("0.10").compareTo(result.getMaxAmount()));
    }

    @Test
    void saveOrderPayRulesPersistsToOrderPayKey() {
        FinanceOrderPayRulesResult rules = new FinanceOrderPayRulesResult();
        rules.setEnabled(true);
        rules.setMaxAmount(new BigDecimal("0.08"));
        service.saveOrderPayRules(rules);
        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_ORDER_PAY.getValue()),
                jsonCaptor.capture());
        assertEquals(Boolean.TRUE, jsonCaptor.getValue().getBool("enabled"));
        assertEquals(0, new BigDecimal("0.08").compareTo(jsonCaptor.getValue().getBigDecimal("maxAmount")));
    }

    @Test
    void saveOrderPayRulesRejectsMaxBelowOneFen() {
        FinanceOrderPayRulesResult rules = new FinanceOrderPayRulesResult();
        rules.setEnabled(true);
        rules.setMaxAmount(new BigDecimal("0.00"));
        assertThrows(CommonException.class, () -> service.saveOrderPayRules(rules));
    }

    @Test
    void getRedPacketRulesDefaultsOneClickOff() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()))
                .thenReturn(JSONUtil.createObj());
        FinanceRedPacketRulesResult result = service.getRedPacketRules();
        assertEquals("一键签到", result.getOneClickButtonText());
        assertEquals(Boolean.TRUE, result.getOneClickUseTodayRemaining());
        assertEquals(Integer.valueOf(1), result.getOneClickBatchCount());
        assertEquals(Boolean.FALSE, result.getOneClickMember());
        assertEquals(Boolean.FALSE, result.getOneClickPromoter());
        assertEquals(Boolean.FALSE, result.getOneClickStation());
        assertEquals("PAY_SUCCESS", result.getLotteryTrigger());
    }

    @Test
    void saveRedPacketRulesPersistsOneClickFields() {
        FinanceRedPacketRulesResult rules = new FinanceRedPacketRulesResult();
        rules.setMinAmount(new BigDecimal("10"));
        rules.setMaxAmount(new BigDecimal("288"));
        rules.setDrawTimesPerThousand(1);
        rules.setValidDays(30);
        rules.setBudgetWarningRate(80);
        rules.setDailySignLimit(1);
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultVoucherRatio(7);
        rules.setDefaultSignTimes(24);
        rules.setLastDayPayoutRemain(true);
        FinanceRedPacketRulesResult.LotteryTier tier = new FinanceRedPacketRulesResult.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(10);
        rules.setLotteryTiers(List.of(tier));
        rules.setOneClickButtonText("马上抽完");
        rules.setOneClickUseTodayRemaining(false);
        rules.setOneClickBatchCount(3);
        rules.setOneClickMember(true);
        rules.setOneClickPromoter(false);
        rules.setOneClickStation(true);
        service.saveRedPacketRules(rules);
        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()),
                jsonCaptor.capture());
        JSONObject json = jsonCaptor.getValue();
        assertEquals("马上抽完", json.getStr("oneClickButtonText"));
        assertEquals(Boolean.FALSE, json.getBool("oneClickUseTodayRemaining"));
        assertEquals(Integer.valueOf(3), json.getInt("oneClickBatchCount"));
        assertEquals(Boolean.TRUE, json.getBool("oneClickMember"));
        assertEquals(Boolean.FALSE, json.getBool("oneClickPromoter"));
        assertEquals(Boolean.TRUE, json.getBool("oneClickStation"));
        assertEquals("PAY_SUCCESS", json.getStr("lotteryTrigger"));
    }

    @Test
    void saveRedPacketRulesPersistsReceiptLotteryTrigger() {
        FinanceRedPacketRulesResult rules = baseRedPacketRules();
        rules.setLotteryTrigger("ORDER_RECEIVE");
        service.saveRedPacketRules(rules);
        ArgumentCaptor<JSONObject> jsonCaptor = ArgumentCaptor.forClass(JSONObject.class);
        verify(shopConfigSettingService).setJson(
                org.mockito.ArgumentMatchers.eq(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()),
                jsonCaptor.capture());
        assertEquals("ORDER_RECEIVE", jsonCaptor.getValue().getStr("lotteryTrigger"));
    }

    @Test
    void saveRedPacketRulesRejectsUnknownLotteryTrigger() {
        FinanceRedPacketRulesResult rules = baseRedPacketRules();
        rules.setLotteryTrigger("SHIPPED");
        CommonException ex = assertThrows(CommonException.class, () -> service.saveRedPacketRules(rules));
        assertEquals("抽奖时机只能是支付成功或确认收货", ex.getMessage());
    }

    @Test
    void saveRedPacketRulesRejectsBatchCountBelowOne() {
        FinanceRedPacketRulesResult toSave = new FinanceRedPacketRulesResult();
        toSave.setMinAmount(new BigDecimal("10"));
        toSave.setMaxAmount(new BigDecimal("288"));
        toSave.setDrawTimesPerThousand(1);
        toSave.setValidDays(30);
        toSave.setBudgetWarningRate(80);
        toSave.setDailySignLimit(1);
        toSave.setDefaultBalanceRatio(93);
        toSave.setDefaultVoucherRatio(7);
        toSave.setDefaultSignTimes(24);
        toSave.setLastDayPayoutRemain(true);
        FinanceRedPacketRulesResult.LotteryTier tier = new FinanceRedPacketRulesResult.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(10);
        toSave.setLotteryTiers(List.of(tier));
        toSave.setOneClickBatchCount(0);
        CommonException ex = assertThrows(CommonException.class, () -> service.saveRedPacketRules(toSave));
        assertEquals("一键批量次数至少为1", ex.getMessage());
    }

    @Test
    void getRedPacketRulesKeepsReceiptLotteryTrigger() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.FINANCE_RED_PACKET.getValue()))
                .thenReturn(JSONUtil.createObj().set("lotteryTrigger", "ORDER_RECEIVE"));
        assertEquals("ORDER_RECEIVE", service.getRedPacketRules().getLotteryTrigger());
    }

    private FinanceRedPacketRulesResult baseRedPacketRules() {
        FinanceRedPacketRulesResult rules = new FinanceRedPacketRulesResult();
        rules.setMinAmount(new BigDecimal("10"));
        rules.setMaxAmount(new BigDecimal("288"));
        rules.setDrawTimesPerThousand(1);
        rules.setValidDays(30);
        rules.setBudgetWarningRate(80);
        rules.setDailySignLimit(1);
        rules.setDefaultBalanceRatio(93);
        rules.setDefaultVoucherRatio(7);
        rules.setDefaultSignTimes(24);
        rules.setLastDayPayoutRemain(true);
        FinanceRedPacketRulesResult.LotteryTier tier = new FinanceRedPacketRulesResult.LotteryTier();
        tier.setMultiplier(1.0);
        tier.setWeight(10);
        rules.setLotteryTiers(List.of(tier));
        return rules;
    }
}
