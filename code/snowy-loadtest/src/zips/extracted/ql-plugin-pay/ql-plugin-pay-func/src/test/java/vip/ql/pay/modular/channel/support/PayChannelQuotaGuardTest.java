package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PayChannelQuotaGuardTest {

    @Test
    void exceedsChannelDailyCapThrows() {
        CommonException ex = assertThrows(CommonException.class,
                () -> PayChannelQuotaGuard.assertMerchantSum(new BigDecimal("100"),
                        List.of(new BigDecimal("60"), new BigDecimal("50"))));
        assertEquals("子商户日额度合计超出通道 10 元", ex.getMsg());
    }

    @Test
    void withinChannelDailyCapPasses() {
        assertDoesNotThrow(() -> PayChannelQuotaGuard.assertMerchantSum(new BigDecimal("100"),
                List.of(new BigDecimal("60"), new BigDecimal("40"))));
    }

    @Test
    void nullMerchantQuotaIgnored() {
        assertDoesNotThrow(() -> PayChannelQuotaGuard.assertMerchantSum(new BigDecimal("100"),
                Arrays.asList(new BigDecimal("60"), null, new BigDecimal("40"))));
    }

    @Test
    void nullChannelDailyQuotaPasses() {
        assertDoesNotThrow(() -> PayChannelQuotaGuard.assertMerchantSum(null,
                List.of(new BigDecimal("60"), new BigDecimal("50"))));
    }

    @Test
    void nonPositiveMerchantQuotaIgnored() {
        assertDoesNotThrow(() -> PayChannelQuotaGuard.assertMerchantSum(new BigDecimal("100"),
                List.of(new BigDecimal("60"), BigDecimal.ZERO, new BigDecimal("-1"), new BigDecimal("40"))));
    }

    @Test
    void nonPositiveChannelDailyQuotaPasses() {
        assertDoesNotThrow(() -> PayChannelQuotaGuard.assertMerchantSum(BigDecimal.ZERO,
                List.of(new BigDecimal("60"), new BigDecimal("50"))));
    }
}
