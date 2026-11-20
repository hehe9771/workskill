package vip.ql.pay.modular.channel.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.pay.modular.channel.dto.PayRouteResult;
import vip.ql.pay.modular.channel.entity.PayMerchant;
import vip.ql.pay.modular.channel.entity.PayPluginConfig;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;
import vip.ql.pay.modular.channel.entity.PayRouteMerchantCall;
import vip.ql.pay.modular.channel.entity.PayRouteRule;
import vip.ql.pay.modular.channel.mapper.PayMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayPluginConfigMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantCallMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteMerchantMapper;
import vip.ql.pay.modular.channel.mapper.PayRouteRuleMapper;
import vip.ql.pay.modular.order.entity.PayOrder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PayChannelRoutingServiceTest {

    private PayRouteRuleMapper ruleMapper;
    private PayRouteMerchantMapper routeMerchantMapper;
    private PayRouteMerchantCallMapper routeMerchantCallMapper;
    private PayMerchantMapper merchantMapper;
    private PayPluginConfigMapper pluginConfigMapper;
    private PayQuotaDayService quota;
    private PayChannelRoutingService service;

    @BeforeEach
    void setUp() {
        ruleMapper = mock(PayRouteRuleMapper.class);
        routeMerchantMapper = mock(PayRouteMerchantMapper.class);
        merchantMapper = mock(PayMerchantMapper.class);
        pluginConfigMapper = mock(PayPluginConfigMapper.class);
        quota = mock(PayQuotaDayService.class);
        service = new PayChannelRoutingService();
        ReflectionTestUtils.setField(service, "payRouteRuleMapper", ruleMapper);
        ReflectionTestUtils.setField(service, "payRouteMerchantMapper", routeMerchantMapper);
        routeMerchantCallMapper = mock(PayRouteMerchantCallMapper.class);
        ReflectionTestUtils.setField(service, "payRouteMerchantCallMapper", routeMerchantCallMapper);
        ReflectionTestUtils.setField(service, "payMerchantMapper", merchantMapper);
        ReflectionTestUtils.setField(service, "payPluginConfigMapper", pluginConfigMapper);
        ReflectionTestUtils.setField(service, "payQuotaDayService", quota);

        when(routeMerchantCallMapper.selectByRouteMerchantIdsAndScene(any(), any())).thenReturn(List.of());
        when(routeMerchantCallMapper.incrementSceneCall(anyLong(), any(), anyLong(), any())).thenReturn(1);
        org.mockito.Mockito.clearInvocations(routeMerchantCallMapper);
        when(quota.hasRoom(any(), any(), any(), any(), any())).thenReturn(true);
        when(pluginConfigMapper.selectList(any())).thenReturn(List.of(plugin("any")));
        stubMerchants();
    }

    @Test
    void hasRoutableMerchant_trueWhenRuleCanPick_withoutIncrementingPoll() {
        stubRules(wxRule());

        assertTrue(service.hasRoutableMerchant("WECHAT", "MINI_PROGRAM", new BigDecimal("10")));
        verify(routeMerchantCallMapper, never()).incrementSceneCall(anyLong(), any(), anyLong(), any());
    }

    @Test
    void hasRoutableMerchant_falseWhenNoMerchantMatchesAmount() {
        PayRouteRule rule = wxRule();
        rule.setMinAmount(new BigDecimal("100"));
        stubRules(rule);

        assertFalse(service.hasRoutableMerchant("WECHAT", "MINI_PROGRAM", new BigDecimal("10")));
    }

    @Test
    void newExperienceOrderHitsMatchingRule() {
        stubCohortRules();

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null, "NEW", "EXPERIENCE");

        assertEquals(501L, result.getRuleId());
    }

    @Test
    void oldNormalOrderHitsMatchingRule() {
        stubCohortRules();

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null, "OLD", "NORMAL");

        assertEquals(505L, result.getRuleId());
    }

    @Test
    void blankCohortOnlyHitsUnrestrictedRule() {
        stubCohortRules();

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null, null, null);

        assertEquals(504L, result.getRuleId());
    }

    @Test
    void samePriorityPrefersMoreSpecificRule() {
        PayRouteRule both = enabledRule(601L, "LESHUA_WX", "LESHUA", 10);
        both.setUserCohort("NEW");
        both.setOrderKind("EXPERIENCE");
        PayRouteRule userOnly = enabledRule(602L, "WXPAY", "WXPAY", 10);
        userOnly.setUserCohort("NEW");
        when(ruleMapper.selectList(any())).thenReturn(List.of(userOnly, both));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(
                link(6011L, 601L, 301L),
                link(6021L, 602L, 302L)));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null, "NEW", "EXPERIENCE");

        assertEquals(601L, result.getRuleId());
    }

    @Test
    void exhaustedSpecificRuleFallsBackToWiderRule() {
        PayRouteRule specific = enabledRule(701L, "LESHUA_WX", "LESHUA", 20);
        specific.setUserCohort("NEW");
        specific.setOrderKind("EXPERIENCE");
        PayRouteRule wider = enabledRule(702L, "WXPAY", "WXPAY", 10);
        when(ruleMapper.selectList(any())).thenReturn(List.of(specific, wider));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(link(7021L, 702L, 302L)));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null, "NEW", "EXPERIENCE");

        assertEquals(702L, result.getRuleId());
    }

    @Test
    void wechatPrefersHigherPriorityLeshua() {
        stubRules(leshuaRule(), wxRule());

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals("LESHUA_WX", result.getPayPlatform());
        assertEquals(101L, result.getRuleId());
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(201L), eq("H5"));
        verify(routeMerchantMapper, never()).incrementCallCount(any());
        verify(quota, never()).tryReserve(any(), any(), any(), any(), any());
    }

    @Test
    void skipsExhaustedChannelToNextPriority() {
        stubRules(leshuaRule(), wxRule());
        when(quota.hasRoom(eq("-1"), eq("RULE"), eq(101L), any(), any())).thenReturn(false);
        when(quota.hasRoom(eq("-1"), eq("RULE"), eq(102L), any(), any())).thenReturn(true);

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals("WXPAY", result.getPayPlatform());
        assertEquals(102L, result.getRuleId());
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(202L), eq("H5"));
        verify(routeMerchantMapper, never()).incrementCallCount(any());
        verify(quota, never()).tryReserve(any(), any(), any(), any(), any());
    }

    @Test
    void allExhaustedThrowsUnavailable() {
        stubRules(leshuaRule(), wxRule());
        when(quota.hasRoom(any(), any(), any(), any(), any())).thenReturn(false);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null));
        assertEquals("当前支付通道暂不可用", ex.getMessage());
    }

    @Test
    void explicitPlatformDoesNotFailover() {
        stubRules(leshuaRule(), wxRule());
        when(quota.hasRoom(eq("-1"), eq("RULE"), eq(101L), any(), any())).thenReturn(false);
        when(quota.hasRoom(eq("-1"), eq("RULE"), eq(102L), any(), any())).thenReturn(true);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), "LESHUA_WX"));
        assertEquals("当前支付通道暂不可用", ex.getMessage());
    }

    @Test
    void outsideTimeWindowExcluded() {
        PayRouteRule leshua = leshuaRule();
        leshua.setTimeRuleType(2);
        leshua.setStartTime(LocalTime.of(9, 0, 0));
        leshua.setEndTime(LocalTime.of(22, 0, 0));
        stubRules(leshua, wxRule());
        ReflectionTestUtils.setField(service, "nowSupplier",
                (Supplier<LocalDateTime>) () -> LocalDateTime.of(2026, 9, 1, 23, 0));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals("WXPAY", result.getPayPlatform());
        assertEquals(102L, result.getRuleId());
    }

    @Test
    void wechatNoRulesFallsBackToOfficialWxpay() {
        stubNoRules();
        when(merchantMapper.selectList(any())).thenReturn(mutable(merchant(302L, "WXPAY")));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals("WXPAY", result.getPayPlatform());
        assertEquals(302L, result.getMerchant().getId());
        verify(routeMerchantCallMapper, never()).incrementSceneCall(anyLong(), any(), anyLong(), any());
    }

    @Test
    void wechatNoRulesDoesNotFallbackToLeshua() {
        stubNoRules();
        when(merchantMapper.selectList(any())).thenReturn(mutable(merchant(301L, "LESHUA")));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null));
        assertEquals("当前支付通道暂不可用", ex.getMessage());
    }

    @Test
    void explicitLeshuaNoRulesPicksLeshuaMerchant() {
        stubNoRules();
        when(merchantMapper.selectList(any())).thenReturn(mutable(merchant(301L, "LESHUA")));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), "LESHUA_WX");

        assertEquals("LESHUA_WX", result.getPayPlatform());
        assertEquals(301L, result.getMerchant().getId());
        verify(routeMerchantCallMapper, never()).incrementSceneCall(anyLong(), any(), anyLong(), any());
    }

    @Test
    void officialFallbackSkipsIneligibleAmountThenPicksEligible() {
        stubNoRules();
        PayMerchant ineligible = merchant(303L, "WXPAY");
        ineligible.setWeight(100);
        ineligible.setMaxAmount(new BigDecimal("5"));
        PayMerchant eligible = merchant(304L, "WXPAY");
        eligible.setWeight(1);
        when(merchantMapper.selectList(any())).thenReturn(mutable(ineligible, eligible));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals("WXPAY", result.getPayPlatform());
        assertEquals(304L, result.getMerchant().getId());
    }

    @Test
    void routeUsesSnapshotRuleAndMerchantWithoutPickingAgain() {
        PayRouteRule rule = enabledRule(401L, "LESHUA_WX", "LESHUA", 20);
        rule.setFeeRate(new BigDecimal("0.006"));
        PayMerchant merchant = merchant(402L, "LESHUA");
        merchant.setMchId("channel-mch-1");
        when(ruleMapper.selectById(401L)).thenReturn(rule);
        when(merchantMapper.selectById(402L)).thenReturn(merchant);

        PayOrder order = new PayOrder();
        order.setPayPlatform("LESHUA_WX");
        order.setOrderAmount("10.00");
        order.setRouteRuleId(401L);
        order.setPayMerchantId(402L);

        PayRouteResult result = service.route(order, "LESHUA");

        assertEquals(401L, result.getRuleId());
        assertEquals(402L, result.getMerchant().getId());
        assertEquals("channel-mch-1", result.getMerchant().getMchId());
        assertEquals("LESHUA", result.getPluginCode());
        assertEquals(new BigDecimal("0.006"), result.getFeeRate());
        verifyNoInteractions(routeMerchantMapper);
        verifyNoInteractions(routeMerchantCallMapper);
        verify(ruleMapper, never()).selectList(any());
        verify(merchantMapper, never()).selectList(any());
    }

    @Test
    void routeRejectsDisabledSnapshotWithoutRepicking() {
        PayRouteRule rule = enabledRule(401L, "LESHUA_WX", "LESHUA", 20);
        rule.setStatus(0);
        when(ruleMapper.selectById(401L)).thenReturn(rule);
        when(merchantMapper.selectById(402L)).thenReturn(merchant(402L, "LESHUA"));

        PayOrder order = new PayOrder();
        order.setPayPlatform("LESHUA_WX");
        order.setOrderAmount("10.00");
        order.setRouteRuleId(401L);
        order.setPayMerchantId(402L);

        CommonException ex = assertThrows(CommonException.class, () -> service.route(order, "LESHUA"));

        assertEquals("当前支付通道暂不可用", ex.getMessage());
        verifyNoInteractions(routeMerchantMapper);
        verifyNoInteractions(routeMerchantCallMapper);
        verify(ruleMapper, never()).selectList(any());
        verify(merchantMapper, never()).selectList(any());
    }

    @Test
    void sceneCountsAreIndependent() {
        PayRouteRule rule = enabledRule(101L, "LESHUA_WX", "LESHUA", 20);
        when(ruleMapper.selectList(any())).thenReturn(List.of(rule));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(
                link(201L, 101L, 301L),
                link(203L, 101L, 302L)));
        when(routeMerchantCallMapper.selectByRouteMerchantIdsAndScene(any(), eq("H5")))
                .thenReturn(List.of(sceneCall(201L, "H5", 5L), sceneCall(203L, "H5", 0L)));
        when(routeMerchantCallMapper.selectByRouteMerchantIdsAndScene(any(), eq("MINI_PROGRAM")))
                .thenReturn(List.of(sceneCall(201L, "MINI_PROGRAM", 0L), sceneCall(203L, "MINI_PROGRAM", 5L)));

        PayRouteResult h5 = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);
        PayRouteResult mini = service.routeForMethod("WECHAT", "MINI_PROGRAM", new BigDecimal("10"), null);

        assertEquals(302L, h5.getMerchant().getId());
        assertEquals(301L, mini.getMerchant().getId());
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(203L), eq("H5"));
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(201L), eq("MINI_PROGRAM"));
        verify(routeMerchantMapper, never()).incrementCallCount(any());
    }

    @Test
    void storedTotalCallCountDoesNotAffectScenePick() {
        PayRouteRule rule = enabledRule(101L, "LESHUA_WX", "LESHUA", 20);
        PayRouteMerchant busy = link(201L, 101L, 301L);
        busy.setCallCount(100L);
        PayRouteMerchant idle = link(203L, 101L, 302L);
        idle.setCallCount(0L);
        when(ruleMapper.selectList(any())).thenReturn(List.of(rule));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(busy, idle));
        when(routeMerchantCallMapper.selectByRouteMerchantIdsAndScene(any(), eq("H5")))
                .thenReturn(List.of(sceneCall(201L, "H5", 0L), sceneCall(203L, "H5", 5L)));

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals(301L, result.getMerchant().getId());
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(201L), eq("H5"));
        verify(routeMerchantMapper, never()).incrementCallCount(any());
    }

    @Test
    void blankSceneSharesEmptyBucket() {
        stubRules(leshuaRule());

        service.routeForMethod("WECHAT", null, new BigDecimal("10"), null);
        service.routeForMethod("WECHAT", "   ", new BigDecimal("10"), null);

        verify(routeMerchantCallMapper, org.mockito.Mockito.times(2))
                .incrementSceneCall(anyLong(), eq("-1"), eq(201L), eq(""));
    }

    @Test
    void sceneLongerThan64ThrowsBeforeRouting() {
        CommonException ex = assertThrows(CommonException.class,
                () -> service.routeForMethod("WECHAT", "a".repeat(65), new BigDecimal("10"), null));

        assertEquals("当前支付通道暂不可用", ex.getMessage());
        verifyNoInteractions(ruleMapper);
        verifyNoInteractions(routeMerchantCallMapper);
    }

    @Test
    void randomStrategyStillIncrementsSceneCall() {
        PayRouteRule rule = leshuaRule();
        rule.setRouteStrategy(3);
        stubRules(rule);

        PayRouteResult result = service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null);

        assertEquals(301L, result.getMerchant().getId());
        verify(routeMerchantCallMapper).incrementSceneCall(anyLong(), eq("-1"), eq(201L), eq("H5"));
        verify(routeMerchantMapper, never()).incrementCallCount(any());
    }

    @Test
    void incrementFailureThrowsUnavailable() {
        stubRules(leshuaRule());
        when(routeMerchantCallMapper.incrementSceneCall(anyLong(), any(), anyLong(), any())).thenReturn(0);

        CommonException ex = assertThrows(CommonException.class,
                () -> service.routeForMethod("WECHAT", "H5", new BigDecimal("10"), null));

        assertEquals("当前支付通道暂不可用", ex.getMessage());
    }

    private void stubNoRules() {
        when(ruleMapper.selectList(any())).thenReturn(List.of());
    }

    @SafeVarargs
    private static List<PayMerchant> mutable(PayMerchant... merchants) {
        return new ArrayList<>(List.of(merchants));
    }

    private void stubCohortRules() {
        PayRouteRule experienceNew = enabledRule(501L, "LESHUA_WX", "LESHUA", 10);
        experienceNew.setUserCohort("NEW");
        experienceNew.setOrderKind("EXPERIENCE");
        PayRouteRule normalNew = enabledRule(502L, "WXPAY", "WXPAY", 10);
        normalNew.setUserCohort("NEW");
        normalNew.setOrderKind("NORMAL");
        PayRouteRule experienceOld = enabledRule(503L, "LESHUA_WX", "LESHUA", 10);
        experienceOld.setUserCohort("OLD");
        experienceOld.setOrderKind("EXPERIENCE");
        PayRouteRule fallback = enabledRule(504L, "WXPAY", "WXPAY", 1);
        PayRouteRule normalOld = enabledRule(505L, "WXPAY", "WXPAY", 10);
        normalOld.setUserCohort("OLD");
        normalOld.setOrderKind("NORMAL");
        when(ruleMapper.selectList(any())).thenReturn(List.of(experienceNew, normalNew, experienceOld, fallback, normalOld));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(
                link(5011L, 501L, 301L),
                link(5021L, 502L, 302L),
                link(5031L, 503L, 301L),
                link(5041L, 504L, 302L),
                link(5051L, 505L, 302L)));
    }

    private void stubRules(PayRouteRule... rules) {
        when(ruleMapper.selectList(any())).thenReturn(List.of(rules));
        when(routeMerchantMapper.selectList(any())).thenReturn(List.of(
                link(201L, 101L, 301L),
                link(202L, 102L, 302L)));
    }

    private void stubMerchants() {
        when(merchantMapper.selectById(301L)).thenReturn(merchant(301L, "LESHUA"));
        when(merchantMapper.selectById(302L)).thenReturn(merchant(302L, "WXPAY"));
    }

    private static PayRouteRule leshuaRule() {
        PayRouteRule rule = enabledRule(101L, "LESHUA_WX", "LESHUA", 20);
        rule.setDailyQuota(new BigDecimal("1000"));
        return rule;
    }

    private static PayRouteRule wxRule() {
        PayRouteRule rule = enabledRule(102L, "WXPAY", "WXPAY", 10);
        rule.setDailyQuota(new BigDecimal("1000"));
        return rule;
    }

    private static PayRouteRule enabledRule(Long id, String platform, String pluginCode, int priority) {
        PayRouteRule rule = new PayRouteRule();
        rule.setId(id);
        rule.setTenantId("-1");
        rule.setPayPlatform(platform);
        rule.setPluginCode(pluginCode);
        rule.setPriority(priority);
        rule.setStatus(1);
        rule.setTimeRuleType(1);
        rule.setRouteStrategy(1);
        rule.setFeeRate(BigDecimal.ZERO);
        return rule;
    }

    private static PayRouteMerchant link(Long id, Long ruleId, Long merchantId) {
        PayRouteMerchant link = new PayRouteMerchant();
        link.setId(id);
        link.setRuleId(ruleId);
        link.setMerchantId(merchantId);
        link.setStatus(1);
        link.setWeight(1);
        link.setCallCount(0L);
        return link;
    }

    private static PayRouteMerchantCall sceneCall(Long routeMerchantId, String payScene, long callCount) {
        PayRouteMerchantCall row = new PayRouteMerchantCall();
        row.setRouteMerchantId(routeMerchantId);
        row.setPayScene(payScene);
        row.setCallCount(callCount);
        return row;
    }

    private static PayMerchant merchant(Long id, String pluginCode) {
        PayMerchant merchant = new PayMerchant();
        merchant.setId(id);
        merchant.setTenantId("-1");
        merchant.setPluginCode(pluginCode);
        merchant.setStatus(1);
        return merchant;
    }

    private static PayPluginConfig plugin(String pluginCode) {
        PayPluginConfig config = new PayPluginConfig();
        config.setId(1L);
        config.setPluginCode(pluginCode);
        config.setStatus(1);
        config.setPluginConfig("{}");
        return config;
    }
}
