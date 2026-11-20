package vip.ql.member.modular.refundfund.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.rechargefund.enums.MemberRechargeFundSceneEnum;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundService;
import vip.ql.member.modular.refundfund.param.MemberRefundFundConvertParam;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberRefundFundServiceImplTest {

    @Mock
    private MemberUserExtService memberUserExtService;
    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;
    @Mock
    private MemberBalanceTransferMapper memberBalanceTransferMapper;
    @Mock
    private MemberRechargeFundService memberRechargeFundService;

    private MemberRefundFundServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberRefundFundServiceImpl();
        ReflectionTestUtils.setField(service, "memberUserExtService", memberUserExtService);
        ReflectionTestUtils.setField(service, "financeMemberSupportApi", financeMemberSupportApi);
        ReflectionTestUtils.setField(service, "memberBalanceTransferMapper", memberBalanceTransferMapper);
        ReflectionTestUtils.setField(service, "memberRechargeFundService", memberRechargeFundService);

        when(memberBalanceTransferMapper.selectOne(any())).thenReturn(null);
        when(memberBalanceTransferMapper.insert(any())).thenReturn(1);
        when(memberUserExtService.ensureExt(org.mockito.ArgumentMatchers.<Long>any(), eq("-1"))).thenReturn(account(1L, "200.00"));
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(exchangeRules("1", 2, "0", "0"));
    }

    @Test
    void convertAtParityDebitsPrincipalCreditsPrincipalAndWritesExchangeSnapshot() {
        String transferId = service.convertToBalance(1L, param("100", "req-exchange-parity"));

        ArgumentCaptor<BigDecimal> debitAmt = ArgumentCaptor.forClass(BigDecimal.class);
        verify(memberUserExtService).debitRefundCredit(eq(1L), debitAmt.capture(),
                eq(MemberRefundFundSceneEnum.CONVERT_OUT.getValue()), any(), any(),
                eq("req-exchange-parity"), any());
        assertEquals(0, new BigDecimal("100").compareTo(debitAmt.getValue()));

        ArgumentCaptor<BigDecimal> creditAmt = ArgumentCaptor.forClass(BigDecimal.class);
        verify(memberUserExtService).creditBalancePlain(eq(1L), creditAmt.capture(),
                eq(MemberBalanceSceneEnum.REFUND_FUND_CONVERT.getValue()), any(), any(), any());
        assertEquals(0, new BigDecimal("100").compareTo(creditAmt.getValue()));

        ArgumentCaptor<MemberBalanceTransfer> cap = ArgumentCaptor.forClass(MemberBalanceTransfer.class);
        verify(memberBalanceTransferMapper).insert(cap.capture());
        MemberBalanceTransfer transfer = cap.getValue();
        assertEquals(transferId, String.valueOf(transfer.getId()));
        assertEquals("REFUND_FUND", transfer.getTransferType());
        assertEquals("SUCCESS", transfer.getStatus());
        assertEquals(1L, transfer.getFromUserId());
        assertEquals(1L, transfer.getToUserId());
        assertEquals(0, BigDecimal.ZERO.compareTo(transfer.getServiceFee()));
        assertEquals("EXCHANGE", transfer.getFeeMode());
        assertEquals(0, BigDecimal.ONE.compareTo(transfer.getExchangeRate()));
        assertEquals(Integer.valueOf(2), transfer.getExchangeScale());
        assertEquals(0, new BigDecimal("100.00").compareTo(transfer.getArriveAmount()));
        assertEquals(0, new BigDecimal("100").compareTo(transfer.getAmount()));
        assertEquals("req-exchange-parity", transfer.getClientRequestId());
    }

    @Test
    void convertToRechargeUsesItsOwnExchangeRule() {
        FinanceTransferFeeRulesResult rules = exchangeRules("0.5", 2, "0", "0");
        FinanceTransferFeeItemResult recharge = new FinanceTransferFeeItemResult();
        recharge.setMinAmount(new BigDecimal("1"));
        recharge.setMaxAmount(new BigDecimal("500"));
        rules.setRefundGoldToRecharge(recharge);
        rules.setRefundToRechargeRate(new BigDecimal("0.95"));
        rules.setRefundToRechargeScale(2);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);

        service.convertToRecharge(1L, param("10", "req-recharge-rate"));

        ArgumentCaptor<BigDecimal> creditAmt = ArgumentCaptor.forClass(BigDecimal.class);
        verify(memberRechargeFundService).change(eq(1L), eq(MemberRechargeFundSceneEnum.REFUND_FUND_IN),
                creditAmt.capture(), eq("req-recharge-rate"), any(), any(), any());
        assertEquals(0, new BigDecimal("9.50").compareTo(creditAmt.getValue()));

        ArgumentCaptor<MemberBalanceTransfer> cap = ArgumentCaptor.forClass(MemberBalanceTransfer.class);
        verify(memberBalanceTransferMapper).insert(cap.capture());
        assertEquals("REFUND_TO_RECHARGE", cap.getValue().getTransferType());
        assertEquals(0, new BigDecimal("0.95").compareTo(cap.getValue().getExchangeRate()));
        assertEquals(0, new BigDecimal("9.50").compareTo(cap.getValue().getArriveAmount()));
    }

    @Test
    void convertTruncatesArrivalUsingConfiguredExchangeRate() {
        when(financeMemberSupportApi.getTransferFeeRules())
                .thenReturn(exchangeRules("0.994", 2, "0", "0"));

        service.convertToBalance(1L, param("10", "req-exchange-truncate"));

        ArgumentCaptor<BigDecimal> creditAmt = ArgumentCaptor.forClass(BigDecimal.class);
        verify(memberUserExtService).creditBalancePlain(eq(1L), creditAmt.capture(),
                eq(MemberBalanceSceneEnum.REFUND_FUND_CONVERT.getValue()), any(), any(), any());
        assertEquals(0, new BigDecimal("9.94").compareTo(creditAmt.getValue()));

        ArgumentCaptor<MemberBalanceTransfer> cap = ArgumentCaptor.forClass(MemberBalanceTransfer.class);
        verify(memberBalanceTransferMapper).insert(cap.capture());
        MemberBalanceTransfer transfer = cap.getValue();
        assertEquals(0, new BigDecimal("9.94").compareTo(transfer.getArriveAmount()));
        assertEquals(0, new BigDecimal("0.994").compareTo(transfer.getExchangeRate()));
        assertEquals(Integer.valueOf(2), transfer.getExchangeScale());
    }

    @Test
    void convertSameClientRequestIdReturnsOriginalWithoutSecondDebit() {
        MemberBalanceTransfer existing = new MemberBalanceTransfer();
        existing.setId(1139231200L);
        existing.setTransferNo("BT-EXISTING");
        existing.setFromUserId(1L);
        existing.setToUserId(1L);
        existing.setAmount(new BigDecimal("100"));
        existing.setClientRequestId("same-request");
        existing.setTransferType("REFUND_FUND");
        existing.setStatus("SUCCESS");
        when(memberBalanceTransferMapper.selectOne(any())).thenReturn(existing);

        String result = service.convertToBalance(1L, param("100", "same-request"));

        assertEquals("1139231200", result);
        verify(memberUserExtService, never()).debitRefundCredit(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
        verify(memberUserExtService, never()).creditBalancePlain(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any());
        verify(memberBalanceTransferMapper, never()).insert(any());
    }

    @Test
    void convertSameClientRequestIdRejectsDifferentAmount() {
        MemberBalanceTransfer existing = new MemberBalanceTransfer();
        existing.setId(1139231200L);
        existing.setFromUserId(1L);
        existing.setAmount(new BigDecimal("100"));
        existing.setTransferType("REFUND_FUND");
        existing.setClientRequestId("same-request-different-amount");
        when(memberBalanceTransferMapper.selectOne(any())).thenReturn(existing);

        CommonException exception = assertThrows(CommonException.class,
                () -> service.convertToBalance(1L, param("99", "same-request-different-amount")));

        assertEquals("重复请求参数不一致", exception.getMessage());
        verify(memberUserExtService, never()).debitRefundCredit(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
    }

    @Test
    void convertDuplicateInsertReturnsConcurrentTransferWithoutMovingMoney() {
        MemberBalanceTransfer existing = new MemberBalanceTransfer();
        existing.setId(1139231201L);
        existing.setFromUserId(1L);
        existing.setAmount(new BigDecimal("100.00"));
        existing.setTransferType("REFUND_FUND");
        existing.setClientRequestId("concurrent-request");
        when(memberBalanceTransferMapper.selectOne(any())).thenReturn(null, null, existing);
        when(memberBalanceTransferMapper.insert(any())).thenThrow(new DuplicateKeyException("duplicate"));

        String result = service.convertToBalance(1L, param("100", "concurrent-request"));

        assertEquals("1139231201", result);
        verify(memberUserExtService, never()).debitRefundCredit(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
        verify(memberUserExtService, never()).creditBalancePlain(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any());
    }

    @Test
    void convertDuplicateInsertRejectsConcurrentTransferWithDifferentAmountWithoutMovingMoney() {
        MemberBalanceTransfer existing = new MemberBalanceTransfer();
        existing.setId(1139231202L);
        existing.setFromUserId(1L);
        existing.setAmount(new BigDecimal("99.00"));
        existing.setTransferType("REFUND_FUND");
        existing.setClientRequestId("concurrent-request-different-amount");
        when(memberBalanceTransferMapper.selectOne(any())).thenReturn(null, null, existing);
        when(memberBalanceTransferMapper.insert(any())).thenThrow(new DuplicateKeyException("duplicate"));

        CommonException exception = assertThrows(CommonException.class,
                () -> service.convertToBalance(1L, param("100", "concurrent-request-different-amount")));

        assertEquals("重复请求参数不一致", exception.getMessage());
        verify(memberUserExtService, never()).debitRefundCredit(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
        verify(memberUserExtService, never()).creditBalancePlain(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any());
    }

    @Test
    void convertRejectsAmountAboveMax() {
        when(financeMemberSupportApi.getTransferFeeRules())
                .thenReturn(exchangeRules("1", 2, "0", "50"));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.convertToBalance(1L, param("100", "req-over-max")));

        assertTrue(ex.getMessage().contains("最多转出金额"));
        verify(memberUserExtService, never()).debitRefundCredit(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
        verify(memberBalanceTransferMapper, never()).insert(any());
    }

    @Test
    void convertRejectsAmountBelowMin() {
        when(financeMemberSupportApi.getTransferFeeRules())
                .thenReturn(exchangeRules("1", 2, "20", "0"));

        CommonException ex = assertThrows(CommonException.class,
                () -> service.convertToBalance(1L, param("10", "req-below-min")));

        assertTrue(ex.getMessage().contains("最低转出金额"));
        verify(memberUserExtService, never()).debitRefundCredit(
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(),
                org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());
        verify(memberBalanceTransferMapper, never()).insert(any());
    }

    @Test
    void convertRejectsInsufficientRefundCredit() {
        doThrow(new CommonException("退款金不足")).when(memberUserExtService)
                .debitRefundCredit(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any());

        CommonException ex = assertThrows(CommonException.class,
                () -> service.convertToBalance(1L, param("100", "req-short")));

        assertTrue(ex.getMessage().contains("退款金不足"));
        verify(memberUserExtService, never()).creditBalancePlain(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any(), any());
        verify(memberBalanceTransferMapper).insert(any());
    }

    private MemberRefundFundConvertParam param(String amount, String clientRequestId) {
        MemberRefundFundConvertParam param = new MemberRefundFundConvertParam();
        param.setAmount(new BigDecimal(amount));
        param.setClientRequestId(clientRequestId);
        return param;
    }

    private FinanceTransferFeeRulesResult exchangeRules(
            String exchangeRate, int exchangeScale, String minAmount, String maxAmount) {
        FinanceTransferFeeItemResult item = new FinanceTransferFeeItemResult();
        item.setMode("RATE");
        item.setRatePercent(BigDecimal.ZERO);
        item.setFixedAmount(BigDecimal.ZERO);
        item.setMinAmount(new BigDecimal(minAmount));
        item.setMaxAmount(new BigDecimal(maxAmount));
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setRefundGoldToBalance(item);
        rules.setRefundToBalanceRate(new BigDecimal(exchangeRate));
        rules.setRefundToBalanceScale(exchangeScale);
        return rules;
    }

    private MemberUserExt account(Long id, String refundCredit) {
        MemberUserExt ext = new MemberUserExt();
        ext.setId(id);
        ext.setTenantId("-1");
        ext.setRefundCredit(new BigDecimal(refundCredit));
        ext.setBalance(new BigDecimal("10.00"));
        return ext;
    }
}
