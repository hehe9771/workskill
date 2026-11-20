package vip.ql.member.modular.balance.service.impl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.test.util.ReflectionTestUtils;
import cn.hutool.extra.spring.SpringUtil;
import com.baomidou.mybatisplus.core.MybatisConfiguration;
import com.baomidou.mybatisplus.core.metadata.TableInfoHelper;
import org.apache.ibatis.builder.MapperBuilderAssistant;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.member.mapper.MemberSerialMaxIdMapper;
import vip.ql.finance.api.FinanceMemberSupportApi;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeItemResult;
import vip.ql.finance.modular.rule.result.FinanceTransferFeeRulesResult;
import vip.ql.member.modular.balance.entity.MemberBalanceTransfer;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.balance.param.MemberBalanceAsyncTransferParam;
import vip.ql.member.modular.balance.service.MemberBalanceLogService;
import vip.ql.member.modular.balance.service.MemberTransferRelationService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.mockStatic;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class MemberBalanceAsyncTransferServiceImplFeeTest {

    @Mock
    private MemberBalanceTransferMapper transferMapper;
    @Mock
    private MemberUserExtService memberUserExtService;
    @Mock
    private MemberBalanceLogService memberBalanceLogService;
    @Mock
    private MemberClientUserMapper memberClientUserMapper;
    @Mock
    private MemberTransferRelationService memberTransferRelationService;
    @Mock
    private FinanceMemberSupportApi financeMemberSupportApi;

    private MemberBalanceAsyncTransferServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new MemberBalanceAsyncTransferServiceImpl();
        TableInfoHelper.initTableInfo(new MapperBuilderAssistant(new MybatisConfiguration(), ""),
                MemberBalanceTransfer.class);
        ReflectionTestUtils.setField(service, "baseMapper", transferMapper);
        ReflectionTestUtils.setField(service, "memberUserExtService", memberUserExtService);
        ReflectionTestUtils.setField(service, "memberBalanceLogService", memberBalanceLogService);
        ReflectionTestUtils.setField(service, "memberClientUserMapper", memberClientUserMapper);
        ReflectionTestUtils.setField(service, "memberTransferRelationService", memberTransferRelationService);
        ReflectionTestUtils.setField(service, "financeMemberSupportApi", financeMemberSupportApi);

        when(memberClientUserMapper.selectById(org.mockito.ArgumentMatchers.<Long>any())).thenReturn(new MemberClientUser());
        when(memberTransferRelationService.resolveAllowedRelation(101L, 1745156937L))
                .thenReturn("DOWNLINE");
        when(financeMemberSupportApi.requireOwnedActiveRole(101L, 9001L))
                .thenReturn(role(9001L));
        when(financeMemberSupportApi.getByRoleId(9001L)).thenReturn(null);
        when(financeMemberSupportApi.ensureAccount(any(BizRole.class))).thenReturn(roleAccount(9001L, "100.00"));
        when(financeMemberSupportApi.lockByRoleId(9001L)).thenReturn(roleAccount(9001L, "100.00"));
        when(transferMapper.selectOne(any())).thenReturn(null);
        when(transferMapper.insert(any())).thenReturn(1);
    }

    @Test
    void submitStoresCommissionToBalanceFeeAndDebitsPrincipal() {
        FinanceTransferFeeItemResult feeItem = new FinanceTransferFeeItemResult();
        feeItem.setMode("FIXED");
        feeItem.setFixedAmount(new BigDecimal("1.00"));
        FinanceTransferFeeRulesResult rules = new FinanceTransferFeeRulesResult();
        rules.setCommissionToBalance(feeItem);
        when(financeMemberSupportApi.getTransferFeeRules()).thenReturn(rules);

        MemberSerialMaxIdMapper serialMaxIdMapper = org.mockito.Mockito.mock(MemberSerialMaxIdMapper.class);
        when(serialMaxIdMapper.selectMaxNumericId("member_balance_transfer")).thenReturn(null);
        try (MockedStatic<SpringUtil> springUtil = mockStatic(SpringUtil.class)) {
            springUtil.when(() -> SpringUtil.getBean(MemberSerialMaxIdMapper.class)).thenReturn(serialMaxIdMapper);
            MemberBalanceTransfer result = service.submit(101L, param("10.00"));

            assertEquals(new BigDecimal("1.00"), result.getServiceFee());
            assertEquals("FIXED", result.getFeeMode());
            verify(financeMemberSupportApi).debit(eq(9001L), eq(new BigDecimal("10.00")),
                    anyString(), anyString(), eq(String.valueOf(result.getId())), anyString());
        }
    }

    @Test
    void creditToUserCreditsAmountLessServiceFeeAndLogsNetAmount() {
        MemberBalanceTransfer record = new MemberBalanceTransfer();
        record.setId(3001L);
        record.setTransferNo("BT-transfer-1");
        record.setToUserId(1745156937L);
        record.setAmount(new BigDecimal("10.00"));
        record.setServiceFee(new BigDecimal("1.00"));
        MemberUserExt recipient = userAccount(1745156937L, "25.00");
        when(memberUserExtService.ensureExt(1745156937L, "-1")).thenReturn(recipient);
        when(memberUserExtService.getOne(any())).thenReturn(recipient);
        when(transferMapper.update(any(), any())).thenReturn(1);

        ReflectionTestUtils.invokeMethod(service, "creditToUser", record);

        assertEquals(new BigDecimal("34.00"), recipient.getBalance());
        verify(memberBalanceLogService).appendLog(1745156937L, null, "TRANSFER_IN",
                new BigDecimal("9.00"), new BigDecimal("34.00"), "余额转入",
                null, 3001L, "BT-transfer-1");
    }

    private MemberBalanceAsyncTransferParam param(String amount) {
        MemberBalanceAsyncTransferParam param = new MemberBalanceAsyncTransferParam();
        param.setFromRoleId(9001L);
        param.setToUserId(1745156937L);
        param.setAmount(new BigDecimal(amount));
        param.setClientRequestId("request-" + amount);
        return param;
    }

    private BizRole role(Long id) {
        BizRole role = new BizRole();
        role.setId(id);
        return role;
    }

    private FinanceRoleAccount roleAccount(Long roleId, String balance) {
        FinanceRoleAccount account = new FinanceRoleAccount();
        account.setRoleId(roleId);
        account.setBalance(new BigDecimal(balance));
        return account;
    }

    private MemberUserExt userAccount(Long userId, String balance) {
        MemberUserExt account = new MemberUserExt();
        account.setId(userId);
        account.setBalance(new BigDecimal(balance));
        return account;
    }
}
