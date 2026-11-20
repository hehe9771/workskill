/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.rechargefund.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundLogPageParam;
import vip.ql.member.modular.rechargefund.param.MemberRechargeFundTransferParam;
import vip.ql.member.modular.rechargefund.result.MemberRechargeFundRecordResult;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MemberRechargeFundServiceImplTest {

    @Mock
    private MemberUserExtMapper extMapper;
    @Mock
    private MemberRechargeFundLogService logs;
    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;
    @Mock
    private FinanceTransferFeeRulesResult rules;
    @Mock
    private MemberClientUserMapper clientUserMapper;
    @Mock
    private MemberUserIdResolveSupport memberUserIdResolveSupport;

    private MemberRechargeFundServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberRechargeFundServiceImpl();
        ReflectionTestUtils.setField(service, "extMapper", extMapper);
        ReflectionTestUtils.setField(service, "logs", logs);
        ReflectionTestUtils.setField(service, "financeMemberSupportApi", financeMemberSupportApi);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", clientUserMapper);
    }

    @Test
    void debitThrowsWhenCasMisses() {
        when(extMapper.debitRechargeCredit(7L, new BigDecimal("3.00"))).thenReturn(0);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("3.00"));
        param.setBizId("B1");
        CommonException ex = assertThrows(CommonException.class,
                () -> service.debit(param, MemberRechargeFundSceneEnum.CONSUME, "下单"));
        assertEquals("充值金不足", ex.getMessage());
        verify(logs, never()).appendLog(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void duplicateBizIdDoesNotDebitAgain() {
        when(logs.exists("CONSUME", "B1")).thenReturn(true);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("3.00"));
        param.setBizId("B1");
        service.debit(param, MemberRechargeFundSceneEnum.CONSUME, "下单");
        verify(extMapper, never()).debitRechargeCredit(any(), any());
    }

    @Test
    void creditCallsCreditOnceAndAppendsPositiveAmount() {
        MemberUserExt ext = new MemberUserExt();
        ext.setRechargeCredit(new BigDecimal("10.00"));
        ext.setTenantId("t1");
        when(extMapper.selectByIdForUpdate(7L)).thenReturn(ext);
        when(extMapper.creditRechargeCredit(7L, new BigDecimal("2.50"))).thenReturn(1);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("2.50"));
        param.setBizId("B2");
        service.credit(param, MemberRechargeFundSceneEnum.RECHARGE, "充值");
        verify(extMapper, times(1)).creditRechargeCredit(7L, new BigDecimal("2.50"));
        verify(logs).appendLog(eq(7L), eq("t1"), eq(0), eq("RECHARGE"), eq(new BigDecimal("2.50")),
                eq(new BigDecimal("12.50")), eq("充值"), any(), any(), any(), eq("B2"), any());
    }

    @Test
    void scaleGreaterThanTwoRejectsBeforeMapper() {
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("1.001"));
        param.setBizId("B1");
        CommonException ex = assertThrows(CommonException.class,
                () -> service.debit(param, MemberRechargeFundSceneEnum.CONSUME, "下单"));
        assertEquals("金额无效", ex.getMessage());
        verifyNoInteractions(extMapper);
    }

    @Test
    void adminAdjustThrowsWhenBizIdTakenByWithdrawAfterLock() {
        when(extMapper.selectByIdForUpdate(7L)).thenReturn(new MemberUserExt());
        when(logs.exists("ADJUST", "W1")).thenReturn(false);
        when(logs.exists("WITHDRAW", "W1")).thenReturn(true);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("5.00"));
        param.setBizId("W1");
        CommonException ex = assertThrows(CommonException.class, () -> service.adminAdjust(param));
        assertEquals("调账业务号与提现单冲突", ex.getMessage());
        InOrder order = inOrder(extMapper, logs);
        order.verify(extMapper).selectByIdForUpdate(7L);
        order.verify(logs).exists("ADJUST", "W1");
        order.verify(logs).exists("WITHDRAW", "W1");
        verify(extMapper, never()).creditRechargeCredit(any(), any());
    }

    @Test
    void debitLocksAccountBeforeExists() {
        when(extMapper.debitRechargeCredit(7L, new BigDecimal("3.00"))).thenReturn(1);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("3.00"));
        param.setBizId("B1");
        service.debit(param, MemberRechargeFundSceneEnum.CONSUME, "下单");
        InOrder order = inOrder(extMapper, logs);
        order.verify(extMapper).selectByIdForUpdate(7L);
        order.verify(logs).exists("CONSUME", "B1");
    }

    @Test
    void freezeRevivesVoidedLogInsteadOfAppending() {
        MemberUserExt ext = new MemberUserExt();
        ext.setRechargeCredit(new BigDecimal("50.00"));
        ext.setTenantId("t1");
        when(extMapper.selectByIdForUpdate(7L)).thenReturn(ext);
        when(extMapper.freezeRechargeCredit(7L, new BigDecimal("29.80"))).thenReturn(1);
        when(logs.reviveVoided(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(true);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("29.80"));
        param.setBizId("9-RC-HOLD-1");
        param.setScene(MemberRechargeFundSceneEnum.ORDER_HOLD.getValue());
        service.freeze(param);
        verify(logs).reviveVoided(eq(7L), eq("t1"), eq(0), eq("ORDER_HOLD"), eq(new BigDecimal("-29.80")),
                eq(new BigDecimal("20.20")), any(), any(), any(), any(), eq("9-RC-HOLD-1"), any());
        verify(logs, never()).appendLog(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any());
    }

    @Test
    void freezeAppendsWhenNoVoidedLog() {
        MemberUserExt ext = new MemberUserExt();
        ext.setRechargeCredit(new BigDecimal("50.00"));
        ext.setTenantId("t1");
        when(extMapper.selectByIdForUpdate(7L)).thenReturn(ext);
        when(extMapper.freezeRechargeCredit(7L, new BigDecimal("29.80"))).thenReturn(1);
        when(logs.reviveVoided(any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any(), any()))
                .thenReturn(false);
        MemberWalletChangeParam param = new MemberWalletChangeParam();
        param.setUserId(7L);
        param.setAmount(new BigDecimal("29.80"));
        param.setBizId("9-RC-HOLD-2");
        param.setScene(MemberRechargeFundSceneEnum.ORDER_HOLD.getValue());
        service.freeze(param);
        verify(logs).appendLog(eq(7L), eq("t1"), eq(0), eq("ORDER_HOLD"), eq(new BigDecimal("-29.80")),
                eq(new BigDecimal("20.20")), any(), any(), any(), any(), eq("9-RC-HOLD-2"), any());
    }

    @Test
    void transferRejectsSelfAndClosedSwitch() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);
        when(rules.rechargeCreditTransferEnabled()).thenReturn(false);
        CommonException closed = assertThrows(CommonException.class, () -> service.transfer(1L, paramTo(2L, "10")));
        assertEquals("充值金暂不可互转", closed.getMessage());
        when(rules.rechargeCreditTransferEnabled()).thenReturn(true);
        CommonException self = assertThrows(CommonException.class, () -> service.transfer(1L, paramTo(1L, "10")));
        assertEquals("不能转给自己", self.getMessage());
        verify(extMapper, never()).debitRechargeCredit(any(), any());
        verify(extMapper, never()).creditRechargeCredit(any(), any());
    }

    @Test
    void transferRejectsMissingTarget() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);
        when(rules.rechargeCreditTransferEnabled()).thenReturn(true);
        when(clientUserMapper.selectById(2L)).thenReturn(null);
        CommonException missing = assertThrows(CommonException.class, () -> service.transfer(1L, paramTo(2L, "10")));
        assertEquals("用户不存在", missing.getMessage());
        verify(extMapper, never()).selectByIdForUpdate(any());
        verify(extMapper, never()).debitRechargeCredit(any(), any());
    }

    @Test
    void transferMovesSameAmountWithSharedBizId() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);
        when(rules.rechargeCreditTransferEnabled()).thenReturn(true);
        MemberClientUser target = new MemberClientUser();
        target.setId(2L);
        target.setPhone("13800138000");
        when(clientUserMapper.selectById(2L)).thenReturn(target);
        when(extMapper.debitRechargeCredit(1L, new BigDecimal("10"))).thenReturn(1);
        when(extMapper.creditRechargeCredit(2L, new BigDecimal("10"))).thenReturn(1);
        MemberRechargeFundTransferParam param = paramTo(2L, "10");
        param.setToPhone("13800138000");
        param.setClientRequestId("req-1");

        service.transfer(1L, param);

        InOrder order = inOrder(extMapper, logs);
        order.verify(extMapper).selectByIdForUpdate(1L);
        order.verify(logs).exists("TRANSFER_OUT", "1:req-1");
        order.verify(extMapper).debitRechargeCredit(1L, new BigDecimal("10"));
        order.verify(extMapper).selectByIdForUpdate(2L);
        order.verify(logs).exists("TRANSFER_IN", "1:req-1");
        order.verify(extMapper).creditRechargeCredit(2L, new BigDecimal("10"));
        verify(logs).appendLog(eq(1L), any(), eq(0), eq("TRANSFER_OUT"), eq(new BigDecimal("-10")),
                any(), any(), any(), any(), any(), eq("1:req-1"), any());
        verify(logs).appendLog(eq(2L), any(), eq(0), eq("TRANSFER_IN"), eq(new BigDecimal("10")),
                any(), any(), any(), any(), any(), eq("1:req-1"), any());
    }

    @Test
    void transferRejectsMismatchedPhoneBeforeDebit() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);
        when(rules.rechargeCreditTransferEnabled()).thenReturn(true);
        MemberClientUser target = new MemberClientUser();
        target.setId(2L);
        target.setPhone("13800138000");
        when(clientUserMapper.selectById(2L)).thenReturn(target);
        MemberRechargeFundTransferParam param = paramTo(2L, "10");
        param.setToPhone("13900139000");

        CommonException mismatch = assertThrows(CommonException.class, () -> service.transfer(1L, param));
        assertEquals("用户编号与手机号不匹配", mismatch.getMessage());
        verify(extMapper, never()).selectByIdForUpdate(any());
        verify(extMapper, never()).debitRechargeCredit(any(), any());
    }

    @Test
    void transferAcceptsPhoneWithCountryCode() {
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);
        when(rules.rechargeCreditTransferEnabled()).thenReturn(true);
        MemberClientUser target = new MemberClientUser();
        target.setId(2L);
        target.setPhone("+86 138-0013-8000");
        target.setCid(10086);
        when(clientUserMapper.selectById(2L)).thenReturn(target);
        when(extMapper.debitRechargeCredit(1L, new BigDecimal("10"))).thenReturn(1);
        when(extMapper.creditRechargeCredit(2L, new BigDecimal("10"))).thenReturn(1);
        MemberRechargeFundTransferParam param = paramTo(2L, "10");
        param.setToPhone("13800138000");
        param.setClientRequestId("req-phone");

        service.transfer(1L, param);

        verify(extMapper).debitRechargeCredit(1L, new BigDecimal("10"));
        verify(extMapper).creditRechargeCredit(2L, new BigDecimal("10"));
        verify(logs).appendLog(eq(1L), any(), eq(0), eq("TRANSFER_OUT"), eq(new BigDecimal("-10")),
                any(), any(), eq("转给用户 10086"), any(), any(), eq("1:req-phone"), any());
    }

    @Test
    void transferOutPageShowsPayeeCodeFromTheInboundLog() {
        ReflectionTestUtils.setField(service, "memberUserIdResolveSupport", memberUserIdResolveSupport);
        MemberRechargeFundLog outbound = new MemberRechargeFundLog();
        outbound.setId(11L);
        outbound.setScene("TRANSFER_OUT");
        outbound.setBizId("1:req");
        outbound.setAmount(new BigDecimal("-11.00"));
        outbound.setUserId(1L);
        Page<MemberRechargeFundLog> source = new Page<>(1, 20, 1);
        source.setRecords(List.of(outbound));
        when(logs.clientPage(eq(1L), any())).thenReturn(source);
        MemberRechargeFundLog inbound = new MemberRechargeFundLog();
        inbound.setBizId("1:req");
        inbound.setUserId(2L);
        inbound.setScene("TRANSFER_IN");
        when(logs.listBySceneAndBizIds(eq("TRANSFER_IN"), eq(List.of("1:req")))).thenReturn(List.of(inbound));
        when(memberUserIdResolveSupport.mapCidByLongIds(any())).thenReturn(Map.of(2L, 10086));

        Page<MemberRechargeFundRecordResult> page = service.page(1L, new MemberRechargeFundLogPageParam());

        assertEquals("10086", page.getRecords().get(0).getCounterpartyCode());
    }

    @Test
    void transferInPageShowsTransferorCodeFromTheOutboundLog() {
        ReflectionTestUtils.setField(service, "memberUserIdResolveSupport", memberUserIdResolveSupport);
        MemberRechargeFundLog inbound = new MemberRechargeFundLog();
        inbound.setId(12L);
        inbound.setScene("TRANSFER_IN");
        inbound.setBizId("1:req");
        inbound.setAmount(new BigDecimal("11.00"));
        inbound.setUserId(2L);
        Page<MemberRechargeFundLog> source = new Page<>(1, 20, 1);
        source.setRecords(List.of(inbound));
        when(logs.clientPage(eq(2L), any())).thenReturn(source);
        MemberRechargeFundLog outbound = new MemberRechargeFundLog();
        outbound.setBizId("1:req");
        outbound.setUserId(1L);
        outbound.setScene("TRANSFER_OUT");
        when(logs.listBySceneAndBizIds(eq("TRANSFER_OUT"), eq(List.of("1:req")))).thenReturn(List.of(outbound));
        when(memberUserIdResolveSupport.mapCidByLongIds(any())).thenReturn(Map.of(1L, 10001));

        Page<MemberRechargeFundRecordResult> page = service.page(2L, new MemberRechargeFundLogPageParam());

        assertEquals("10001", page.getRecords().get(0).getCounterpartyCode());
    }

    private MemberRechargeFundTransferParam paramTo(Long toUserId, String amount) {
        MemberRechargeFundTransferParam param = new MemberRechargeFundTransferParam();
        param.setToUserId(toUserId);
        param.setAmount(new BigDecimal(amount));
        return param;
    }
}
