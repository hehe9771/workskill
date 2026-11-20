/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.cash.service.impl;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.enums.FinanceCashApplyStatusEnum;
import vip.ql.finance.modular.cash.enums.FinanceCashPayStatusEnum;
import vip.ql.finance.modular.cash.mapper.FinanceUserCashMapper;
import vip.ql.finance.modular.cash.param.FinanceUserCashAuditParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashClientApplyParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayFailParam;
import vip.ql.finance.modular.cash.param.FinanceUserCashPayParam;
import vip.ql.finance.modular.cash.param.FinanceWithdrawRuleSaveParam;
import vip.ql.finance.modular.rule.result.FinancePlatformWithdrawRulesResult;
import vip.ql.finance.modular.rule.result.FinanceRiskRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.member.modular.refundfund.enums.MemberRefundFundSceneEnum;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 退款金提现申请、驳回与打款失败回补单元测试
 */
@ExtendWith(MockitoExtension.class)
class FinanceUserCashRefundFundApplyTest {

    @Mock
    private FinanceUserCashMapper financeUserCashMapper;

    @Mock
    private MemberWalletApi memberWalletApi;

    @Mock
    private MemberClientUserExtMapper memberClientUserExtMapper;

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

    private FinanceUserCashServiceImpl financeUserCashService;

    @BeforeEach
    void setUp() {
        financeUserCashService = new FinanceUserCashServiceImpl();
        ReflectionTestUtils.setField(financeUserCashService, "baseMapper", financeUserCashMapper);
        ReflectionTestUtils.setField(financeUserCashService, "memberWalletApi", memberWalletApi);
        ReflectionTestUtils.setField(financeUserCashService, "memberClientUserExtMapper", memberClientUserExtMapper);
        ReflectionTestUtils.setField(financeUserCashService, "financeTodoService", financeTodoService);
        ReflectionTestUtils.setField(financeUserCashService, "financeRuleConfigService", financeRuleConfigService);
        ReflectionTestUtils.setField(financeUserCashService, "shopConfigSettingService", shopConfigSettingService);
        ReflectionTestUtils.setField(financeUserCashService, "memberCheckoutApi", memberCheckoutApi);
        ReflectionTestUtils.setField(financeUserCashService, "memberProfileApi", memberProfileApi);
    }

    @Test
    void clientApply_refundCreditRateZeroFreezesPrincipalWithoutTouchingBalance() {
        setUpRefundCreditApply(null, "alipay");
        when(financeUserCashMapper.insert(any())).thenReturn(1);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, refundApplyParam("100.00"));

        assertNotNull(cash);
        assertEquals("REFUND_CREDIT", cash.getAssetType());
        assertEquals(0, new BigDecimal("0.00").compareTo(cash.getServiceFee()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getActualMoney()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getMoney()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getDebitAmount()));
        assertEquals("FROZEN", cash.getFundHold());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_INCLUDED, cash.getFeeMode());
        assertEquals(0, BigDecimal.ZERO.compareTo(cash.getFeeRate()));

        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeRefundCredit(hold.capture());
        assertEquals(0, new BigDecimal("100.00").compareTo(hold.getValue().getAmount()));
        verify(memberWalletApi, never()).debitRefundCredit(any());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
        verify(financeUserCashMapper, never()).selectMemberBalanceForUpdate(any());
    }

    @Test
    void clientApply_refundCreditUsesPlatformRefundServiceRate() {
        setUpRefundCreditApply(new BigDecimal("10"), "alipay");
        when(financeUserCashMapper.insert(any())).thenReturn(1);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, refundApplyParam("100.00"));

        assertEquals("REFUND_CREDIT", cash.getAssetType());
        assertEquals(0, new BigDecimal("10.00").compareTo(cash.getServiceFee()));
        assertEquals(0, new BigDecimal("90.00").compareTo(cash.getActualMoney()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getDebitAmount()));
        assertEquals("FROZEN", cash.getFundHold());
        assertEquals(FinancePlatformWithdrawRulesResult.FEE_INCLUDED, cash.getFeeMode());
        assertEquals(0, new BigDecimal("10").compareTo(cash.getFeeRate()));

        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeRefundCredit(hold.capture());
        assertEquals(0, new BigDecimal("100.00").compareTo(hold.getValue().getAmount()));
        verify(memberWalletApi, never()).debitRefundCredit(any());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
    }

    @Test
    void clientApply_refundCreditRejectsWechatPayee() {
        setUpRefundCreditApply(BigDecimal.ZERO, "wechat");

        CommonException exception = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, refundApplyParam("100.00")));

        assertEquals("退款金仅支持支付宝提现", exception.getMessage());
        verify(memberWalletApi, never()).debitRefundCredit(any());
        verify(financeUserCashMapper, never()).insert(any());
    }

    @Test
    void auditReject_refundCreditCreditsOnceAndSecondRejectDoesNotRepeat() {
        FinanceUserCash pending = refundCash(8001L, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue());
        FinanceUserCash rejected = refundCash(8001L, FinanceCashApplyStatusEnum.REJECTED.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue());
        when(financeUserCashMapper.selectById(8001L)).thenReturn(pending, rejected);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(1);

        financeUserCashService.auditReject("auditor", auditParam(8001L, "reject"));

        ArgumentCaptor<MemberWalletChangeParam> credit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditRefundCredit(credit.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(credit.getValue().getAmount()));
        assertEquals(MemberRefundFundSceneEnum.WITHDRAW_REJECT.getValue(), credit.getValue().getScene());
        assertEquals("8001", credit.getValue().getBizId());

        assertThrows(CommonException.class,
                () -> financeUserCashService.auditReject("auditor", auditParam(8001L, "reject")));
        verify(memberWalletApi, times(1)).creditRefundCredit(any());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void auditReject_frozenRefundCreditUnfreezesDebitAmount() {
        FinanceUserCash pending = refundCash(8001L, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue());
        pending.setFundHold("FROZEN");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(pending);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(1);

        financeUserCashService.auditReject("auditor", auditParam(8001L, "reject"));

        ArgumentCaptor<MemberWalletChangeParam> release = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).unfreezeRefundCredit(release.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(release.getValue().getAmount()));
        assertEquals(MemberRefundFundSceneEnum.WITHDRAW_REJECT.getValue(), release.getValue().getScene());
        verify(memberWalletApi, never()).creditRefundCredit(any());
    }

    @Test
    void markPaySuccess_frozenRefundCreditConfirmsDebitAmount() {
        FinanceUserCash cash = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue());
        cash.setFundHold("FROZEN");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.completePay(8001L, null, null, null)).thenReturn(1);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);

        financeUserCashService.markPaySuccess(param);

        ArgumentCaptor<MemberWalletChangeParam> confirm = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).confirmFrozenRefundCredit(confirm.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(confirm.getValue().getAmount()));
        assertEquals("WITHDRAW_CONFIRM", confirm.getValue().getScene());
        verify(memberWalletApi, never()).creditRefundCredit(any());
    }

    @Test
    void markPayFail_frozenRefundCreditUnfreezesDebitAmount() {
        FinanceUserCash cash = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue());
        cash.setFundHold("FROZEN");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);

        financeUserCashService.markPayFail(payFailParam(8001L, "provider failed"));

        ArgumentCaptor<MemberWalletChangeParam> release = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).unfreezeRefundCredit(release.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(release.getValue().getAmount()));
        assertEquals(MemberRefundFundSceneEnum.WITHDRAW_REJECT.getValue(), release.getValue().getScene());
        verify(memberWalletApi, never()).creditRefundCredit(any());
    }

    @Test
    void payRetry_frozenRefundCreditRefreezesWithAttemptBusinessId() {
        FinanceUserCash failed = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        failed.setFundHold("FROZEN");
        FinanceUserCash processing = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        processing.setFundHold("FROZEN");
        when(financeUserCashMapper.selectById(8001L)).thenReturn(failed, processing);
        when(financeUserCashMapper.transitionToPayProcessing(8001L,
                FinanceCashPayStatusEnum.FAILED.getValue(), null, null, null, true)).thenReturn(1);
        FinanceUserCashPayParam param = new FinanceUserCashPayParam();
        param.setId(8001L);

        financeUserCashService.pay(param);

        ArgumentCaptor<MemberWalletChangeParam> hold = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).freezeRefundCredit(hold.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(hold.getValue().getAmount()));
        assertEquals("8001:2", hold.getValue().getBizId());
        verify(memberWalletApi, never()).debitRefundCredit(any());
    }

    @Test
    void markPayFail_refundCreditCreditsWithdrawRejectWithoutTouchingBalance() {
        FinanceUserCash cash = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue());
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);
        FinanceUserCashPayFailParam param = new FinanceUserCashPayFailParam();
        param.setId(8001L);
        param.setPayFailReason("provider failed");

        financeUserCashService.markPayFail(param);

        ArgumentCaptor<MemberWalletChangeParam> credit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditRefundCredit(credit.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(credit.getValue().getAmount()));
        assertEquals("8001", credit.getValue().getBizId());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void markPayFail_refundCreditRetrySecondFailCreditsPayAttemptBizId() {
        FinanceUserCash firstFail = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 1);
        FinanceUserCash retryFailed = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        FinanceUserCash retryProcessing = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        FinanceUserCash secondFail = refundCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(
                firstFail, retryFailed, retryProcessing, secondFail);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);
        when(financeUserCashMapper.transitionToPayProcessing(8001L,
                FinanceCashPayStatusEnum.FAILED.getValue(), null, null, null, true)).thenReturn(1);

        financeUserCashService.markPayFail(payFailParam(8001L, "provider failed"));

        FinanceUserCashPayParam payParam = new FinanceUserCashPayParam();
        payParam.setId(8001L);
        financeUserCashService.pay(payParam);

        financeUserCashService.markPayFail(payFailParam(8001L, "provider failed"));

        ArgumentCaptor<MemberWalletChangeParam> debit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitRefundCredit(debit.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(debit.getValue().getAmount()));
        assertEquals("8001:2", debit.getValue().getBizId());
        ArgumentCaptor<MemberWalletChangeParam> credit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi, times(2)).creditRefundCredit(credit.capture());
        assertEquals(0, new BigDecimal("106.00").compareTo(credit.getAllValues().get(0).getAmount()));
        assertEquals("8001", credit.getAllValues().get(0).getBizId());
        assertEquals(0, new BigDecimal("106.00").compareTo(credit.getAllValues().get(1).getAmount()));
        assertEquals("8001:2", credit.getAllValues().get(1).getBizId());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    private void setUpRefundCreditApply(BigDecimal refundServiceRate, String payeeType) {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-07-23T04:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue()))
                .thenReturn(storeConfig(rule));
        MemberWalletSnapshot wallet = new MemberWalletSnapshot();
        wallet.setId(1001L);
        wallet.setIdentityTag("MEMBER");
        wallet.setRefundCredit(new BigDecimal("200.00"));
        org.mockito.Mockito.lenient().when(memberWalletApi.getSnapshot(1001L)).thenReturn(wallet);
        MemberProfileSnapshot profile = new MemberProfileSnapshot();
        profile.setUserId(1001L);
        org.mockito.Mockito.lenient().when(memberProfileApi.getSnapshot(1001L)).thenReturn(profile);
        FinancePlatformWithdrawRulesResult platformRules = platformRules();
        platformRules.setRefundServiceRate(refundServiceRate);
        platformRules.setWithdrawMethods(List.of("alipay", "wechat"));
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platformRules);
        MemberClientUserExt ext = new MemberClientUserExt();
        ext.setUserId(1001L);
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"" + payeeType
                + "\",\"accountNo\":\"buyer@example.com\",\"accountName\":\"Buyer\"}]");
        when(memberClientUserExtMapper.selectOne(any())).thenReturn(ext);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        org.mockito.Mockito.lenient().when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);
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

    private FinancePlatformWithdrawRulesResult platformRules() {
        FinancePlatformWithdrawRulesResult rules = new FinancePlatformWithdrawRulesResult();
        rules.setTimezone("Asia/Shanghai");
        FinancePlatformWithdrawRulesResult.TimeWindow window = new FinancePlatformWithdrawRulesResult.TimeWindow();
        window.setStart("00:00");
        window.setEnd("23:59");
        rules.setTimeWindows(List.of(window));
        return rules;
    }

    private FinanceUserCashClientApplyParam refundApplyParam(String money) {
        FinanceUserCashClientApplyParam param = new FinanceUserCashClientApplyParam();
        param.setMoney(new BigDecimal(money));
        param.setAssetType("REFUND_CREDIT");
        param.setPayeeId("payee-1");
        param.setClientRequestId("req-refund-" + money);
        return param;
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

    private FinanceUserCash refundCash(Long id, String applyStatus, String payStatus) {
        return refundCash(id, applyStatus, payStatus, 1);
    }

    private FinanceUserCash refundCash(Long id, String applyStatus, String payStatus, int payAttempt) {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setId(id);
        cash.setCashNo("WD" + id);
        cash.setUserId(1001L);
        cash.setAssetType("REFUND_CREDIT");
        cash.setMoney(new BigDecimal("100.00"));
        cash.setDebitAmount(new BigDecimal("106.00"));
        cash.setServiceFee(BigDecimal.ZERO);
        cash.setActualMoney(new BigDecimal("100.00"));
        cash.setApplyStatus(applyStatus);
        cash.setPayStatus(payStatus);
        cash.setPayAttempt(payAttempt);
        return cash;
    }
}
