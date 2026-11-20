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
import vip.ql.actionlog.modular.log.service.ActionLogService;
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
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.finance.modular.rule.service.FinanceRuleConfigService;
import vip.ql.finance.modular.todo.service.FinanceTodoService;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberWalletChangeParam;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.api.result.MemberWalletSnapshot;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 充值金提现：开关、零手续费、驳回与打款失败回补。
 */
@ExtendWith(MockitoExtension.class)
class FinanceUserCashRechargeCreditApplyTest {

    @Mock
    private FinanceUserCashMapper financeUserCashMapper;

    @Mock
    private MemberWalletApi memberWalletApi;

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
    private ActionLogService actionLogService;

    private FinanceUserCashServiceImpl financeUserCashService;

    @BeforeEach
    void setUp() {
        financeUserCashService = new FinanceUserCashServiceImpl();
        ReflectionTestUtils.setField(financeUserCashService, "baseMapper", financeUserCashMapper);
        ReflectionTestUtils.setField(financeUserCashService, "memberWalletApi", memberWalletApi);
        ReflectionTestUtils.setField(financeUserCashService, "financeTodoService", financeTodoService);
        ReflectionTestUtils.setField(financeUserCashService, "financeRuleConfigService", financeRuleConfigService);
        ReflectionTestUtils.setField(financeUserCashService, "shopConfigSettingService", shopConfigSettingService);
        ReflectionTestUtils.setField(financeUserCashService, "memberCheckoutApi", memberCheckoutApi);
        ReflectionTestUtils.setField(financeUserCashService, "memberProfileApi", memberProfileApi);
        ReflectionTestUtils.setField(financeUserCashService, "actionLogService", actionLogService);
    }

    @Test
    void clientApply_rechargeCreditClosedSwitchDoesNotCreateOrDebit() {
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(rules(false));

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, rechargeApplyParam("100.00")));

        assertEquals("充值金暂不可提现", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
    }

    @Test
    void clientApply_rechargeCreditNullSwitchDoesNotCreateOrDebit() {
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(new FinanceTransferFeeRulesResult());

        CommonException ex = assertThrows(CommonException.class,
                () -> financeUserCashService.clientApply(1001L, rechargeApplyParam("100.00")));

        assertEquals("充值金暂不可提现", ex.getMessage());
        verify(financeUserCashMapper, never()).insert(any());
        verify(memberWalletApi, never()).debitRechargeCredit(any());
    }

    @Test
    void clientApply_rechargeCreditEnabledDebitsPrincipalWithZeroFee() {
        setUpRechargeApply(new BigDecimal("10"));
        when(financeRuleConfigService.getTransferFeeRules()).thenReturn(rules(true));
        when(financeUserCashMapper.selectList(any())).thenReturn(List.of());
        when(financeUserCashMapper.insert(any())).thenReturn(1);
        FinanceRiskRulesResult disabledRiskRules = new FinanceRiskRulesResult();
        disabledRiskRules.setEnabled(false);
        when(financeRuleConfigService.getRiskRules()).thenReturn(disabledRiskRules);

        FinanceUserCash cash = financeUserCashService.clientApply(1001L, rechargeApplyParam("100.00"));

        assertEquals("RECHARGE_CREDIT", cash.getAssetType());
        assertEquals(0, new BigDecimal("0.00").compareTo(cash.getServiceFee()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getActualMoney()));
        assertEquals(0, new BigDecimal("100.00").compareTo(cash.getMoney()));

        ArgumentCaptor<MemberWalletChangeParam> debit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitRechargeCredit(debit.capture());
        assertEquals(1001L, debit.getValue().getUserId());
        assertEquals(0, new BigDecimal("100.00").compareTo(debit.getValue().getAmount()));
        assertEquals("WITHDRAW", debit.getValue().getScene());
        assertEquals(cash.getId(), debit.getValue().getOrderId());
        assertEquals(String.valueOf(cash.getId()), debit.getValue().getBizId());
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
        verify(financeUserCashMapper, never()).selectMemberBalanceForUpdate(any());
    }

    @Test
    void auditReject_rechargeCreditCreditsWithdrawRejectWithCashId() {
        FinanceUserCash pending = rechargeCash(8001L, FinanceCashApplyStatusEnum.PENDING.getValue(),
                FinanceCashPayStatusEnum.WAIT.getValue());
        when(financeUserCashMapper.selectById(8001L)).thenReturn(pending);
        when(financeUserCashMapper.rejectPending(8001L, "auditor", "reject")).thenReturn(1);

        financeUserCashService.auditReject("auditor", auditParam(8001L, "reject"));

        ArgumentCaptor<MemberWalletChangeParam> credit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditRechargeCredit(credit.capture());
        assertEquals(1001L, credit.getValue().getUserId());
        assertEquals(0, new BigDecimal("100.00").compareTo(credit.getValue().getAmount()));
        assertEquals("WITHDRAW_REJECT", credit.getValue().getScene());
        assertEquals(8001L, credit.getValue().getOrderId());
        assertEquals("8001", credit.getValue().getBizId());
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
        verify(memberWalletApi, never()).creditRefundCredit(any());
    }

    @Test
    void markPayFail_rechargeCreditCreditsWithdrawRejectWithoutTouchingBalance() {
        FinanceUserCash cash = rechargeCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue());
        when(financeUserCashMapper.selectById(8001L)).thenReturn(cash);
        when(financeUserCashMapper.failPay(8001L, "provider failed")).thenReturn(1);
        FinanceUserCashPayFailParam param = new FinanceUserCashPayFailParam();
        param.setId(8001L);
        param.setPayFailReason("provider failed");

        financeUserCashService.markPayFail(param);

        ArgumentCaptor<MemberWalletChangeParam> credit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).creditRechargeCredit(credit.capture());
        assertEquals("WITHDRAW_REJECT", credit.getValue().getScene());
        assertEquals("8001", credit.getValue().getBizId());
        assertEquals(0, new BigDecimal("100.00").compareTo(credit.getValue().getAmount()));
        verify(financeUserCashMapper, never()).increaseMemberBalance(any(), any());
    }

    @Test
    void payRetry_rechargeCreditDebitsWithAttemptBizId() {
        FinanceUserCash failed = rechargeCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.FAILED.getValue(), 1);
        FinanceUserCash processing = rechargeCash(8001L, FinanceCashApplyStatusEnum.APPROVED.getValue(),
                FinanceCashPayStatusEnum.PROCESSING.getValue(), 2);
        when(financeUserCashMapper.selectById(8001L)).thenReturn(failed, processing);
        when(financeUserCashMapper.transitionToPayProcessing(8001L,
                FinanceCashPayStatusEnum.FAILED.getValue(), null, null, null, true)).thenReturn(1);
        FinanceUserCashPayParam payParam = new FinanceUserCashPayParam();
        payParam.setId(8001L);

        financeUserCashService.pay(payParam);

        ArgumentCaptor<MemberWalletChangeParam> debit = ArgumentCaptor.forClass(MemberWalletChangeParam.class);
        verify(memberWalletApi).debitRechargeCredit(debit.capture());
        assertEquals("WITHDRAW", debit.getValue().getScene());
        assertEquals("8001:2", debit.getValue().getBizId());
        assertEquals(0, new BigDecimal("100.00").compareTo(debit.getValue().getAmount()));
        verify(financeUserCashMapper, never()).decreaseMemberBalance(any(), any());
    }

    private void setUpRechargeApply(BigDecimal identityServiceRate) {
        ReflectionTestUtils.setField(financeUserCashService, "clock",
                Clock.fixed(Instant.parse("2026-07-23T04:00:00Z"), ZoneId.of("Asia/Shanghai")));
        FinanceWithdrawRuleSaveParam.RuleItem rule = withdrawRule();
        rule.setServiceRate(identityServiceRate);
        when(shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.STORE.getValue()))
                .thenReturn(storeConfig(rule));
        when(memberWalletApi.getSnapshot(1001L)).thenReturn(memberWallet());
        MemberProfileSnapshot profile = new MemberProfileSnapshot();
        profile.setUserId(1001L);
        when(memberProfileApi.getSnapshot(1001L)).thenReturn(profile);
        vip.ql.member.api.param.MemberClientUserExtParam ext = new vip.ql.member.api.param.MemberClientUserExtParam();
        ext.setPayeeAccountsJson("[{\"id\":\"payee-1\",\"type\":\"alipay\",\"accountNo\":\"buyer@example.com\",\"accountName\":\"Buyer\"}]");
        org.mockito.Mockito.lenient().when(memberProfileApi.getOrCreateClientUserExt(1001L)).thenReturn(ext);
        when(financeRuleConfigService.getPlatformWithdrawRules()).thenReturn(platformRules());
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

    private FinanceTransferFeeRulesResult rules(boolean withdrawEnabled) {
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setRechargeCreditWithdrawEnabled(withdrawEnabled);
        return rules;
    }

    private MemberWalletSnapshot memberWallet() {
        MemberWalletSnapshot wallet = new MemberWalletSnapshot();
        wallet.setId(1001L);
        wallet.setIdentityTag("MEMBER");
        wallet.setBalance(new BigDecimal("10000.00"));
        wallet.setRechargeCredit(new BigDecimal("10000"));
        return wallet;
    }

    private FinanceUserCashClientApplyParam rechargeApplyParam(String money) {
        FinanceUserCashClientApplyParam param = new FinanceUserCashClientApplyParam();
        param.setMoney(new BigDecimal(money));
        param.setAssetType("RECHARGE_CREDIT");
        param.setPayeeId("payee-1");
        param.setClientRequestId("req-recharge-" + money);
        return param;
    }

    private FinanceUserCashAuditParam auditParam(Long id, String remark) {
        FinanceUserCashAuditParam param = new FinanceUserCashAuditParam();
        param.setId(id);
        param.setAuditRemark(remark);
        return param;
    }

    private FinanceUserCash rechargeCash(Long id, String applyStatus, String payStatus) {
        return rechargeCash(id, applyStatus, payStatus, 1);
    }

    private FinanceUserCash rechargeCash(Long id, String applyStatus, String payStatus, int payAttempt) {
        FinanceUserCash cash = new FinanceUserCash();
        cash.setId(id);
        cash.setCashNo("WD" + id);
        cash.setUserId(1001L);
        cash.setAssetType("RECHARGE_CREDIT");
        cash.setMoney(new BigDecimal("100.00"));
        cash.setServiceFee(BigDecimal.ZERO);
        cash.setActualMoney(new BigDecimal("100.00"));
        cash.setApplyStatus(applyStatus);
        cash.setPayStatus(payStatus);
        cash.setPayAttempt(payAttempt);
        return cash;
    }
}
