/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.log.support.MemberSignRewardLogStore;
import vip.ql.member.modular.log.td.TdengineRedPacketSignReader;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberSignInPackageCountTest {

    @Mock
    private MemberBalanceLogService memberBalanceLogService;
    @Mock
    private MemberSubsidyLogService memberSubsidyLogService;
    @Mock
    private OrderApi orderApi;
    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;
    @Mock
    private MemberUserExtMapper memberUserExtMapper;
    @Mock
    private MemberSignRewardLogStore signRewardLogStore;

    private MemberSignInSupportApiProvider provider;

    @BeforeEach
    void setUp() {
        provider = new MemberSignInSupportApiProvider();
        ReflectionTestUtils.setField(provider, "memberBalanceLogService", memberBalanceLogService);
        ReflectionTestUtils.setField(provider, "memberSubsidyLogService", memberSubsidyLogService);
        ReflectionTestUtils.setField(provider, "orderApi", orderApi);
        ReflectionTestUtils.setField(provider, "financeMemberSupportApi", financeMemberSupportApi);
        ReflectionTestUtils.setField(provider, "memberUserExtMapper", memberUserExtMapper);
        ReflectionTestUtils.setField(provider, "signRewardLogStore", signRewardLogStore);
    }

    private void stubCounts(long balance, long subsidy) {
        when(signRewardLogStore.countByKey(eq("member_balance_log"), anyString(), anyString(), any(), any(), any(), any()))
                .thenReturn(java.util.Map.of(80785748L, balance));
        when(signRewardLogStore.countByKey(eq("member_subsidy_log"), anyString(), anyString(), any(), any(), any(), any()))
                .thenReturn(java.util.Map.of(80785748L, subsidy));
    }

    @Test
    void countRewardLogsByPackageIdQueriesSignPackageIdAndIgnoresMissingOrderId() {
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(1L);
        param.setSignPackageId(80785748L);
        param.setFromInclusive(new Date());
        param.setToInclusive(new Date());
        stubCounts(1L, 0L);
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)),
                any(), any())).thenReturn(List.of());

        long count = provider.countRewardLogsByPackageId(param);

        assertEquals(1L, count);
        verify(signRewardLogStore).countByKey(eq("member_balance_log"), eq("REWARD"),
                eq(MemberSignRewardLogStore.SIGN_PACKAGE_ID), eq(1L), eq(List.of(80785748L)), any(), any());
    }

    @Test
    void countRewardLogsByPackageIdAddsSubsidyAndCommissionDraws() {
        MemberSignInRewardQueryParam param = packageQuery("pkg-a");
        stubCounts(1L, 2L);
        ShopOrderAllocDetail lottery = new ShopOrderAllocDetail();
        lottery.setRevenueType("FIRST_ORDER_LOTTERY");
        lottery.setAllocRuleId(80785748L);
        lottery.setCreateTime(param.getFromInclusive());
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)),
                eq(param.getFromInclusive()), eq(param.getToInclusive())))
                .thenReturn(List.of(lottery));

        assertEquals(4L, provider.countRewardLogsByPackageId(param));
    }

    @Test
    void countCommissionDrawsUsesScopedLotteryQuery() {
        MemberSignInRewardQueryParam param = packageQuery("pkg-a");
        stubCounts(0L, 0L);
        ShopOrderAllocDetail lottery = new ShopOrderAllocDetail();
        lottery.setRevenueType("FIRST_ORDER_LOTTERY");
        lottery.setAllocRuleId(80785748L);
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)),
                eq(param.getFromInclusive()), eq(param.getToInclusive())))
                .thenReturn(List.of(lottery));

        assertEquals(1L, provider.countRewardLogsByPackageId(param));
        verify(orderApi).listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)),
                eq(param.getFromInclusive()), eq(param.getToInclusive()));
        verify(orderApi, never()).listAllocDetailsByBeneficiaryUserId(any());
    }

    @Test
    void listRewardLogsIncludesSubsidyAndCommissionDraws() {
        MemberSignInRewardQueryParam param = packageQuery("pkg-a");
        MemberSignRewardLogStore.Row balance = new MemberSignRewardLogStore.Row(
                7001L, new BigDecimal("1.00"), "签到红包", param.getFromInclusive());
        MemberSignRewardLogStore.Row subsidy = new MemberSignRewardLogStore.Row(
                7002L, new BigDecimal("2.00"), "抽奖发放", param.getFromInclusive());
        ShopOrderAllocDetail lottery = new ShopOrderAllocDetail();
        lottery.setId(9003L);
        lottery.setAllocAmount(new BigDecimal("3.00"));
        lottery.setCreateTime(param.getFromInclusive());
        lottery.setRemark("首单抽奖 pack:pkg-a seq:1");
        when(signRewardLogStore.list("member_balance_log", "REWARD", MemberSignRewardLogStore.SIGN_PACKAGE_ID,
                1L, 80785748L)).thenReturn(List.of(balance));
        when(signRewardLogStore.list(eq("member_subsidy_log"), anyString(),
                eq(MemberSignRewardLogStore.SIGN_PACKAGE_ID), eq(1L), eq(80785748L))).thenReturn(List.of(subsidy));
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)), any(), any()))
                .thenReturn(List.of(lottery));

        List<MemberSignInRewardLogResult> logs = provider.listRewardLogs(param);

        assertEquals(3, logs.size());
        assertTrue(logs.stream().anyMatch(r -> java.util.Objects.equals(7001L, r.getId())
                && r.getAmount().compareTo(new BigDecimal("1.00")) == 0));
        assertTrue(logs.stream().anyMatch(r -> java.util.Objects.equals(7002L, r.getId())
                && r.getAmount().compareTo(new BigDecimal("2.00")) == 0));
        assertTrue(logs.stream().anyMatch(r -> java.util.Objects.equals(9003L, r.getId())
                && r.getAmount().compareTo(new BigDecimal("3.00")) == 0
                && "COMMISSION".equals(r.getAccount())
                && Integer.valueOf(1).equals(r.getSignedTimes())));
        assertTrue(logs.stream().anyMatch(r -> "BALANCE".equals(r.getAccount())));
        assertTrue(logs.stream().anyMatch(r -> "SUBSIDY".equals(r.getAccount())));
    }

    @Test
    void listRewardLogsFallsBackToMysqlWhenRedPacketChildIsEmpty() {
        TdengineRedPacketSignReader reader = mock(TdengineRedPacketSignReader.class);
        ReflectionTestUtils.setField(provider, "redPacketSignReader", reader);
        when(reader.available()).thenReturn(true);
        when(reader.listByPackage(1L, 80785748L)).thenReturn(List.of());
        MemberSignRewardLogStore.Row balance = new MemberSignRewardLogStore.Row(
                7001L, new BigDecimal("1.00"), "签到红包", new Date());
        when(signRewardLogStore.list("member_balance_log", "REWARD", MemberSignRewardLogStore.SIGN_PACKAGE_ID,
                1L, 80785748L)).thenReturn(List.of(balance));
        when(signRewardLogStore.list(eq("member_subsidy_log"), anyString(),
                eq(MemberSignRewardLogStore.SIGN_PACKAGE_ID), eq(1L), eq(80785748L))).thenReturn(List.of());
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)), any(), any()))
                .thenReturn(List.of());

        List<MemberSignInRewardLogResult> logs = provider.listRewardLogs(packageQuery("pkg-a"));

        assertEquals(1, logs.size());
        assertEquals(7001L, logs.get(0).getId());
        assertEquals("BALANCE", logs.get(0).getAccount());
    }

    @Test
    void listRewardLogsReadsRedPacketChildWhenEnabled() {
        TdengineRedPacketSignReader reader = mock(TdengineRedPacketSignReader.class);
        ReflectionTestUtils.setField(provider, "redPacketSignReader", reader);
        when(reader.available()).thenReturn(true);
        MemberSignInRewardLogResult row = new MemberSignInRewardLogResult();
        row.setId(1007L);
        row.setAccount("BALANCE");
        when(reader.listByPackage(1L, 80785748L)).thenReturn(List.of(row));

        List<MemberSignInRewardLogResult> logs = provider.listRewardLogs(packageQuery("pkg-a"));

        assertEquals(1007L, logs.get(0).getId());
        verify(signRewardLogStore, never()).list(anyString(), anyString(), anyString(), any(), any());
    }

    @Test
    void creditRewardCommissionThrowsWhenNoRoleAndDoesNotInsertAlloc() {
        MemberSignInCreditParam param = new MemberSignInCreditParam();
        param.setUserId(1L);
        param.setAmount(new BigDecimal("1.00"));
        param.setOrderId(1110057120L);
        param.setOrderNo("ono");
        param.setSignPackageId(80785748L);
        param.setIdentityTagSnapshot(MemberIdentityTagEnum.MEMBER.getValue());

        assertThrows(CommonException.class, () -> provider.creditRewardCommission(param));
        verify(orderApi, never()).insertAllocDetail(any());
    }

    @Test
    void creditRewardCommissionKeepsAllocWhenSettleThrows() {
        MemberSignInCreditParam param = commissionParam();
        doThrow(new CommonException("settle failed")).when(financeMemberSupportApi)
                .settleDetail(any(), anyString(), eq(false));

        CommonException ex = assertThrows(CommonException.class, () -> provider.creditRewardCommission(param));

        assertEquals("settle failed", ex.getMessage());
        verify(orderApi).insertAllocDetail(any());
        verify(orderApi, never()).deleteAllocDetail(any());
    }

    @Test
    void creditRewardCommissionReusesExistingDetailForSameBizId() {
        MemberSignInCreditParam param = commissionParam();
        param.setBizId("signin:1:80785748:2");
        ShopOrderAllocDetail existing = new ShopOrderAllocDetail();
        existing.setId(4401L);
        existing.setBizId("signin:1:80785748:2");
        when(orderApi.listFirstOrderLotteryAllocs(eq(1L), eq(List.of(80785748L)), isNull(), isNull()))
                .thenReturn(List.of(existing));

        provider.creditRewardCommission(param);

        verify(orderApi, never()).insertAllocDetail(any());
        verify(financeMemberSupportApi).settleDetail(4401L, "首单抽奖入账", false);
    }

    @Test
    void creditRewardCommissionPrefersProviderWhenWarehouseAlsoActive() {
        MemberUserExt ext = new MemberUserExt();
        ext.setRoleCodesJson("[{\"beneficiaryCode\":\"deliveryWarehouse\",\"status\":\"active\"},"
                + "{\"beneficiaryCode\":\"providerB\",\"status\":\"active\"}]");
        when(memberUserExtMapper.selectById(1L)).thenReturn(ext);
        MemberSignInCreditParam param = commissionParam();
        param.setIdentityTagSnapshot(MemberIdentityTagEnum.WAREHOUSE_CENTER.getValue());
        ArgumentCaptor<ShopOrderAllocDetail> inserted = ArgumentCaptor.forClass(ShopOrderAllocDetail.class);

        provider.creditRewardCommission(param);

        verify(orderApi).insertAllocDetail(inserted.capture());
        assertEquals("providerB", inserted.getValue().getRoleCode());
    }

    @Test
    void creditRewardCommissionDoesNotDeleteWhenSettleSucceeds() {
        MemberSignInCreditParam param = commissionParam();

        provider.creditRewardCommission(param);

        verify(orderApi).insertAllocDetail(any());
        verify(financeMemberSupportApi).settleDetail(any(), eq("首单抽奖入账"), eq(false));
        verify(orderApi, never()).deleteAllocDetail(any());
        verify(orderApi, never()).getAllocDetailById(any());
    }

    private static MemberSignInCreditParam commissionParam() {
        MemberSignInCreditParam param = new MemberSignInCreditParam();
        param.setUserId(1L);
        param.setAmount(new BigDecimal("1.00"));
        param.setOrderId(1110057120L);
        param.setOrderNo("ono");
        param.setSignPackageId(80785748L);
        param.setIdentityTagSnapshot(MemberIdentityTagEnum.ALLIANCE_LEADER.getValue());
        return param;
    }

    private static MemberSignInRewardQueryParam packageQuery(String packageId) {
        MemberSignInRewardQueryParam param = new MemberSignInRewardQueryParam();
        param.setUserId(1L);
        param.setSignPackageId(80785748L);
        Date now = new Date();
        param.setFromInclusive(now);
        param.setToInclusive(now);
        return param;
    }
}
