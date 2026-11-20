/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.commissionadjust.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.auth.api.AuthApi;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.commissionadjust.entity.FinanceCommissionAdjust;
import vip.ql.finance.modular.commissionadjust.enums.FinanceCommissionAdjustDirectionEnum;
import vip.ql.finance.modular.commissionadjust.mapper.FinanceCommissionAdjustMapper;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustIdParam;
import vip.ql.finance.modular.commissionadjust.param.FinanceCommissionAdjustParam;
import vip.ql.finance.modular.commissionadjust.service.FinanceCommissionAdjustService;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.roleaccount.mapper.FinanceRoleFlowMapper;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleResolveService;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.manage.entity.ShopOrder;
import org.dromara.trans.service.impl.TransService;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinanceCommissionAdjustServiceImplTest {

    @Mock
    private FinanceCommissionAdjustMapper financeCommissionAdjustMapper;
    @Mock
    private FinanceRoleResolveService financeRoleResolveService;
    @Mock
    private FinanceRoleAccountService financeRoleAccountService;
    @Mock
    private MemberWalletApi memberWalletApi;
    @Mock
    private FinanceDebtService financeDebtService;
    @Mock
    private OrderApi orderApi;
    @Mock
    private BizRoleMapper bizRoleMapper;
    @Mock
    private FinanceRoleFlowMapper financeRoleFlowMapper;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;
    @Mock
    private TransService transService;
    @Mock
    private AuthApi authApi;

    @InjectMocks
    private FinanceCommissionAdjustServiceImpl service;

    private BizRole role;
    private FinanceRoleAccount account;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(service, "baseMapper", financeCommissionAdjustMapper);

        role = new BizRole();
        role.setId(1L);
        role.setUserId(1001L);
        role.setBeneficiaryCode("providerA");
        role.setStatus("active");

        account = new FinanceRoleAccount();
        account.setId(1L);
        account.setRoleId(1L);
        account.setBalance(new BigDecimal("10"));

        MemberWalletSnapshot snapshot = new MemberWalletSnapshot();
        snapshot.setBalance(new BigDecimal("15"));

        lenient().when(financeRoleResolveService.requireOwnedActiveRole(1001L, 1L)).thenReturn(role);
        lenient().when(financeRoleAccountService.ensureAccount(role)).thenReturn(account);
        lenient().when(memberWalletApi.getSnapshot(1001L)).thenReturn(snapshot);
        lenient().when(financeCommissionAdjustMapper.insert(any(FinanceCommissionAdjust.class))).thenReturn(1);
        lenient().when(financeCommissionAdjustMapper.updateById(any(FinanceCommissionAdjust.class))).thenReturn(1);
        lenient().when(financeDebtService.save(any(FinanceDebt.class))).thenAnswer(invocation -> {
            FinanceDebt debt = invocation.getArgument(0);
            if (debt.getId() == null) {
                debt.setId(1L);
            }
            return true;
        });
    }

    @Test
    void deduct_splitsAcrossRoleBalanceAndDebt_withoutOrder() {
        FinanceCommissionAdjustParam param = baseParam();

        service.deduct(param);

        verify(authApi).validValidCode("", "abcd", "req-1");
        verify(financeRoleAccountService).debit(eq(1L), bdEq("10"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE),
                any(), eq("备注"));
        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals(1001L, walletCaptor.getValue().getUserId());
        assertEquals(0, new BigDecimal("15").compareTo(walletCaptor.getValue().getAmount()));
        assertEquals("备注", walletCaptor.getValue().getRemark());
        ArgumentCaptor<FinanceDebt> debtCaptor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(financeDebtService).save(debtCaptor.capture());
        assertEquals(0, new BigDecimal("25").compareTo(debtCaptor.getValue().getDebtAmount()));
        verify(orderApi, never()).getByOrderNo(any());
        verify(orderApi, never()).insertAllocDetail(any());
    }

    @Test
    void add_withoutOrderNo_onlyCreditsRoleAccount() {
        FinanceCommissionAdjustParam param = baseParam();

        FinanceCommissionAdjust adjust = service.add(param);

        assertNull(adjust.getOrderNo());
        assertNull(adjust.getOrderId());
        assertEquals(FinanceCommissionAdjustDirectionEnum.ADD.getValue(), adjust.getDirection());
        assertEquals(0, new BigDecimal("50").compareTo(adjust.getRoleAmount()));
        verify(financeRoleAccountService).credit(eq(1L), bdEq("50"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE),
                any(), eq("备注"));
        verify(orderApi, never()).getByOrderNo(any());
        verify(orderApi, never()).insertAllocDetail(any());
    }

    @Test
    void add_withBizOrderNo_recordsLinkageWithoutAlloc() {
        FinanceCommissionAdjustParam param = baseParam();
        param.setOrderNo("BIZ202610271827392630");
        when(bizRoleMapper.selectCount(any())).thenReturn(1L);

        FinanceCommissionAdjust adjust = service.add(param);

        assertEquals("BIZ202610271827392630", adjust.getOrderNo());
        assertNull(adjust.getOrderId());
        assertEquals(FinanceCommissionAdjustDirectionEnum.ADD.getValue(), adjust.getDirection());
        verify(financeRoleAccountService).credit(eq(1L), bdEq("50"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE),
                any(), eq("备注"));
        verify(orderApi, never()).getByOrderNo(any());
        verify(orderApi, never()).insertAllocDetail(any());
    }

    @Test
    void add_withBizOrderNo_notFound_fails() {
        FinanceCommissionAdjustParam param = baseParam();
        param.setOrderNo("BIZ209901010000000000404");
        when(bizRoleMapper.selectCount(any())).thenReturn(0L);

        CommonException ex = assertThrows(CommonException.class, () -> service.add(param));

        assertTrue(ex.getMessage().contains("业务单不存在"));
        verify(financeRoleAccountService, never()).credit(any(), any(), any(), any(), any(), any());
        verify(orderApi, never()).getByOrderNo(any());
    }

    @Test
    void deduct_withBizOrderNo_passesTrimmedOrderNoToWalletLog() {
        FinanceCommissionAdjustParam param = baseParam();
        param.setOrderNo(" BIZ202610271827392630 ");
        when(bizRoleMapper.selectCount(any())).thenReturn(1L);

        service.deduct(param);

        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals("BIZ202610271827392630", walletCaptor.getValue().getOrderNo());
        verify(orderApi, never()).getByOrderNo(any());
        verify(orderApi, never()).insertAllocDetail(any());
    }

    @Test
    void deduct_withOrder_insertsFullNegatedAllocAmount() {
        FinanceCommissionAdjustParam param = baseParam();
        param.setOrderNo("O100");
        ShopOrder order = new ShopOrder();
        order.setId(7001L);
        order.setOrderNo("O100");
        when(orderApi.getByOrderNo("O100")).thenReturn(order);

        service.deduct(param);

        verify(financeRoleAccountService).debit(eq(1L), bdEq("10"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE),
                any(), eq("备注"));
        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals(1001L, walletCaptor.getValue().getUserId());
        assertEquals(0, new BigDecimal("15").compareTo(walletCaptor.getValue().getAmount()));
        assertEquals("备注", walletCaptor.getValue().getRemark());
        ArgumentCaptor<FinanceDebt> debtCaptor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(financeDebtService).save(debtCaptor.capture());
        assertEquals(0, new BigDecimal("25").compareTo(debtCaptor.getValue().getDebtAmount()));

        ArgumentCaptor<ShopOrderAllocDetail> allocCaptor = ArgumentCaptor.forClass(ShopOrderAllocDetail.class);
        verify(orderApi, times(1)).insertAllocDetail(allocCaptor.capture());
        assertEquals(0, new BigDecimal("-50").compareTo(allocCaptor.getValue().getAllocAmount()));
    }

    @Test
    void deduct_withoutCaptcha_doesNotMoveMoney() {
        FinanceCommissionAdjustParam param = baseParam();
        param.setValidCode(" ");
        param.setValidCodeReqNo("req-1");

        CommonException ex = assertThrows(CommonException.class, () -> service.deduct(param));

        assertEquals("请输入图形验证码", ex.getMessage());
        verify(authApi, never()).validValidCode(any(), any(), any());
        verify(financeRoleAccountService, never()).debit(any(), any(), any(), any(), any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    void deduct_wrongCaptcha_doesNotMoveMoney() {
        FinanceCommissionAdjustParam param = baseParam();
        doThrow(new RuntimeException("[500] during [POST] to [http://ql-web-app/feign/auth/validValidCode] "
                + "[AuthFeign#validValidCode(String,String,String)]: [{\"code\":400,\"msg\":\"验证码错误\"}]"))
                .when(authApi).validValidCode(eq(""), eq("abcd"), eq("req-1"));

        CommonException ex = assertThrows(CommonException.class, () -> service.deduct(param));

        assertEquals("图形验证码错误", ex.getMessage());
        verify(financeRoleAccountService, never()).debit(any(), any(), any(), any(), any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    void deduct_expiredCaptcha_doesNotMoveMoney() {
        FinanceCommissionAdjustParam param = baseParam();
        doThrow(new CommonException("验证码过期"))
                .when(authApi).validValidCode(eq(""), eq("abcd"), eq("req-1"));

        CommonException ex = assertThrows(CommonException.class, () -> service.deduct(param));

        assertEquals("图形验证码已失效，请刷新后重试", ex.getMessage());
        verify(financeRoleAccountService, never()).debit(any(), any(), any(), any(), any(), any());
    }

    @Test
    void detail_fillsRoleRegionAndBalanceAfter() {
        FinanceCommissionAdjust adjust = new FinanceCommissionAdjust();
        adjust.setId(9001L);
        adjust.setUserId(1001L);
        adjust.setRoleId(1L);
        adjust.setRoleCode("providerA");
        when(financeCommissionAdjustMapper.selectById(9001L)).thenReturn(adjust);

        role.setProvince("浙江省");
        role.setCity("杭州市");
        when(bizRoleMapper.selectBatchIds(any())).thenReturn(java.util.List.of(role));

        FinanceRoleFlow flow = new FinanceRoleFlow();
        flow.setBizType(FinanceCommissionAdjustService.BIZ_TYPE);
        flow.setBizId("9001");
        flow.setAfterBalance(new BigDecimal("60"));
        when(financeRoleFlowMapper.selectList(any())).thenReturn(java.util.List.of(flow));

        FinanceCommissionAdjustIdParam idParam = new FinanceCommissionAdjustIdParam();
        idParam.setId(9001L);

        FinanceCommissionAdjust detail = service.detail(idParam);

        assertEquals("浙江省杭州市", detail.getRoleRegion());
        assertEquals(0, new BigDecimal("60").compareTo(detail.getRoleBalanceAfter()));
    }

    @Test
    void deduct_extraRolesCoverShortfallBeforeMemberBalance() {
        account.setBalance(new BigDecimal("10"));
        stubExtraRole(2L, "40");
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L, 2L, 1L));

        service.deduct(param);

        verify(financeRoleAccountService).debit(eq(1L), bdEq("10"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE), any(), eq("备注"));
        verify(financeRoleAccountService).debit(eq(2L), bdEq("40"),
                eq(FinanceRoleFlowSceneEnum.ADJUST.getValue()),
                eq(FinanceCommissionAdjustService.BIZ_TYPE), any(), eq("备注"));
        verify(financeRoleAccountService, times(1)).debit(eq(2L), any(), any(), any(), any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
        verify(financeDebtService, never()).save(any());
    }

    @Test
    void deduct_extraRolesThenBalanceAndDebt() {
        stubExtraRole(2L, "5");
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L));

        service.deduct(param);

        verify(financeRoleAccountService).debit(eq(1L), bdEq("10"), any(), any(), any(), eq("备注"));
        verify(financeRoleAccountService).debit(eq(2L), bdEq("5"), any(), any(), any(), eq("备注"));
        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals(0, new BigDecimal("15").compareTo(walletCaptor.getValue().getAmount()));
        ArgumentCaptor<FinanceDebt> debtCaptor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(financeDebtService).save(debtCaptor.capture());
        assertEquals(0, new BigDecimal("20").compareTo(debtCaptor.getValue().getDebtAmount()));
    }

    @Test
    void deduct_zeroPrimaryUsesOtherRoleThenBalanceAndDebt() {
        account.setBalance(BigDecimal.ZERO);
        stubExtraRole(2L, "30");
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L));

        service.deduct(param);

        verify(financeRoleAccountService, never()).debit(eq(1L), any(), any(), any(), any(), any());
        verify(financeRoleAccountService).debit(eq(2L), bdEq("30"), any(), any(), any(), eq("备注"));
        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals(0, new BigDecimal("15").compareTo(walletCaptor.getValue().getAmount()));
        ArgumentCaptor<FinanceDebt> debtCaptor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(financeDebtService).save(debtCaptor.capture());
        assertEquals(0, new BigDecimal("5").compareTo(debtCaptor.getValue().getDebtAmount()));

        ArgumentCaptor<FinanceCommissionAdjust> saved = ArgumentCaptor.forClass(FinanceCommissionAdjust.class);
        verify(financeCommissionAdjustMapper, times(2)).insert(saved.capture());
        FinanceCommissionAdjust primary = saved.getAllValues().stream()
                .filter(item -> Long.valueOf(1L).equals(item.getRoleId()))
                .findFirst()
                .orElseThrow();
        FinanceCommissionAdjust extra = saved.getAllValues().stream()
                .filter(item -> Long.valueOf(2L).equals(item.getRoleId()))
                .findFirst()
                .orElseThrow();
        assertEquals(0, new BigDecimal("20").compareTo(primary.getAmount()));
        assertEquals(0, BigDecimal.ZERO.compareTo(primary.getRoleAmount()));
        assertEquals(0, new BigDecimal("30").compareTo(extra.getAmount()));
        assertEquals(0, new BigDecimal("30").compareTo(extra.getRoleAmount()));
    }

    @Test
    void deduct_skipsExtraRoleWithZeroBalance() {
        stubExtraRole(2L, "0");
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L));

        service.deduct(param);

        verify(financeRoleAccountService, never()).debit(eq(2L), any(), any(), any(), any(), any());
        ArgumentCaptor<MemberWalletChangeParam> walletCaptor = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitBalanceAdjust(walletCaptor.capture());
        assertEquals(0, new BigDecimal("15").compareTo(walletCaptor.getValue().getAmount()));
        ArgumentCaptor<FinanceDebt> debtCaptor = ArgumentCaptor.forClass(FinanceDebt.class);
        verify(financeDebtService).save(debtCaptor.capture());
        assertEquals(0, new BigDecimal("25").compareTo(debtCaptor.getValue().getDebtAmount()));
    }

    @Test
    void deduct_ignoresExtraRolesWhenPrimaryCoversAmount() {
        account.setBalance(new BigDecimal("80"));
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L));

        service.deduct(param);

        verify(financeRoleResolveService, never()).requireOwnedActiveRole(1001L, 2L);
        verify(financeRoleAccountService).debit(eq(1L), bdEq("50"), any(), any(), any(), eq("备注"));
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
        verify(financeDebtService, never()).save(any());
    }

    @Test
    void deduct_rejectsExtraRoleOfAnotherUserWithoutMovingMoney() {
        when(financeRoleResolveService.requireOwnedActiveRole(1001L, 2L))
                .thenThrow(new CommonException("无权操作该角色"));
        FinanceCommissionAdjustParam param = baseParam();
        param.setExtraRoleIds(List.of(2L));

        CommonException ex = assertThrows(CommonException.class, () -> service.deduct(param));

        assertEquals("无权操作该角色", ex.getMessage());
        verify(financeCommissionAdjustMapper, never()).insert(any(FinanceCommissionAdjust.class));
        verify(financeRoleAccountService, never()).debit(any(), any(), any(), any(), any(), any());
        verify(memberWalletApi, never()).debitBalanceAdjust(any());
    }

    @Test
    void deduct_withOrder_splitsAllocAcrossSelectedRoles() {
        stubExtraRole(2L, "40");
        FinanceCommissionAdjustParam param = baseParam();
        param.setOrderNo("O100");
        param.setExtraRoleIds(List.of(2L));
        ShopOrder order = new ShopOrder();
        order.setId(7001L);
        order.setOrderNo("O100");
        when(orderApi.getByOrderNo("O100")).thenReturn(order);

        service.deduct(param);

        ArgumentCaptor<ShopOrderAllocDetail> allocCaptor = ArgumentCaptor.forClass(ShopOrderAllocDetail.class);
        verify(orderApi, times(2)).insertAllocDetail(allocCaptor.capture());
        BigDecimal total = allocCaptor.getAllValues().stream()
                .map(ShopOrderAllocDetail::getAllocAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("-50").compareTo(total));
    }

    private void stubExtraRole(Long roleId, String balance) {
        BizRole extra = new BizRole();
        extra.setId(roleId);
        extra.setUserId(1001L);
        extra.setBeneficiaryCode("agentCity");
        extra.setStatus("active");
        FinanceRoleAccount extraAccount = new FinanceRoleAccount();
        extraAccount.setRoleId(roleId);
        extraAccount.setBalance(new BigDecimal(balance));
        when(financeRoleResolveService.requireOwnedActiveRole(1001L, roleId)).thenReturn(extra);
        when(financeRoleAccountService.ensureAccount(extra)).thenReturn(extraAccount);
    }

    private static FinanceCommissionAdjustParam baseParam() {
        FinanceCommissionAdjustParam param = new FinanceCommissionAdjustParam();
        param.setUserId(1001L);
        param.setRoleId(1L);
        param.setAmount(new BigDecimal("50"));
        param.setRemark("备注");
        param.setValidCode("abcd");
        param.setValidCodeReqNo("req-1");
        return param;
    }

    private static BigDecimal bdEq(String v) {
        return org.mockito.ArgumentMatchers.argThat(actual ->
                actual != null && actual.compareTo(new BigDecimal(v)) == 0);
    }
}
