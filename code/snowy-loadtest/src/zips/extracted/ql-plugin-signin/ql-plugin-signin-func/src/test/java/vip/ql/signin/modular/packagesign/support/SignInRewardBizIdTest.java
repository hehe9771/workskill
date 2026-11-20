package vip.ql.signin.modular.packagesign.support;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.signin.modular.packagesign.service.MemberFirstOrderSignService;
import vip.ql.signin.modular.packagesign.support.feign.MemberSignInSupportFeign;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SignInRewardBizIdTest {

    @Test
    void subsidyAndCommissionUseSignedTimesBizId() {
        SignInSupportImpl support = new SignInSupportImpl();
        MemberFirstOrderSignService signs = mock(MemberFirstOrderSignService.class);
        MemberSignInSupportFeign feign = mock(MemberSignInSupportFeign.class);
        ReflectionTestUtils.setField(support, "memberFirstOrderSignService", signs);
        ReflectionTestUtils.setField(support, "memberSignInSupportFeign", feign);
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setSignedTimes(4);
        when(signs.getById(8L)).thenReturn(sign);

        support.creditRewardSubsidy(1L, new BigDecimal("1.00"), 2L, "NO", 8L);
        support.creditRewardCommission(1L, new BigDecimal("1.00"), 2L, "NO", 8L, 3L, "tag", 1);

        ArgumentCaptor<MemberSignInCreditParam> subsidy = ArgumentCaptor.forClass(MemberSignInCreditParam.class);
        ArgumentCaptor<MemberSignInCreditParam> commission = ArgumentCaptor.forClass(MemberSignInCreditParam.class);
        verify(feign).creditRewardSubsidy(subsidy.capture());
        verify(feign).creditRewardCommission(commission.capture());
        assertEquals("signin:1:8:4", subsidy.getValue().getBizId());
        assertEquals("signin:1:8:4", commission.getValue().getBizId());
    }
}
