package vip.ql.member.modular.balance.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferLimitRulesResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberBalanceTransferServiceImplSecurityTest {

    @Mock
    private MemberBalanceTransferMapper transferMapper;
    @Mock
    private MemberUserExtMapper memberUserExtMapper;
    @Mock
    private MemberUserExtService memberUserExtService;
    @Mock
    private MemberBalanceLogService memberBalanceLogService;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;
    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;

    private MemberBalanceTransferServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberBalanceTransferServiceImpl();
        ReflectionTestUtils.setField(service, "baseMapper", transferMapper);
        ReflectionTestUtils.setField(service, "memberUserExtMapper", memberUserExtMapper);
        ReflectionTestUtils.setField(service, "memberUserExtService", memberUserExtService);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", memberBalanceLogService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "financeMemberSupportApi", financeMemberSupportApi);

        FinanceTransferLimitRulesResult transferRules = new FinanceTransferLimitRulesResult();
        transferRules.setSingleLimit(new BigDecimal("50000"));
        transferRules.setDailyLimit(new BigDecimal("200000"));
        transferRules.setMonthlyLimit(new BigDecimal("2000000"));
        when(financeMemberSupportApi.getTransferLimitRules()).thenReturn(transferRules);

        when(transferMapper.selectList(any())).thenReturn(Collections.emptyList());
        when(transferMapper.selectCount(any())).thenReturn(0L);
        when(transferMapper.insert(any())).thenReturn(1);
        when(financeMemberSupportApi.listUserCashByClientIpSince(any(), any())).thenReturn(Collections.emptyList());
        when(memberClientUserMapper.selectById(org.mockito.ArgumentMatchers.<Long>any())).thenReturn(new MemberClientUser());
        when(memberUserExtService.ensureExt(org.mockito.ArgumentMatchers.<Long>any(), eq("-1"))).thenAnswer(invocation ->
                account(invocation.getArgument(0), "100.00"));
        when(memberUserExtMapper.selectByIdForUpdate(101L)).thenReturn(account(101L, "100.00"));
        when(memberUserExtMapper.selectByIdForUpdate(1745156937L)).thenReturn(account(1745156937L, "25.00"));
        when(memberUserExtMapper.debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any())).thenReturn(1);
        when(memberUserExtMapper.creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any())).thenReturn(1);
    }

    @Test
    void blankClientRequestIdIsRejectedBeforeAnyAccountMutation() {
        MemberBalanceTransferParam param = param(101L, 1745156937L, "10.00", " ");

        CommonException ex = assertThrows(CommonException.class, () -> service.transfer(param, null));

        assertEquals("clientRequestId不能为空", ex.getMessage());
        verify(memberUserExtMapper, never()).selectByIdForUpdate(org.mockito.ArgumentMatchers.<Long>any());
        verify(memberUserExtMapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(transferMapper, never()).insert(any());
    }

    @Test
    void clientOperatorOverridesForgedFromUserId() {
        MemberBalanceTransferParam param = param(506816896L, 1745156937L, "10.00", "request-idor");

        MemberBalanceTransfer result = service.transfer(param, "101");

        assertEquals(101L, result.getFromUserId());
        InOrder lockOrder = inOrder(memberUserExtMapper);
        lockOrder.verify(memberUserExtMapper).selectByIdForUpdate(101L);
        lockOrder.verify(memberUserExtMapper).selectByIdForUpdate(1745156937L);
        verify(memberUserExtMapper).debitBalance(101L, new BigDecimal("10.00"));
        verify(memberUserExtMapper, never()).selectByIdForUpdate(506816896L);
        verify(memberUserExtMapper, never()).debitBalance(eq(506816896L), any());
    }

    @Test
    void operatorBoundSelfTransferIsRejectedBeforeAnyAccountMutation() {
        MemberBalanceTransferParam param = param(506816896L, 101L, "10.00", "request-self");

        assertThrows(CommonException.class, () -> service.transfer(param, "101"));

        verify(memberUserExtMapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(memberUserExtMapper, never()).creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void insufficientBalancePersistsRiskRejectionWithoutMutatingAccounts() {
        when(memberUserExtMapper.selectByIdForUpdate(101L)).thenReturn(account(101L, "5.00"));
        MemberBalanceTransferParam param = param(101L, 1745156937L, "10.00", "request-insufficient");

        MemberBalanceTransfer result = service.transfer(param, null);

        assertEquals("RISK_REJECTED", result.getStatus());
        assertEquals("Y", result.getRiskFlag());
        verify(transferMapper).insert(result);
        verify(memberUserExtMapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(memberBalanceLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void concurrentSecondDebitCannotSpendTheSameBalanceTwice() {
        when(memberUserExtMapper.debitBalance(101L, new BigDecimal("80.00"))).thenReturn(1, 0);

        service.transfer(param(101L, 1745156937L, "80.00", "request-1"), null);
        assertThrows(CommonException.class,
                () -> service.transfer(param(101L, 1745156937L, "80.00", "request-2"), null));

        verify(memberUserExtMapper, org.mockito.Mockito.times(2))
                .debitBalance(101L, new BigDecimal("80.00"));
        verify(memberUserExtMapper, org.mockito.Mockito.times(1))
                .creditBalance(1745156937L, new BigDecimal("80.00"));
        verify(transferMapper, org.mockito.Mockito.times(1)).insert(any());
    }

    @Test
    void fixedBalanceTransferFeeDebitsFullAmountAndCreditsNetAmount() {
        FinanceTransferFeeItemResult feeItem = new FinanceTransferFeeItemResult();
        feeItem.setMode("FIXED");
        feeItem.setFixedAmount(new BigDecimal("1.00"));
        FinanceTransferFeeRulesResult feeRules = new FinanceTransferFeeRulesResult();
        feeRules.setBalanceTransfer(feeItem);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(feeRules);

        MemberBalanceTransfer result = service.transfer(
                param(101L, 1745156937L, "10.00", "request-fee"), null);

        verify(memberUserExtMapper).debitBalance(101L, new BigDecimal("10.00"));
        verify(memberUserExtMapper).creditBalance(1745156937L, new BigDecimal("9.00"));
        assertEquals(new BigDecimal("1.00"), ReflectionTestUtils.getField(result, "serviceFee"));
        assertEquals("FIXED", ReflectionTestUtils.getField(result, "feeMode"));
        assertEquals(new BigDecimal("9.00"), ReflectionTestUtils.getField(result, "arriveAmount"));
        assertNotNull(result.getFinishTime());
    }

    @Test
    void creditFailureThrowsBeforeRecordAndLogsSoTransactionCanRollBackDebit() throws Exception {
        when(memberUserExtMapper.creditBalance(1745156937L, new BigDecimal("10.00"))).thenReturn(0);

        assertThrows(CommonException.class,
                () -> service.transfer(param(101L, 1745156937L, "10.00", "request-credit-fail"), null));

        verify(memberUserExtMapper).debitBalance(101L, new BigDecimal("10.00"));
        verify(transferMapper, never()).insert(any());
        verify(memberBalanceLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
        Transactional transactional = MemberBalanceTransferServiceImpl.class
                .getMethod("transfer", MemberBalanceTransferParam.class, String.class)
                .getAnnotation(Transactional.class);
        assertTrue(List.of(transactional.rollbackFor()).contains(Exception.class));
    }

    @Test
    void repeatedIdempotencyKeyReturnsOriginalTransferWithoutSecondDebit() {
        MemberBalanceTransfer existing = new MemberBalanceTransfer();
        existing.setId(3002L);
        existing.setTransferNo("BT-EXISTING");
        existing.setFromUserId(101L);
        existing.setToUserId(1745156937L);
        existing.setAmount(new BigDecimal("10.00"));
        existing.setClientRequestId("same-request");
        existing.setStatus("SUCCESS");
        when(transferMapper.selectOne(any())).thenReturn(existing);

        MemberBalanceTransfer result = service.transfer(
                param(506816896L, 1745156937L, "10.00", "same-request"), "101");

        assertEquals(3002L, result.getId());
        assertEquals("BT-EXISTING", result.getTransferNo());
        assertEquals("same-request", result.getClientRequestId());
        assertEquals("SUCCESS", result.getStatus());
        verify(memberUserExtMapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(memberUserExtMapper, never()).creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(memberUserExtMapper, never()).selectByIdForUpdate(org.mockito.ArgumentMatchers.<Long>any());
        verify(transferMapper, never()).insert(any());
    }

    @Test
    void uniqueIdempotencyConflictIsTranslatedAndLeavesNoLogs() {
        when(transferMapper.insert(any())).thenThrow(new DuplicateKeyException("uk_client_request_id"));

        assertThrows(CommonException.class,
                () -> service.transfer(param(101L, 1745156937L, "10.00", "duplicate-key"), null));

        verify(memberUserExtMapper).debitBalance(101L, new BigDecimal("10.00"));
        verify(memberUserExtMapper).creditBalance(1745156937L, new BigDecimal("10.00"));
        verify(memberBalanceLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
    }

    @Test
    void sameIpAcrossConfiguredNumberOfAccountsCreatesAlertAndFreezesCurrentAccount() {
        FinanceRiskRulesResult rules = new FinanceRiskRulesResult();
        rules.setEnabled(true);
        FinanceRiskRulesResult.RuleItem sameIp = new FinanceRiskRulesResult.RuleItem();
        sameIp.setRuleCode("SAME_IP_MULTI_ACCOUNT");
        sameIp.setRuleName("同IP多账户操作");
        sameIp.setPrimaryValue(new BigDecimal("24"));
        sameIp.setSecondaryValue(new BigDecimal("3"));
        sameIp.setRiskLevel("high");
        sameIp.setAutoAction("FREEZE_ACCOUNT");
        sameIp.setEnabled(true);
        rules.setRules(List.of(sameIp));
        when(financeMemberSupportApi.getRiskRules()).thenReturn(rules);

        MemberBalanceTransfer first = new MemberBalanceTransfer();
        first.setFromUserId(2018424880L);
        MemberBalanceTransfer second = new MemberBalanceTransfer();
        second.setFromUserId(1632102794L);
        MemberBalanceTransfer current = new MemberBalanceTransfer();
        current.setFromUserId(101L);
        when(transferMapper.selectList(any())).thenReturn(List.of(first, second, current));
        MemberClientUser sender = new MemberClientUser();
        sender.setId(101L);
        sender.setUserStatus("ENABLE");
        when(memberClientUserMapper.selectById(101L)).thenReturn(sender);

        MemberBalanceTransferParam param = param(101L, 1745156937L, "10.00", "same-ip-request");
        param.setClientIp("203.0.113.8");
        MemberBalanceTransfer result = service.transfer(param, null);

        assertEquals("Y", result.getRiskFlag());
        assertTrue(result.getRiskReason().contains("同IP多账户操作"));
        assertEquals("DISABLE", sender.getUserStatus());
        verify(financeMemberSupportApi).triggerAlert("TRANSFER", result.getId(), 101L, "high",
                "同IP多账户操作", "SAME_IP_MULTI_ACCOUNT");
        verify(memberClientUserMapper).updateById(sender);
    }

    private MemberBalanceTransferParam param(Long fromUserId, Long toUserId, String amount,
                                               String clientRequestId) {
        MemberBalanceTransferParam param = new MemberBalanceTransferParam();
        param.setFromUserId(fromUserId);
        param.setToUserId(toUserId);
        param.setAmount(new BigDecimal(amount));
        param.setClientRequestId(clientRequestId);
        return param;
    }

    private MemberUserExt account(Long id, String balance) {
        MemberUserExt account = new MemberUserExt();
        account.setId(id);
        account.setTenantId("-1");
        account.setBalance(new BigDecimal(balance));
        return account;
    }
}
