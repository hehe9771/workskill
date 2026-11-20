package vip.ql.member.modular.balance.service.impl;

import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.mapper.MemberSerialMaxIdMapper;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.balance.param.MemberBalanceTransferParam;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberTransferActionLog;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberBalanceMemberWalletAsyncTest {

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
    @Mock
    private TransactionTemplate transactionTemplate;
    @Mock
    private MemberTransferActionLog memberTransferActionLog;

    private MemberBalanceAsyncTransferServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberBalanceAsyncTransferServiceImpl();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberBalanceTransfer.class);
        ReflectionTestUtils.setField(service, "baseMapper", transferMapper);
        ReflectionTestUtils.setField(service, "memberUserExtMapper", memberUserExtMapper);
        ReflectionTestUtils.setField(service, "memberUserExtService", memberUserExtService);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", memberBalanceLogService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "financeMemberSupportApi", financeMemberSupportApi);
        ReflectionTestUtils.setField(service, "memberTransferActionLog", memberTransferActionLog);
        ReflectionTestUtils.setField(service, "transactionTemplate", transactionTemplate);

        doAnswer(invocation -> {
            Consumer<TransactionStatus> action = invocation.getArgument(0);
            action.accept(null);
            return null;
        }).when(transactionTemplate).executeWithoutResult(any());

        FinanceTransferFeeItemResult feeItem = new FinanceTransferFeeItemResult();
        feeItem.setMode("RATE");
        feeItem.setRatePercent(new BigDecimal("10"));
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setBalanceTransfer(feeItem);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);

        when(memberClientUserMapper.selectById(org.mockito.ArgumentMatchers.<Long>any())).thenReturn(new MemberClientUser());
        when(memberUserExtService.ensureExt(org.mockito.ArgumentMatchers.<Long>any(), eq("-1"))).thenAnswer(invocation ->
                account(invocation.getArgument(0), "100.00"));
        when(memberUserExtMapper.selectByIdForUpdate(958046576L)).thenReturn(account(958046576L, "100.00"));
        when(memberUserExtMapper.selectByIdForUpdate(1468519108L)).thenReturn(account(1468519108L, "25.00"));
        when(memberUserExtMapper.debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any())).thenReturn(1);
        when(memberUserExtMapper.creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any())).thenReturn(1);
        when(transferMapper.selectOne(any())).thenReturn(null);
        when(transferMapper.insert(any())).thenReturn(1);
        when(transferMapper.update(any(), any())).thenReturn(1);
    }

    @Test
    void submitMemberWalletRejectsBlankClientRequestIdWithoutDebit() {
        MemberBalanceTransferParam param = param("20.00");
        param.setClientRequestId("  ");

        CommonException ex = assertThrows(CommonException.class, () -> service.submitMemberWallet(param));

        assertEquals("clientRequestId不能为空", ex.getMessage());
        verify(memberUserExtMapper, never()).debitBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
        verify(transferMapper, never()).insert(any());
    }

    @Test
    void submitMemberWalletDebitsFromAndLeavesPendingWithFee() {
        MemberSerialMaxIdMapper serialMaxIdMapper = org.mockito.Mockito.mock(MemberSerialMaxIdMapper.class);
        when(serialMaxIdMapper.selectMaxNumericId("member_balance_transfer")).thenReturn(null);
        try (MockedStatic<SpringUtil> springUtil = mockStatic(SpringUtil.class)) {
            springUtil.when(() -> SpringUtil.getBean(MemberSerialMaxIdMapper.class)).thenReturn(serialMaxIdMapper);

            MemberBalanceTransfer result = service.submitMemberWallet(param("20.00"));

            assertEquals("PENDING", result.getStatus());
            assertEquals(new BigDecimal("2.00"), result.getServiceFee());
            assertEquals("RATE", result.getFeeMode());
            assertEquals(new BigDecimal("18.00"), result.getArriveAmount());
            assertNull(result.getFromRoleId());
            ArgumentCaptor<MemberBalanceTransfer> captor = ArgumentCaptor.forClass(MemberBalanceTransfer.class);
            verify(transferMapper).insert(captor.capture());
            assertEquals("PENDING", captor.getValue().getStatus());
            assertNull(captor.getValue().getFromRoleId());
            verify(memberUserExtMapper).debitBalance(eq(958046576L), eq(new BigDecimal("20.00")));
            verify(memberBalanceLogService).appendLog(eq(958046576L), any(), eq("TRANSFER_OUT"),
                    eq(new BigDecimal("-20.00")), eq(new BigDecimal("80.00")),
                    any(), any(), any(), any());
            verify(memberUserExtMapper, never()).creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
            verify(financeMemberSupportApi, never()).debit(any(), any(), any(), any(), any(), any());
        }
    }

    @Test
    void submitMemberWalletRejectsWhenBalanceShort() {
        when(memberUserExtMapper.debitBalance(eq(958046576L), eq(new BigDecimal("20.00")))).thenReturn(0);
        MemberSerialMaxIdMapper serialMaxIdMapper = org.mockito.Mockito.mock(MemberSerialMaxIdMapper.class);
        when(serialMaxIdMapper.selectMaxNumericId("member_balance_transfer")).thenReturn(null);
        try (MockedStatic<SpringUtil> springUtil = mockStatic(SpringUtil.class)) {
            springUtil.when(() -> SpringUtil.getBean(MemberSerialMaxIdMapper.class)).thenReturn(serialMaxIdMapper);

            CommonException ex = assertThrows(CommonException.class,
                    () -> service.submitMemberWallet(param("20.00")));

            assertTrue(ex.getMessage().contains("余额不足"));
            verify(transferMapper, never()).insert(any());
            verify(memberUserExtMapper, never()).creditBalance(org.mockito.ArgumentMatchers.<Long>any(), any());
            verify(memberBalanceLogService, never()).appendLog(org.mockito.ArgumentMatchers.<Long>any(), any(), any(), any(), any(), any(), any(), org.mockito.ArgumentMatchers.<Long>any(), any());
        }
    }

    @Test
    void processOneCreditsArriveAmountToMember() {
        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(3001L);
        record.setTransferNo("BT-transfer-1");
        record.setFromUserId(958046576L);
        record.setFromRoleId(null);
        record.setToUserId(1468519108L);
        record.setAmount(new BigDecimal("20.00"));
        record.setServiceFee(new BigDecimal("2.00"));
        record.setStatus("PENDING");
        MemberUserExt recipient = account(1468519108L, "25.00");
        when(transferMapper.selectById(any())).thenReturn(record);
        when(memberUserExtService.ensureExt(1468519108L, "-1")).thenReturn(recipient);
        when(memberUserExtService.getOne(any())).thenReturn(recipient);

        service.processOne("3001");

        assertEquals(new BigDecimal("43.00"), recipient.getBalance());
        verify(memberBalanceLogService).appendLog(eq(1468519108L), any(), eq("TRANSFER_IN"),
                eq(new BigDecimal("18.00")), eq(new BigDecimal("43.00")),
                eq("余额转入"), any(), eq(3001L), eq("BT-transfer-1"));
        verify(financeMemberSupportApi, never()).credit(any(), any(), any(), any(), any(), any());
    }

    @Test
    void refundWithoutRoleIdCreditsMemberWallet() {
        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(3001L);
        record.setTransferNo("BT-transfer-1");
        record.setFromUserId(958046576L);
        record.setFromRoleId(null);
        record.setToUserId(1468519108L);
        record.setAmount(new BigDecimal("20.00"));
        record.setServiceFee(new BigDecimal("2.00"));
        record.setStatus("PENDING");
        record.setRetryCount(4);
        MemberUserExt fromExt = account(958046576L, "80.00");
        when(transferMapper.selectById(any())).thenReturn(record);
        when(memberUserExtService.ensureExt(958046576L, "-1")).thenReturn(fromExt);
        when(memberUserExtService.getOne(any())).thenReturn(fromExt);

        ReflectionTestUtils.invokeMethod(service, "markRetryOrRefund", "3001", "入账失败");

        verify(memberUserExtMapper).creditBalance(eq(958046576L), eq(new BigDecimal("20.00")));
        verify(financeMemberSupportApi, never()).credit(any(), any(), any(), any(), any(), any());
        verify(memberBalanceLogService).appendLog(eq(958046576L), any(), eq("TRANSFER_IN"),
                eq(new BigDecimal("20.00")), eq(new BigDecimal("100.00")),
                any(), eq("转账失败退回"), eq(3001L), eq("BT-transfer-1"));
    }

    private MemberBalanceTransferParam param(String amount) {
        MemberBalanceTransferParam param = new MemberBalanceTransferParam();
        param.setFromUserId(958046576L);
        param.setToUserId(1468519108L);
        param.setAmount(new BigDecimal(amount));
        param.setClientRequestId("request-" + amount);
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
