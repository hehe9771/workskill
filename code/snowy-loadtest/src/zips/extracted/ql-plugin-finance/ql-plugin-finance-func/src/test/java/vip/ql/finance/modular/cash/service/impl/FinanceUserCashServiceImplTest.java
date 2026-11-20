/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.service.impl;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.util.ReflectionTestUtils;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.advertise.feign.AdvertiseCashFeign;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.support.FinanceWithdrawMessages;
import vip.ql.finance.modular.cash.enums.FinanceCashApplyStatusEnum;
import vip.ql.finance.modular.cash.enums.FinanceCashPayStatusEnum;
import vip.ql.finance.modular.cash.mapper.FinanceUserCashMapper;
import vip.ql.finance.modular.cash.param.FinanceUserCashClientApplyParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayFailParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayParam;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;
import vip.ql.finance.modular.cash.result.FinanceUserCashTrialResult;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.pay.api.PayApi;
import vip.ql.pay.api.pojo.PayAliTransferParam;
import vip.ql.pay.api.pojo.PayAliTransferResult;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;
import vip.ql.ten.core.context.TenContextHolder;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 提现审核、打款状态 CAS 与资金变更单元测试
 */
@ExtendWith(MockitoExtension.class)
class FinanceUserCashServiceImplTest {

    @Mock
    private FinanceUserCashMapper financeUserCashMapper;

    @Mock
    private MemberWalletApi memberWalletApi;

    @Mock
    private FinanceRoleAccountService financeRoleAccountService;

    @Mock
    private FinanceTodoService financeTodoService;

    @Mock
    private FinanceRuleConfigService financeRuleConfigService;

    @Mock
    private ShopConfigSettingService shopConfigSettingService;

    @Mock
    private MemberCheckoutApi memberCheckoutApi;

    @Mock
    private MemberProfileApi memberProfileApi;

    @Mock
    private MemberClientUserExtMapper memberClientUserExtMapper;

    @Mock
    private AdvertiseCashFeign advertiseCashFeign;

    @Mock
    private PayApi payApi;

    private FinanceUserCashServiceImpl financeUserCashService;

    @BeforeEach
    void setUp() {
        financeUserCashService = new FinanceUserCashServiceImpl();
        ReflectionTestUtils.setField(financeUserCashService, "baseMapper", financeUserCashMapper);
        ReflectionTestUtils.setField(financeUserCashService, "memberWalletApi", memberWalletApi);
        ReflectionTestUtils.setField(financeUserCashService, "financeRoleAccountService", financeRoleAccountService);
        ReflectionTestUtils.setField(financeUserCashService, "financeTodoService", financeTodoService);
        ReflectionTestUtils.setField(financeUserCashService, "financeRuleConfigService", financeRuleConfigService);
        ReflectionTestUtils.setField(financeUserCashService, "shopConfigSettingService", shopConfigSettingService);
        ReflectionTestUtils.setField(financeUserCashService, "memberCheckoutApi", memberCheckoutApi);
        ReflectionTestUtils.setField(financeUserCashService, "memberProfileApi", memberProfileApi);
        ReflectionTestUtils.setField(financeUserCashService, "memberClientUserExtMapper", memberClientUserExtMapper);
        ReflectionTestUtils.setField(financeUserCashService, "advertiseCashFeign", advertiseCashFeign);
        ReflectionTestUtils.setField(financeUserCashService, "payApi", payApi);
        lenient().when(financeUserCashMapper.bindAlipayOutBizNo(any(), any())).thenReturn(1);
    }

    @AfterEach
    void clearTenant() {
        TenContextHolder.remove();
    }

    @Test
    void listWithdrawRules_includesRoleMatrixLimitDefaults() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());

        List<FinanceWithdrawRuleSaveParam.RuleItem> rules = financeUserCashService.listWithdrawRules();

        FinanceWithdrawRuleSaveParam.RuleItem rule = rules.get(0);
        assertNotNull(rule.getDayMaxAmount());
        assertNotNull(rule.getWeekMaxAmount());
        assertNotNull(rule.getMonthMaxAmount());
        assertEquals(0, rule.getDayMaxCount());
        assertEquals(0, rule.getWeekMaxCount());
        assertEquals(0, rule.getMonthMaxCount());
    }

    @Test
    void listWithdrawRules_includesOrdinaryUserWithZeroFrequencyByDefault() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());

        List<FinanceWithdrawRuleSaveParam.RuleItem> rules = financeUserCashService.listWithdrawRules();

        FinanceWithdrawRuleSaveParam.RuleItem member = rules.stream()
                .filter(item -> "MEMBER".equals(item.getRoleCode()))
                .findFirst()
                .orElseThrow();
        assertEquals("普通用户", member.getRoleName());
        assertEquals(0, member.getFrequencyDays());
        assertEquals(new BigDecimal("100"), member.getMinAmount());
        assertEquals(0, new BigDecimal("6").compareTo(member.getServiceRate()));
    }

    @Test
    void listWithdrawRules_defaultsEveryRoleServiceRateToSixPercent() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());

        List<FinanceWithdrawRuleSaveParam.RuleItem> rules = financeUserCashService.listWithdrawRules();

        assertTrue(!rules.isEmpty());
        for (FinanceWithdrawRuleSaveParam.RuleItem rule : rules) {
            assertEquals(0, new BigDecimal("6").compareTo(rule.getServiceRate()), rule.getRoleCode());
        }
    }

    @Test
    void listWithdrawRules_blankRateBecomesSixAndExplicitZeroStays() {
        FinanceWithdrawRuleSaveParam.RuleItem missingRate = new FinanceWithdrawRuleSaveParam.RuleItem();
        missingRate.setRoleCode("DISTRICT_AGENT");
        missingRate.setMinAmount(new BigDecimal("100"));
        FinanceWithdrawRuleSaveParam.RuleItem explicitZero = new FinanceWithdrawRuleSaveParam.RuleItem();
        explicitZero.setRoleCode("SHAREHOLDER");
        explicitZero.setServiceRate(BigDecimal.ZERO);
        explicitZero.setMinAmount(new BigDecimal("100"));
        JSONObject store = new JSONObject();
        store.set("withdrawRules", JSONUtil.parseArray(List.of(missingRate, explicitZero)));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(store);

        List<FinanceWithdrawRuleSaveParam.RuleItem> rules = financeUserCashService.listWithdrawRules();

        FinanceWithdrawRuleSaveParam.RuleItem district = rules.stream()
                .filter(item -> "DISTRICT_AGENT".equals(item.getRoleCode())).findFirst().orElseThrow();
        FinanceWithdrawRuleSaveParam.RuleItem shareholder = rules.stream()
                .filter(item -> "SHAREHOLDER".equals(item.getRoleCode())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("6").compareTo(district.getServiceRate()));
        assertEquals(0, BigDecimal.ZERO.compareTo(shareholder.getServiceRate()));
    }

    @Test
    void findRule_blankIdentityUsesMemberAndUnknownCodeHasNoRow() {
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());

        FinanceWithdrawRuleSaveParam.RuleItem member = ReflectionTestUtils.invokeMethod(
                financeUserCashService, "findRule", (Object) null);
        assertNotNull(member);
        assertEquals("MEMBER", member.getRoleCode());
        assertEquals(0, new BigDecimal("6").compareTo(member.getServiceRate()));

        assertNull(ReflectionTestUtils.invokeMethod(financeUserCashService, "findRule", "NOT_A_ROLE"));

        FinanceWithdrawRuleSaveParam.RuleItem fallback = ReflectionTestUtils.invokeMethod(
                financeUserCashService, "defaultMemberWithdrawRule");
        assertEquals(0, new BigDecimal("6").compareTo(fallback.getServiceRate()));
    }

    @Test
    void clientApply_rejectsWhenBalanceWithdrawDisabled() {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setBalanceWithdrawEnabled(false);
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(rules);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("100.00")));

        assertEquals("余额提现未开启", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
        verify(memberCheckoutApi, never()).assertCanWithdraw(any());
    }

    @Test
    void roleWithdrawCheck_ignoresBalanceWithdrawSwitch() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(true);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        financeUserCashService.assertRoleWithdrawAllowed(new BigDecimal("32.00"));

        verify(financeRuleConfigService, never()).getTransferFeeRules();
    }

    @Test
    void roleWithdrawCheck_rejectsWhenPlatformWithdrawClosed() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(false);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertRoleWithdrawAllowed(new BigDecimal("32.00")));
        assertEquals("提现功能已关闭", ex.getMessage());
    }

    @Test
    void roleWithdrawCheck_rejectsOnWeekdayNotAllowed() {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-10-12T02:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(true);
        platform.setWeekdays(List.of(2, 3, 4, 5, 6, 7));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertRoleWithdrawAllowed(new BigDecimal("32.00")));
        assertEquals("当前不在允许提现的星期", ex.getMessage());
    }

    @Test
    void roleWithdrawCheck_rejectsInsideBlackoutRange() {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-10-12T02:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(true);
        FinancePlatformWithdrawRulesResult.DateRange range = new FinancePlatformWithdrawRulesResult.DateRange();
        range.setStart("2026-10-10");
        range.setEnd("2026-10-15");
        platform.setBlackoutRanges(List.of(range));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertRoleWithdrawAllowed(new BigDecimal("32.00")));
        assertEquals("当前日期不可提现", ex.getMessage());
    }

    @Test
    void roleWithdrawMinAmount_usesRoleRowWhenLevelLimitOn() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setRoleCode("ALLIANCE_LEADER");
        rule.setMinAmount(new BigDecimal("50.00"));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(storeConfig(rule));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setMinAmount(new BigDecimal("10.00"));
        platform.setLevelLimitEnabled(true);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        assertEquals(new BigDecimal("50.00"), financeUserCashService.roleWithdrawMinAmount("ALLIANCE_LEADER"));
    }

    @Test
    void roleWithdrawMinAmount_globalMinWinsWhenHigher() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setRoleCode("ALLIANCE_LEADER");
        rule.setMinAmount(new BigDecimal("1.00"));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(storeConfig(rule));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setMinAmount(new BigDecimal("30.00"));
        platform.setLevelLimitEnabled(true);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        assertEquals(new BigDecimal("30.00"), financeUserCashService.roleWithdrawMinAmount("ALLIANCE_LEADER"));
    }

    @Test
    void roleWithdrawCheck_rejectsWhenCommissionSwitchOff() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(true);
        platform.setCommissionWithdrawEnabled(false);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertRoleWithdrawAllowed(new BigDecimal("32.00")));
        assertEquals("佣金提现未开启", ex.getMessage());
    }

    @Test
    void roleWithdrawMinAmount_usesCommissionFloorWhenLevelLimitOff() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setMinAmount(new BigDecimal("10.00"));
        platform.setCommissionMinAmount(new BigDecimal("80.00"));
        platform.setLevelLimitEnabled(false);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        assertEquals(0, new BigDecimal("80.00").compareTo(financeUserCashService.roleWithdrawMinAmount("ALLIANCE_LEADER")));
        verify(shopConfigSettingService, never()).getJson(ShopConfigSettingKeyEnum.STORE.getValue());
    }

    @Test
    void assertCommissionWithdrawLimits_rejectsSecondWithdrawWhenDailyCountIsOne() {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-11-03T02:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setTimezone("Asia/Shanghai");
        platform.setCommissionUserDailyCount(1);
        platform.setCommissionMaxAmount(new BigDecimal("5000"));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);
        FinanceUserCash used = existingCash("100.00", "2026-11-03T01:00:00Z");
        used.setAssetType("COMMISSION");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(used));

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertCommissionWithdrawLimits(1001L, new BigDecimal("50.00")));
        assertEquals(FinanceWithdrawMessages.DAILY_QUOTA, ex.getMessage());
    }

    @Test
    void assertCommissionWithdrawLimits_rejectsWhenDailyAmountExceeded() {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-11-03T02:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setTimezone("Asia/Shanghai");
        platform.setCommissionUserDailyMax(new BigDecimal("100.00"));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);
        FinanceUserCash used = existingCash("80.00", "2026-11-03T01:00:00Z");
        used.setAssetType("COMMISSION");
        used.setRoleId(9L);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(used));

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertCommissionWithdrawLimits(1001L, new BigDecimal("30.00")));
        assertEquals(FinanceWithdrawMessages.DAILY_QUOTA, ex.getMessage());
    }

    @Test
    void assertCommissionWithdrawLimits_rejectsAboveSingleMax() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setCommissionMaxAmount(new BigDecimal("200"));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.assertCommissionWithdrawLimits(1001L, new BigDecimal("201")));
        assertTrue(ex.getMessage().contains("单笔最高提现 200 元"));
    }

    @Test
    void clientApply_rejectsWhenBalanceDailyCapReached() {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-11-03T02:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setWithdrawEnabled(true);
        platform.setTimezone("Asia/Shanghai");
        platform.setTimeLimitEnabled(false);
        platform.setBalanceMinAmount(new BigDecimal("1"));
        platform.setBalanceMaxAmount(BigDecimal.ZERO);
        platform.setBalanceUserDailyMax(new BigDecimal("100"));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);
        FinanceUserCash used = existingCash("80.00", "2026-11-03T01:00:00Z");
        used.setAssetType("BALANCE");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(used));

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("30")));
        assertEquals(FinanceWithdrawMessages.DAILY_QUOTA, ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void roleWithdrawMinAmount_ignoresRoleRowWhenLevelLimitOff() {
        FinancePlatformWithdrawRulesResult platform = new FinancePlatformWithdrawRulesResult();
        platform.setMinAmount(BigDecimal.ZERO);
        platform.setLevelLimitEnabled(false);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platform);

        assertEquals(BigDecimal.ZERO, financeUserCashService.roleWithdrawMinAmount("ALLIANCE_LEADER"));
        verify(shopConfigSettingService, never()).getJson(ShopConfigSettingKeyEnum.STORE.getValue());
    }

    @Test
    void clientApply_rejectsWhenBlacklistForbidsWithdraw() {
        doThrow(new CommonException("当前账号无法提现"))
                .when(memberCheckoutApi).assertCanWithdraw(1001L);

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("100.00")));
        assertEquals("当前账号无法提现", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void clientApply_ordinaryUserWithoutSavedRuleIsNotLimitedToSevenDays() {
        FinanceWithdrawRuleSaveParam.RuleItem shareholder = new FinanceWithdrawRuleSaveParam.RuleItem();
        shareholder.setRoleCode("SHAREHOLDER");
        shareholder.setRoleName("股东");
        shareholder.setMinAmount(new BigDecimal("10000"));
        shareholder.setFrequencyDays(7);
        setUpClientApply(shareholder, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        MemberWalletSnapshot wallet = memberWallet();
        wallet.setIdentityTag(null);
        when(memberWalletApi.getSnapshot(1001L)).thenReturn(wallet);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-22T01:00:00Z")));
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, applyParam("100.00"));

        assertNotNull(cash);
        assertEquals(new BigDecimal("100.00"), cash.getMoney());
    }

    @Test
    void clientApply_frequencyDaysZeroDoesNotRejectRecentWithdraw() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setFrequencyDays(0);
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-22T01:00:00Z")));
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, applyParam("100.00"));

        assertNotNull(cash);
    }

    @Test
    void clientApply_rejectsWhenSameUserSucceededWithinThreeDays() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        FinanceUserCash succeeded = completedCash(1001L, "alipay", "old@example.com", "2026-07-21T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(succeeded));

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("100.00")));

        assertEquals("今日额度已用完，请明天再试", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void clientApply_rejectsWhenSamePayeeSucceededWithinThreeDays() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        FinancePlatformWithdrawRulesResult platformRules =
                platformRules(null, "Asia/Shanghai", "00:00", "23:59");
        platformRules.setLevelLimitEnabled(false);
        platformRules.setWithdrawMethods(List.of("alipay"));
        setUpClientApply(rule, platformRules, "2026-07-23T04:00:00Z");
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(1001L);
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"alipay\","
                + "\"accountNo\":\"Buyer@Example.com\",\"accountName\":\"Buyer\"}]");
        when(memberClientUserExtMapper.selectOne(any())).thenReturn(ext);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(
                completedCash(2002L, "alipay", "buyer@example.com", "2026-07-22T04:00:00Z")));
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setPayeeId("payee-1");

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, param));

        assertEquals("今日额度已用完，请明天再试", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void trial_recentPayeeSuccessStillReturnsQuote() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        FinancePlatformWithdrawRulesResult platformRules =
                platformRules(null, "Asia/Shanghai", "00:00", "23:59");
        platformRules.setLevelLimitEnabled(false);
        platformRules.setPayeeSuccessLimitEnabled(true);
        platformRules.setPayeeSuccessDays(3);
        platformRules.setWithdrawMethods(List.of("alipay"));
        setUpClientApply(rule, platformRules, "2026-07-23T04:00:00Z");
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(1001L);
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"alipay\","
                + "\"accountNo\":\"Buyer@Example.com\",\"accountName\":\"Buyer\"}]");
        when(memberClientUserExtMapper.selectOne(any())).thenReturn(ext);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(
                completedCash(2002L, "alipay", "buyer@example.com", "2026-07-22T04:00:00Z")));
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setPayeeId("payee-1");

        FinanceUserCashTrialResult result = financeUserCashService.trial(1001L, param);

        assertNotNull(result.getRequestNo());
    }

    @Test
    void clientApply_allowsWhenLastSuccessIsOlderThanThreeDays() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(
                completedCash(1001L, "alipay", "old@example.com", "2026-07-20T03:00:00Z")));
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, applyParam("100.00"));

        assertNotNull(cash);
    }

    @Test
    void clientApply_freezesMemberBalanceWithoutDirectDebit() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, applyParam("100.00"));

        assertEquals("FROZEN", cash.getFundHold());
        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeBalance(hold.capture());
        assertEquals(0, new BigDecimal("100.00").compareTo(hold.getValue().getAmount()));
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    void clientApply_doesNotLockMemberRowBeforeRemoteFreeze() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        financeUserCashService.clientApply(1001L, applyParam("100.00"));

        verify(memberWalletApi).freezeBalance(any());
        verify(financeUserCashMapper, never()).selectMemberBalanceForUpdate(any());
    }

    @Test
    void clientApply_extraAlipayFeeDebitsPrincipalPlusFee() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        FinancePlatformWithdrawRulesResult platformRules =
                platformRules(null, "Asia/Shanghai", "00:00", "23:59");
        platformRules.setLevelLimitEnabled(false);
        platformRules.setBalanceMinAmount(BigDecimal.ZERO);
        platformRules.setFeeMode(FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        platformRules.setAlipayRate(new BigDecimal("6"));
        platformRules.setWithdrawMethods(List.of("alipay"));
        setUpClientApply(rule, platformRules, "2026-07-23T04:00:00Z");
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(1001L);
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"alipay\","
                + "\"accountNo\":\"buyer@example.com\",\"accountName\":\"Buyer\"}]");
        when(memberClientUserExtMapper.selectOne(any())).thenReturn(ext);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        FinanceUserCashClientApplyParam param = applyParam("5.00");
        param.setPayeeId("payee-1");

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, param);

        assertEquals(0, new BigDecimal("0.30").compareTo(cash.getServiceFee()));
        assertEquals(0, new BigDecimal("5.00").compareTo(cash.getActualMoney()));
        assertEquals(0, new BigDecimal("5.30").compareTo(cash.getDebitAmount()));
        assertEquals("FROZEN", cash.getFundHold());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_EXTRA, cash.getFeeMode());
        assertEquals(0, new BigDecimal("6").compareTo(cash.getFeeRate()));
        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeBalance(hold.capture());
        assertEquals(0, new BigDecimal("5.30").compareTo(hold.getValue().getAmount()));
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    void trial_extraFeeReturnsQuoteWithoutSavingOrFreezing() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        FinancePlatformWithdrawRulesResult platformRules =
                platformRules(null, "Asia/Shanghai", "00:00", "23:59");
        platformRules.setLevelLimitEnabled(false);
        platformRules.setBalanceMinAmount(BigDecimal.ZERO);
        platformRules.setFeeMode(FinancePlatformWithdrawRulesResult.FEE_EXTRA);
        platformRules.setAlipayRate(new BigDecimal("6"));
        platformRules.setWithdrawMethods(List.of("alipay"));
        setUpClientApply(rule, platformRules, "2026-07-23T04:00:00Z");
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(1001L);
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"alipay\","
                + "\"accountNo\":\"buyer@example.com\",\"accountName\":\"Buyer\"}]");
        when(memberClientUserExtMapper.selectOne(any())).thenReturn(ext);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        FinanceUserCashClientApplyParam param = applyParam("5.00");
        param.setPayeeId("payee-1");

        FinanceUserCashTrialResult result = financeUserCashService.trial(1001L, param);

        assertNotNull(result.getRequestNo());
        assertEquals(0, new BigDecimal("0.30").compareTo(result.getServiceFee()));
        assertEquals(0, new BigDecimal("5.00").compareTo(result.getActualMoney()));
        assertEquals(0, new BigDecimal("5.30").compareTo(result.getDebitAmount()));
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_EXTRA, result.getFeeMode());
        assertEquals(0, new BigDecimal("6").compareTo(result.getFeeRate()));
        assertEquals(0, new BigDecimal("10000.00").compareTo(result.getAvailable()));
        verify(financeUserCashMapper, never()).insert(any());
        verify(financeUserCashMapper, never()).selectMemberBalanceForUpdate(any());
        verify(memberWalletApi, never()).freezeBalance(any());
    }

    @Test
    void trial_rechargeCreditInsufficientIsRejected() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        FinanceTransferFeeRulesResult transferRules = new FinanceTransferFeeRulesResult();
        transferRules.setRechargeCreditWithdrawEnabled(true);
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(transferRules);
        MemberWalletSnapshot wallet = memberWallet();
        wallet.setRechargeCredit(new BigDecimal("50.00"));
        when(memberWalletApi.getSnapshot(1001L)).thenReturn(wallet);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setAssetType("RECHARGE_CREDIT");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.trial(1001L, param));

        assertEquals("充值金不足", exception.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());
        verify(memberWalletApi, never()).freezeBalance(any());
    }

    @Test
    void clientApply_sameRequestReturnsExistingCashWithoutFreezingAgain() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        AtomicReference<FinanceUserCash> inserted = new AtomicReference<>();
        when(financeUserCashMapper.insert(any())).thenAnswer(invocation -> {
            inserted.set(invocation.getArgument(0));
            return 1;
        });
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        when(financeUserCashMapper.selectOne(any())).thenAnswer(invocation -> inserted.get());
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setClientRequestId("req-1");

        FinanceUserCash first = financeUserCashService.clientApply(1001L, param);
        FinanceUserCash second = financeUserCashService.clientApply(1001L, param);

        assertEquals(first.getId(), second.getId());
        verify(memberWalletApi).freezeBalance(any());
    }

    @Test
    void clientApply_sameRequestWithDifferentMoneyIsRejected() {
        FinanceUserCash existing = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        existing.setMoney(new BigDecimal("5.00"));
        existing.setAssetType("BALANCE");
        existing.setClientRequestId("req-1");
        when(financeUserCashMapper.selectOne(any())).thenReturn(existing);
        FinanceUserCashClientApplyParam param = applyParam("6.00");
        param.setClientRequestId("req-1");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, param));

        assertTrue(exception.getMessage().contains("重复请求参数不一致"));
        verify(memberWalletApi, never()).freezeBalance(any());
    }

    @Test
    void clientApply_duplicateInsertReturnsConcurrentMatchingCash() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        FinanceUserCash existing = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        existing.setMoney(new BigDecimal("100.00"));
        existing.setAssetType("BALANCE");
        existing.setClientRequestId("req-1");
        when(financeUserCashMapper.selectOne(any())).thenReturn(null, existing);
        when(financeUserCashMapper.insert(any())).thenThrow(new DuplicateKeyException("duplicate"));
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setClientRequestId("req-1");

        FinanceUserCash result = financeUserCashService.clientApply(1001L, param);

        assertEquals(8001L, result.getId());
        verify(memberWalletApi, never()).freezeBalance(any());
    }

    @Test
    void clientApply_blankRequestIdIsRejected() {
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setClientRequestId("   ");

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, param));

        assertTrue(ex.getMessage().contains("clientRequestId"));
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void clientApply_remoteFailureRejectsRowAndSameRequestRetriesHold() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        when(financeUserCashMapper.updateById(any(FinanceUserCash.class))).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        doThrow(new CommonException("余额不足")).when(memberWalletApi).freezeBalance(any());
        FinanceUserCashClientApplyParam param = applyParam("100.00");

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, param));

        assertEquals("余额不足", ex.getMessage());
        ArgumentCaptor<FinanceUserCash> saved = ArgumentCaptor.forClass(FinanceUserCash.class);
        verify(financeUserCashMapper).insert(saved.capture());
        assertEquals(FinanceCashApplyStatusEnum.REJECTED.getValue(), saved.getValue().getApplyStatus());
        assertEquals("HOLDING", saved.getValue().getFundHold());

        org.mockito.Mockito.reset(memberWalletApi);
        when(memberWalletApi.getSnapshot(1001L)).thenReturn(memberWallet());
        when(financeUserCashMapper.selectOne(any())).thenReturn(saved.getValue());
        financeUserCashService.clientApply(1001L, param);

        verify(memberWalletApi).freezeBalance(any());
        assertEquals("FROZEN", saved.getValue().getFundHold());
        assertEquals(FinanceCashApplyStatusEnum.PENDING.getValue(), saved.getValue().getApplyStatus());
    }

    @Test
    void clientApply_rechargeCreditStaysDebitedWithoutFreeze() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        FinanceTransferFeeRulesResult transferRules = new FinanceTransferFeeRulesResult();
        transferRules.setRechargeCreditWithdrawEnabled(true);
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(transferRules);
        MemberWalletSnapshot wallet = memberWallet();
        wallet.setRechargeCredit(new BigDecimal("10000"));
        when(memberWalletApi.getSnapshot(1001L)).thenReturn(wallet);
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setAssetType("RECHARGE_CREDIT");

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, param);

        assertEquals("DEBITED", cash.getFundHold());
        assertNull(cash.getFeeMode());
        assertNull(cash.getFeeRate());
        verify(memberWalletApi).debitRechargeCredit(any());
        verify(memberWalletApi, never()).freezeBalance(any());
        verify(memberWalletApi, never()).freezeRefundCredit(any());
    }

    @Test
    void clientApply_cashEarningsDebitsAdvertiseLedgerImmediatelyWithoutFreeze() {
        TenContextHolder.put("1");
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setAssetType("CASH_EARNINGS");

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, param);

        assertEquals("CASH_EARNINGS", cash.getAssetType());
        assertEquals("DEBITED", cash.getFundHold());
        ArgumentCaptor<BigDecimal> debitAmount = ArgumentCaptor.forClass(BigDecimal.class);
        verify(advertiseCashFeign).debit(eq("1"), eq(1001L), eq(cash.getId()), debitAmount.capture());
        assertEquals(0, new BigDecimal("100.00").compareTo(debitAmount.getValue()));
        verify(memberWalletApi, never()).freezeBalance(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
    }

    @Test
    void clientApply_cashEarningsDebitFailureFailsWholeApply() {
        TenContextHolder.put("1");
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        // debit 失败后不会再走到风控/落单逻辑，这两个 stub 对这条失败路径本身不是必需的
        lenient().when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        lenient().when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        doThrow(new CommonException("现金收益不足"))
                .when(advertiseCashFeign).debit(any(), eq(1001L), anyLong(), any());
        FinanceUserCashClientApplyParam param = applyParam("100.00");
        param.setAssetType("CASH_EARNINGS");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, param));

        assertEquals("现金收益不足", exception.getMessage());
        ArgumentCaptor<FinanceUserCash> saved = ArgumentCaptor.forClass(FinanceUserCash.class);
        verify(financeUserCashMapper).insert(saved.capture());
        assertEquals(FinanceCashApplyStatusEnum.REJECTED.getValue(), saved.getValue().getApplyStatus());
        assertEquals("HOLDING", saved.getValue().getFundHold());
    }

    @Test
    void clientApply_rejectsBeforeOtherChecksWhenOutsidePlatformTimeWindow() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "09:00", "10:00"),
                "2026-07-23T04:00:00Z");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("不在平台允许提现时间"));
        verify(financeUserCashMapper, never()).selectList(any());
    }

    @Test
    void clientApply_rejectsWhenPlatformDailyTotalCapWouldBeExceeded() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(new BigDecimal("1000.00"), "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("900.00", "2026-07-23T01:00:00Z")));

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("今日额度已用完"), exception.getMessage());
    }

    @Test
    void clientApply_platformDailyTotalCapIgnoresSettledApprovedWithdrawals() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        setUpClientApply(rule, platformRules(new BigDecimal("200.00"), "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(
                existingCash("900.00", "2026-07-23T01:00:00Z",
                        FinanceCashApplyStatusEnum.APPROVED.getValue(), FinanceCashPayStatusEnum.COMPLETED.getValue()),
                existingCash("900.00", "2026-07-23T02:00:00Z",
                        FinanceCashApplyStatusEnum.APPROVED.getValue(), FinanceCashPayStatusEnum.FAILED.getValue()),
                existingCash("50.00", "2026-07-23T03:00:00Z",
                        FinanceCashApplyStatusEnum.PENDING.getValue(), FinanceCashPayStatusEnum.WAIT.getValue())
        ), List.of());
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        when(financeUserCashMapper.insert(any())).thenReturn(1);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, applyParam("100.00"));

        assertNotNull(cash);
        assertEquals(new BigDecimal("100.00"), cash.getMoney());
    }

    @Test
    void clientApply_rejectsBelowRoleMinAmountAfterPlatformChecks() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setMinAmount(new BigDecimal("100.00"));
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("50.00")));

        assertTrue(exception.getMessage().contains("最低限额"));
        verify(financeUserCashMapper, never()).selectList(any());
    }

    @Test
    void clientApply_rejectsWhenDailyAmountLimitWouldBeExceeded() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setDayMaxAmount(new BigDecimal("250.00"));
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-23T01:00:00Z")));

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("今日额度已用完"), exception.getMessage());
    }

    @Test
    void clientApply_rejectsWhenWeeklyCountLimitWouldBeExceeded() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setWeekMaxCount(1);
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-22T01:00:00Z")));

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("每周提现次数上限"));
    }

    @Test
    void clientApply_rejectsWhenMonthlyAmountLimitWouldBeExceeded() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setMonthMaxAmount(new BigDecimal("250.00"));
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-01T01:00:00Z")));

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("每月提现金额上限"));
    }

    @Test
    void clientApply_rejectsByFrequencyDaysWhenItIsStricterThanMatrixCount() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setDayMaxCount(2);
        rule.setWeekMaxCount(2);
        rule.setFrequencyDays(7);
        setUpClientApply(rule, platformRules(null, "Asia/Shanghai", "00:00", "23:59"),
                "2026-07-23T04:00:00Z");
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of(existingCash("100.00", "2026-07-22T01:00:00Z")));

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, applyParam("200.00")));

        assertTrue(exception.getMessage().contains("每7天仅可申请1次"));
    }

    @Test
    void auditReject_doesNotRefundWhenStatusCasIsLost() {
        FinanceUserCash cash = cash(8001L, 1L, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(0);
        FinanceUserCashAuditParam param = auditParam(8001L, "reject");

        assertThrows(CommonException.class, () -> financeUserCashService.auditReject("auditor", param));

        verify(financeRoleAccountService, never()).refundBalance(any(), any(), any(), any(), any(), any());
    }

    @Test
    void auditPass_doesNotDebitMemberBalanceAgain() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.approvePending(8001L, "auditor", "pass")).thenReturn(1);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());

        financeUserCashService.auditPass("auditor", auditParam(8001L, "pass"));

        verify(financeUserCashMapper).approvePending(8001L, "auditor", "pass");
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
        verify(payApi, never()).alipayTransfer(any());
    }

    @Test
    void auditPass_alipayAutoTransfersActualAmountAndCompletesPay() {
        FinanceUserCash pending = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        pending.setPayeeType("alipay");
        pending.setPayeeAccountNo("user@alipay.com");
        pending.setPayeeAccountName("张三");
        pending.setActualMoney(new BigDecimal("8.50"));
        FinanceUserCash approved = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        approved.setPayeeType("alipay");
        approved.setPayeeAccountNo("user@alipay.com");
        approved.setPayeeAccountName("张三");
        approved.setActualMoney(new BigDecimal("8.50"));
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setAliCashType(2);
        PayAliTransferResult transferResult = new PayAliTransferResult();
        transferResult.setPayFundOrderId("202610100001");
        transferResult.setStatus("SUCCESS");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(pending, approved, approved);
        when(financeUserCashMapper.approvePending(8001L, "auditor", "pass")).thenReturn(1);
        when(financeUserCashMapper.completePay(eq(8001L), eq("ALIPAY"), eq("202610100001"), isNull())).thenReturn(1);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(rules);
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());
        when(payApi.alipayTransfer(any())).thenReturn(transferResult);

        financeUserCashService.auditPass("auditor", auditParam(8001L, "pass"));

        ArgumentCaptor<PayAliTransferParam> transfer = ArgumentCaptor.forClass(PayAliTransferParam.class);
        verify(payApi).alipayTransfer(transfer.capture());
        assertEquals("C8001A1", transfer.getValue().getOutBizNo());
        assertEquals("8.50", transfer.getValue().getTransAmount());
        assertEquals("user@alipay.com", transfer.getValue().getPayeeAccount());
        assertEquals("张三", transfer.getValue().getPayeeName());
        verify(financeUserCashMapper).completePay(8001L, "ALIPAY", "202610100001", null);
    }

    @Test
    void auditPass_bindsAlipayOutBizNoInTheCurrentTransaction() {
        FinanceUserCash pending = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        pending.setPayeeType("alipay");
        pending.setPayeeAccountNo("user@alipay.com");
        pending.setPayeeAccountName("张三");
        pending.setActualMoney(new BigDecimal("8.50"));
        FinanceUserCash approved = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        approved.setPayeeType("alipay");
        approved.setPayeeAccountNo("user@alipay.com");
        approved.setPayeeAccountName("张三");
        approved.setActualMoney(new BigDecimal("8.50"));
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setAliCashType(2);
        PayAliTransferResult transferResult = new PayAliTransferResult();
        transferResult.setStatus("SUCCESS");
        transferResult.setPayFundOrderId("202610100001");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(pending, approved, approved);
        when(financeUserCashMapper.approvePending(8001L, "auditor", "pass")).thenReturn(1);
        when(financeUserCashMapper.completePay(eq(8001L), eq("ALIPAY"), eq("202610100001"), isNull())).thenReturn(1);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(rules);
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue())).thenReturn(new JSONObject());
        when(payApi.alipayTransfer(any())).thenReturn(transferResult);

        financeUserCashService.auditPass("auditor", auditParam(8001L, "pass"));

        verify(financeUserCashMapper).bindAlipayOutBizNo(8001L, "C8001A1");
    }

    @Test
    void pay_alipayManualTransfersWhenAlreadyProcessing() {
        FinanceUserCash processing = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        processing.setPayeeType("alipay");
        processing.setPayeeAccountNo("user@alipay.com");
        processing.setPayeeAccountName("张三");
        processing.setMoney(new BigDecimal("10.00"));
        processing.setActualMoney(new BigDecimal("9.00"));
        PayAliTransferResult transferResult = new PayAliTransferResult();
        transferResult.setOrderId("ALI-ORDER-1");
        transferResult.setStatus("SUCCESS");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(processing);
        when(financeUserCashMapper.updateProcessingPayInfo(8001L, "ALIPAY", null, null)).thenReturn(1);
        when(financeUserCashMapper.completePay(eq(8001L), eq("ALIPAY"), eq("ALI-ORDER-1"), isNull())).thenReturn(1);
        when(payApi.alipayTransfer(any())).thenReturn(transferResult);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);
        param.setPayChannel("ALIPAY");

        financeUserCashService.pay(param);

        ArgumentCaptor<PayAliTransferParam> transfer = ArgumentCaptor.forClass(PayAliTransferParam.class);
        verify(payApi).alipayTransfer(transfer.capture());
        assertEquals("C8001A1", transfer.getValue().getOutBizNo());
        assertEquals("9.00", transfer.getValue().getTransAmount());
        verify(financeUserCashMapper).completePay(8001L, "ALIPAY", "ALI-ORDER-1", null);
    }

    @Test
    void pay_alipayProcessingQueriesExistingTransferAndDoesNotSendAgain() {
        FinanceUserCash processing = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        processing.setPayeeType("alipay");
        processing.setPayeeAccountNo("user@alipay.com");
        processing.setPayeeAccountName("张三");
        processing.setActualMoney(new BigDecimal("9.00"));
        processing.setAlipayOutBizNo("C8001A1");
        PayAliTransferResult queried = new PayAliTransferResult();
        queried.setStatus("SUCCESS");
        queried.setPayFundOrderId("FUND-1");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(processing);
        when(financeUserCashMapper.updateProcessingPayInfo(8001L, "ALIPAY", null, null)).thenReturn(1);
        when(financeUserCashMapper.completePay(eq(8001L), eq("ALIPAY"), eq("FUND-1"), isNull())).thenReturn(1);
        when(payApi.alipayTransferQuery("C8001A1")).thenReturn(queried);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);
        param.setPayChannel("ALIPAY");

        financeUserCashService.pay(param);

        verify(payApi, never()).alipayTransfer(any());
        verify(financeUserCashMapper).completePay(8001L, "ALIPAY", "FUND-1", null);
    }

    @Test
    void pay_alipayTransfersAfterTheSurroundingTransactionCommits() {
        FinanceUserCash processing = alipayProcessingCash();
        when(financeUserCashMapper.selectById(8001L)).thenReturn(processing);
        when(financeUserCashMapper.updateProcessingPayInfo(8001L, "ALIPAY", null, null)).thenReturn(1);
        when(financeUserCashMapper.completePay(eq(8001L), eq("ALIPAY"), eq("ALI-ORDER-1"), isNull())).thenReturn(1);
        PayAliTransferResult transferResult = new PayAliTransferResult();
        transferResult.setOrderId("ALI-ORDER-1");
        transferResult.setStatus("SUCCESS");
        when(payApi.alipayTransfer(any())).thenReturn(transferResult);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);
        param.setPayChannel("ALIPAY");
        TransactionSynchronizationManager.initSynchronization();
        try {
            financeUserCashService.pay(param);
            verify(payApi, never()).alipayTransfer(any());
            for (TransactionSynchronization synchronization : TransactionSynchronizationManager.getSynchronizations()) {
                synchronization.afterCommit();
            }
            verify(payApi).alipayTransfer(any());
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    @Test
    void pay_alipayLockUsesOwnerTokenAndDoesNotDeleteOnFailure() {
        @SuppressWarnings("unchecked")
        ObjectProvider<StringRedisTemplate> redisProvider = org.mockito.Mockito.mock(ObjectProvider.class);
        @SuppressWarnings("unchecked")
        StringRedisTemplate redis = org.mockito.Mockito.mock(StringRedisTemplate.class);
        @SuppressWarnings("unchecked")
        ValueOperations<String, String> values = org.mockito.Mockito.mock(ValueOperations.class);
        ReflectionTestUtils.setField(financeUserCashService, "stringRedisTemplateProvider", redisProvider);
        when(redisProvider.getIfAvailable()).thenReturn(redis);
        when(redis.opsForValue()).thenReturn(values);
        when(values.setIfAbsent(eq("ali_pay_user_cash:8001"), any(String.class), eq(Duration.ofSeconds(120))))
                .thenReturn(true);
        FinanceUserCash processing = alipayProcessingCash();
        when(financeUserCashMapper.selectById(8001L)).thenReturn(processing);
        when(financeUserCashMapper.updateProcessingPayInfo(8001L, "ALIPAY", null, null)).thenReturn(1);
        when(payApi.alipayTransfer(any())).thenThrow(new CommonException("channel timeout"));
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);
        param.setPayChannel("ALIPAY");

        assertThrows(CommonException.class, () -> financeUserCashService.pay(param));

        ArgumentCaptor<String> token = ArgumentCaptor.forClass(String.class);
        verify(values).setIfAbsent(eq("ali_pay_user_cash:8001"), token.capture(), eq(Duration.ofSeconds(120)));
        assertTrue(token.getValue() != null && !"1".equals(token.getValue()));
        verify(redis, never()).delete(anyString());
        verify(redis).execute(any(RedisScript.class), eq(List.of("ali_pay_user_cash:8001")), eq(token.getValue()));
    }

    @Test
    void auditReject_refundsMemberBalanceWhenApplyAlreadyDebited() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        cash.setFundHold("DEBITED");
        cash.setDebitAmount(new BigDecimal("100.00"));
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(1);
        when(memberWalletApi.hasBalanceLog(eq(1001L), eq(8001L), any())).thenReturn(true);
        when(financeUserCashMapper.increaseMemberBalance(1001L, new BigDecimal("100.00"))).thenReturn(1);
        when(financeUserCashMapper.selectMemberBalanceForUpdate(1001L)).thenReturn(new BigDecimal("100.00"));

        financeUserCashService.auditReject("auditor", auditParam(8001L, "reject"));

        verify(financeUserCashMapper).increaseMemberBalance(1001L, new BigDecimal("100.00"));
        verify(memberWalletApi, never()).unfreezeBalance(any());
    }

    @Test
    void auditReject_unfreezesFrozenBalanceWithoutCreditingAvailableBalance() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue(), 1);
        cash.setFundHold("FROZEN");
        cash.setDebitAmount(new BigDecimal("5.30"));
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(1);

        financeUserCashService.auditReject("auditor", auditParam(8001L, "reject"));

        ArgumentCaptor<MemberWalletChangeParam> release = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).unfreezeBalance(release.capture());
        assertEquals(0, new BigDecimal("5.30").compareTo(release.getValue().getAmount()));
        assertEquals("WITHDRAW_REJECT", release.getValue().getScene());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void markPaySuccess_confirmsFrozenBalanceWithoutCreditingAvailableBalance() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        cash.setFundHold("FROZEN");
        cash.setDebitAmount(new BigDecimal("5.30"));
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.completePay(8001L, null, null, null)).thenReturn(1);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);

        financeUserCashService.markPaySuccess(param);

        ArgumentCaptor<MemberWalletChangeParam> confirm = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).confirmFrozenBalance(confirm.capture());
        assertEquals(0, new BigDecimal("5.30").compareTo(confirm.getValue().getAmount()));
        assertEquals("WITHDRAW_CONFIRM", confirm.getValue().getScene());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void markPayFail_unfreezesFrozenBalance() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        cash.setFundHold("FROZEN");
        cash.setDebitAmount(new BigDecimal("5.30"));
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);

        financeUserCashService.markPayFail(payFailParam(8001L, "provider failed"));

        ArgumentCaptor<MemberWalletChangeParam> release = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).unfreezeBalance(release.capture());
        assertEquals(0, new BigDecimal("5.30").compareTo(release.getValue().getAmount()));
        assertEquals("WITHDRAW_REJECT", release.getValue().getScene());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void markPayFail_refundsOnlyAfterWinningPayStatusCas() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);
        when(financeUserCashMapper.increaseMemberBalance(1001L, new BigDecimal("10.00"))).thenReturn(1);
        when(financeUserCashMapper.selectMemberBalanceForUpdate(1001L)).thenReturn(new BigDecimal("100.00"));
        FinanceUserCashPayFailParam param = new FinanceUserCashPayFailParam();
        param.setId(8001L);
        param.setPayFailReason("provider failed");

        financeUserCashService.markPayFail(param);

        verify(financeUserCashMapper).increaseMemberBalance(1001L, new BigDecimal("10.00"));
        verify(memberWalletApi).appendBalanceLog(any());
    }

    @Test
    void markPayFail_isIdempotentWhenAlreadyFailed() {
        FinanceUserCash cash = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        FinanceUserCashPayFailParam param = new FinanceUserCashPayFailParam();
        param.setId(8001L);

        financeUserCashService.markPayFail(param);

        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
        verify(financeRoleAccountService, never()).refundBalance(any(), any(), any(), any(), any(), any());
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"BALANCE", "COMMISSION"})
    void payRetry_usesIncrementedAttemptAsRoleFlowBusinessKey(String assetType) {
        FinanceUserCash failed = cash(8001L, 1L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        FinanceUserCash processing = cash(8001L, 1L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        failed.setAssetType(assetType);
        processing.setAssetType(assetType);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(failed, processing);
        when(financeUserCashMapper.transitionToPayProcessing(8001L, FinanceCashPayStatusEnum.FAILED.getValue(),
                null, null, null, true)).thenReturn(1);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);

        financeUserCashService.pay(param);

        verify(financeRoleAccountService).debit(eq(1L), eq(new BigDecimal("10.00")), any(),
                eq("WITHDRAW_PAY_RETRY"), eq("8001:2"), any());
    }

    @Test
    void payRetry_refreezesFrozenBalanceWithIncrementedAttemptBusinessKey() {
        FinanceUserCash failed = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        failed.setFundHold("FROZEN");
        failed.setDebitAmount(new BigDecimal("5.30"));
        FinanceUserCash processing = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        processing.setFundHold("FROZEN");
        processing.setDebitAmount(new BigDecimal("5.30"));
        when(financeUserCashMapper.selectById(8001L)).thenReturn(failed, processing);
        when(financeUserCashMapper.transitionToPayProcessing(8001L, FinanceCashPayStatusEnum.FAILED.getValue(),
                null, null, null, true)).thenReturn(1);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);

        financeUserCashService.pay(param);

        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeBalance(hold.capture());
        assertEquals(0, new BigDecimal("5.30").compareTo(hold.getValue().getAmount()));
        assertEquals("8001:2", hold.getValue().getBizId());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
    }

    private FinanceUserCashAuditParam auditParam(Long id, String remark) {
        FinanceUserCashAuditParam param = new FinanceUserCashAuditParam();
        param.setId(id);
        param.setAuditRemark(remark);
        return param;
    }

    private FinanceUserCashPayFailParam payFailParam(Long id, String reason) {
        FinanceUserCashPayFailParam param = new FinanceUserCashPayFailParam();
        param.setId(id);
        param.setPayFailReason(reason);
        return param;
    }

    private FinanceUserCash cash(Long id, Long roleId, String applyStatus, String payStatus, int payAttempt) {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setId(id);
        cash.setCashNo("WD" + id);
        cash.setUserId(1001L);
        cash.setRoleId(roleId);
        cash.setMoney(new BigDecimal("10.00"));
        cash.setApplyStatus(applyStatus);
        cash.setPayStatus(payStatus);
        cash.setPayAttempt(payAttempt);
        return cash;
    }

    private FinanceUserCash alipayProcessingCash() {
        FinanceUserCash processing = cash(8001L, null, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        processing.setPayeeType("alipay");
        processing.setPayeeAccountNo("user@alipay.com");
        processing.setPayeeAccountName("张三");
        processing.setMoney(new BigDecimal("10.00"));
        processing.setActualMoney(new BigDecimal("9.00"));
        return processing;
    }

    private MemberWalletSnapshot memberWallet() {
        MemberWalletSnapshot wallet = new MemberWalletSnapshot();
        wallet.setId(1001L);
        wallet.setIdentityTag("MEMBER");
        wallet.setBalance(new BigDecimal("10000.00"));
        return wallet;
    }

    private void setUpClientApply(FinanceWithdrawRuleSaveParam.RuleItem rule,
                                  FinancePlatformWithdrawRulesResult platformRules,
                                  String instant) {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse(instant), ZoneId.of("Asia/Shanghai")));
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue()))
                .thenReturn(storeConfig(rule));
        lenient().when(memberWalletApi.getSnapshot(1001L)).thenReturn(memberWallet());
        MemberProfileSnapshot profile = new MemberProfileSnapshot();
        profile.setUserId(1001L);
        lenient().when(memberProfileApi.getSnapshot(1001L)).thenReturn(profile);
        lenient().when(financeUserCashMapper.selectMemberBalanceForUpdate(1001L)).thenReturn(new BigDecimal("10000.00"));
        lenient().when(financeUserCashMapper.decreaseMemberBalance(eq(1001L), any())).thenReturn(1);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platformRules);
    }

    private JSONObject storeConfig(FinanceWithdrawRuleSaveParam.RuleItem rule) {
        JSONObject storeConfig = new JSONObject();
        storeConfig.set("withdrawEnable", "1");
        storeConfig.set("withdrawRules", JSONUtil.parseArray(List.of(rule)));
        return storeConfig;
    }

    private FinanceWithdrawRuleSaveParam.RuleItem withdrawRule() {
        FinanceWithdrawRuleSaveParam.RuleItem rule = new FinanceWithdrawRuleSaveParam.RuleItem();
        rule.setRoleCode("MEMBER");
        rule.setRoleName("普通会员");
        rule.setMinAmount(new BigDecimal("100.00"));
        rule.setFrequencyDays(null);
        rule.setDayMaxAmount(BigDecimal.ZERO);
        rule.setWeekMaxAmount(BigDecimal.ZERO);
        rule.setMonthMaxAmount(BigDecimal.ZERO);
        rule.setDayMaxCount(0);
        rule.setWeekMaxCount(0);
        rule.setMonthMaxCount(0);
        rule.setServiceRate(BigDecimal.ZERO);
        return rule;
    }

    private FinancePlatformWithdrawRulesResult platformRules(BigDecimal dailyTotalCap, String timezone,
                                                             String start, String end) {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setDailyTotalCap(dailyTotalCap);
        rules.setTimezone(timezone);
        FinancePlatformWithdrawRulesResult.TimeWindow window = new FinancePlatformWithdrawRulesResult.TimeWindow();
        window.setStart(start);
        window.setEnd(end);
        rules.setTimeWindows(List.of(window));
        return rules;
    }

    private FinanceUserCashClientApplyParam applyParam(String money) {
        FinanceUserCashClientApplyParam param = new FinanceUserCashClientApplyParam();
        param.setMoney(new BigDecimal(money));
        param.setClientRequestId("req-" + money);
        return param;
    }

    private FinanceUserCash completedCash(Long userId, String payeeType, String accountNo, String finishedAt) {
        FinanceUserCash cash = existingCash("100.00", finishedAt,
                FinanceCashApplyStatusEnum.APPROVED.getValue(), FinanceCashPayStatusEnum.COMPLETED.getValue());
        cash.setUserId(userId);
        cash.setPayeeType(payeeType);
        cash.setPayeeAccountNo(accountNo);
        cash.setPayFinishTime(Date.from(Instant.parse(finishedAt)));
        return cash;
    }

    private FinanceUserCash existingCash(String money, String instant) {
        return existingCash(money, instant, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue());
    }

    private FinanceUserCash existingCash(String money, String instant, String applyStatus, String payStatus) {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setUserId(1001L);
        cash.setMoney(new BigDecimal(money));
        cash.setApplyStatus(applyStatus);
        cash.setPayStatus(payStatus);
        cash.setCreateTime(Date.from(Instant.parse(instant)));
        return cash;
    }
}
