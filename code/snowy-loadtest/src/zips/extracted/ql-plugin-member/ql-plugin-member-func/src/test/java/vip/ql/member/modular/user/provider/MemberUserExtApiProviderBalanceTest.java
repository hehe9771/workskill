/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.provider;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.member.modular.user.service.MemberUserExtService;

import java.math.BigDecimal;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MemberUserExtApiProviderBalanceTest {

    private MemberUserExtService memberUserExtService;
    private MemberUserExtApiProvider provider;

    @BeforeEach
    void setUp() {
        memberUserExtService = mock(MemberUserExtService.class);
        provider = new MemberUserExtApiProvider();
        ReflectionTestUtils.setField(provider, "memberUserExtService", memberUserExtService);
    }

    @Test
    void consumeBalanceForOrderDelegates() {
        provider.consumeBalanceForOrder(1001L, new BigDecimal("5.00"), 9L, "NO-9", "订单支付-NO-9");
        verify(memberUserExtService).consumeBalanceForOrder(1001L, new BigDecimal("5.00"), 9L, "NO-9", "订单支付-NO-9");
    }

    @Test
    void refundBalanceForOrderDelegates() {
        provider.refundBalanceForOrder(1001L, new BigDecimal("4.00"), 1L, "NO-1", "订单退款-NO-1");
        verify(memberUserExtService).refundBalanceForOrder(1001L, new BigDecimal("4.00"), 1L, "NO-1", "订单退款-NO-1");
    }
}
