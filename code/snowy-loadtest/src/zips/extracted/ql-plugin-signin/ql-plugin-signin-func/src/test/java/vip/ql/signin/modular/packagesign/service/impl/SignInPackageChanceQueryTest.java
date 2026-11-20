package vip.ql.signin.modular.packagesign.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.signin.api.SignInSupport;
import vip.ql.signin.api.param.SignInChancePageParam;
import vip.ql.signin.api.result.SignInChanceItemResult;
import vip.ql.signin.api.result.SignInChanceSummaryResult;
import vip.ql.signin.api.result.SignInRules;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;

import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInPackageChanceQueryTest {

    private SignInPackageServiceImpl service;
    private MemberFirstOrderSignService firstOrderSignService;
    private SignInSupport signInSupport;

    @BeforeEach
    void setUp() {
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberFirstOrderSign.class);
        service = new SignInPackageServiceImpl();
        firstOrderSignService = mock(MemberFirstOrderSignService.class);
        signInSupport = mock(SignInSupport.class);
        ReflectionTestUtils.setField(service, "firstOrderSignService", firstOrderSignService);
        ReflectionTestUtils.setField(service, "signInSupport", signInSupport);
    }

    @Test
    void summaryChanceAggregatesActivePackages() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(2);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                activeSign(4467797248597L, 565412099846994L, 5, 2),
                activeSign(4467797248598L, 565412099846995L, 3, 1)));
        when(signInSupport.countRewardLogsByPackageIds(eq(4547896799571L), any(), any(), any()))
                .thenReturn(Map.of(4467797248597L, 1L, 4467797248598L, 2L));

        SignInChanceSummaryResult result = service.summaryChance(4547896799571L);

        assertEquals(8, result.getTotalChance());
        assertEquals(3, result.getUsedChance());
        assertEquals(5, result.getRemainingChance());
        assertEquals(4, result.getTodayChance());
        assertEquals(3, result.getTodayUsedChance());
        assertEquals(1, result.getTodayRemainingChance());
        assertEquals(2, result.getOrderCount());
        assertTrue(result.getZones() != null && !result.getZones().isEmpty());
        int zoneRemaining = result.getZones().stream().mapToInt(z -> z.getRemainingChance()).sum();
        assertEquals(result.getRemainingChance(), zoneRemaining);
    }

    @Test
    void summaryChanceSumsValidOrdersAndKeepsRemainingOnActiveOnly() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(2);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.list(any(LambdaQueryWrapper.class))).thenReturn(List.of(
                sign(4467797248597L, 565412099846994L, "ACTIVE", 5, 2),
                sign(4467797248598L, 565412099846995L, "COMPLETED", 3, 3),
                sign(4467797248599L, 565412099846996L, "CANCELLED", 4, 1)));
        when(signInSupport.countRewardLogsByPackageIds(
                eq(4547896799571L), any(), any(Date.class), any(Date.class)))
                .thenReturn(Map.of(4467797248597L, 1L));

        SignInChanceSummaryResult result = service.summaryChance(4547896799571L);

        assertEquals(8, result.getTotalChance());
        assertEquals(5, result.getUsedChance());
        assertEquals(3, result.getRemainingChance());
        assertEquals(3, result.getOrderCount());
        assertEquals(2, result.getTodayChance());
        assertEquals(1, result.getTodayUsedChance());
        assertEquals(1, result.getTodayRemainingChance());
        ArgumentCaptor<LambdaQueryWrapper<MemberFirstOrderSign>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(firstOrderSignService).list(wrapperCaptor.capture());
        wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(!wrapperCaptor.getValue().getParamNameValuePairs().containsValue("ACTIVE"));
    }

    @Test
    void pageMapsInvalidFilterToCancelled() {
        Page<MemberFirstOrderSign> emptyPage = new Page<>(1, 10, 0);
        emptyPage.setRecords(List.of());
        when(firstOrderSignService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(emptyPage);
        when(signInSupport.getRules()).thenReturn(new SignInRules());
        SignInChancePageParam param = new SignInChancePageParam();
        param.setStatus("INVALID");

        service.pageChance(4547896799571L, param);

        ArgumentCaptor<LambdaQueryWrapper<MemberFirstOrderSign>> wrapperCaptor =
                ArgumentCaptor.forClass(LambdaQueryWrapper.class);
        verify(firstOrderSignService).page(any(Page.class), wrapperCaptor.capture());
        wrapperCaptor.getValue().getCustomSqlSegment();
        assertTrue(wrapperCaptor.getValue().getParamNameValuePairs().containsValue("CANCELLED"));
    }

    @Test
    void pageZerosTodayFieldsAndSkipsRewardCountsForNonActivePackages() {
        Page<MemberFirstOrderSign> signPage = new Page<>(1, 10, 2);
        signPage.setRecords(List.of(
                sign(4467797248597L, 565412099846994L, "COMPLETED", 3, 3),
                sign(4467797248598L, 565412099846995L, "CANCELLED", 4, 1)));
        when(firstOrderSignService.page(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(signPage);
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(2);
        when(signInSupport.getRules()).thenReturn(rules);
        when(signInSupport.findOrderNos(any())).thenReturn(Map.of(565412099846994L, "NO1", 565412099846995L, "NO2"));

        Page<SignInChanceItemResult> result = service.pageChance(4547896799571L, new SignInChancePageParam());

        assertEquals(2, result.getRecords().size());
        for (SignInChanceItemResult item : result.getRecords()) {
            assertEquals(0, item.getRemainingChance());
            assertEquals(0, item.getDailyChance());
            assertEquals(0, item.getTodayUsedChance());
            assertEquals(0, item.getTodayRemainingChance());
        }
        verify(signInSupport, never()).countRewardLogs(eq(4547896799571L), any(), any(), any());
        verify(signInSupport, never()).countRewardLogsByOrderIds(eq(4547896799571L), any(), any(), any());
        verify(signInSupport, never()).countRewardLogsByPackageIds(eq(4547896799571L), any(), any(), any());
    }

    @Test
    void detailRejectsOtherUser() {
        MemberFirstOrderSign sign = activeSign(4467797248597L, 565412099846994L, 3, 1);
        sign.setUserId(228362136L);
        when(firstOrderSignService.getById(902469599L)).thenReturn(sign);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.detailChance(4547896799571L, 4467797248597L));

        assertTrue(exception.getMessage().contains("无权") || exception.getMessage().contains("不存在"));
    }

    @Test
    void todayRemainingChanceIsLimitedByDailyAndTotalRemaining() {
        SignInRules rules = new SignInRules();
        rules.setDailySignLimit(3);
        when(signInSupport.getRules()).thenReturn(rules);
        when(firstOrderSignService.list(any(LambdaQueryWrapper.class)))
                .thenReturn(List.of(activeSign(4467797248597L, 565412099846994L, 2, 1)));
        when(signInSupport.countRewardLogsByPackageIds(
                eq(4547896799571L), any(), any(Date.class), any(Date.class)))
                .thenReturn(Map.of(4467797248597L, 1L));

        SignInChanceSummaryResult result = service.summaryChance(4547896799571L);

        assertEquals(3, result.getTodayChance());
        assertEquals(1, result.getTodayUsedChance());
        assertEquals(1, result.getTodayRemainingChance());
    }

    private static MemberFirstOrderSign activeSign(Long id, Long orderId, int total, int used) {
        return sign(id, orderId, "ACTIVE", total, used);
    }

    private static MemberFirstOrderSign sign(
            Long id, Long orderId, String status, int total, int used) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(id);
        sign.setUserId(836031825L);
        sign.setOrderId(orderId);
        sign.setStatus(status);
        sign.setTotalSignTimes(total);
        sign.setSignedTimes(used);
        sign.setCreateTime(new Date());
        return sign;
    }
}
