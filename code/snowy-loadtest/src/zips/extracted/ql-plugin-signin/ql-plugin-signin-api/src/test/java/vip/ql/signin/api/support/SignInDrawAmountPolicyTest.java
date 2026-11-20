package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SignInDrawAmountPolicyTest {

    @Test
    void firstDraw_factorOne_is165() {
        assertMoney("1.65", SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), 10000));
    }

    @Test
    void firstDraw_factorLowAndHigh() {
        assertMoney("1.41", SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), 8500));
        assertMoney("1.90", SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), 11500));
    }

    @Test
    void fourDraws_factorOne_sumToTotal() {
        BigDecimal remain = new BigDecimal("10.00");
        BigDecimal granted = BigDecimal.ZERO.setScale(2);
        String[] expected = {"1.65", "2.35", "2.46", "3.54"};
        for (int signed = 0; signed < 4; signed++) {
            BigDecimal draw = SignInDrawAmountPolicy.draw(4, signed, remain, 10000);
            assertMoney(expected[signed], draw);
            granted = granted.add(draw);
            remain = new BigDecimal("10.00").subtract(granted).setScale(2);
        }
        assertMoney("0.00", remain);
        assertMoney("10.00", granted);
    }

    @Test
    void randomSequences_conservePool() {
        Random random = new Random(20260926L);
        int totalNum = 24;
        BigDecimal pool = new BigDecimal("93.00");
        BigDecimal minDraw = new BigDecimal("0.01");
        int span = SignInDrawAmountPolicy.MAX_BASIS_POINT - SignInDrawAmountPolicy.MIN_BASIS_POINT + 1;
        for (int seq = 0; seq < 200; seq++) {
            BigDecimal remain = pool;
            BigDecimal granted = BigDecimal.ZERO.setScale(2);
            for (int signed = 0; signed < totalNum; signed++) {
                int basis = SignInDrawAmountPolicy.MIN_BASIS_POINT + random.nextInt(span);
                BigDecimal draw = SignInDrawAmountPolicy.draw(totalNum, signed, remain, basis);
                assertTrue(draw.compareTo(minDraw) >= 0, () -> "draw below 0.01: " + draw);
                granted = granted.add(draw);
                remain = pool.subtract(granted).setScale(2);
            }
            assertEquals(0, pool.compareTo(granted), "sequence " + seq);
        }
    }

    @Test
    void lastDraw_returnsRemainUnchanged() {
        BigDecimal remain = new BigDecimal("3.330");
        assertEquals(remain, SignInDrawAmountPolicy.draw(4, 3, remain, 10000));
    }

    @Test
    void distributableExhausted_paysOneCent() {
        assertMoney("0.01", SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("0.04"), 10000));
    }

    @Test
    void legacyPoolBelowReserve_paysMinOfRemainAndOneCent() {
        assertMoney("0.01", SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("0.02"), 10000));
    }

    @Test
    void subCentRemain_topsUpToOneCent() {
        assertMoney("0.01", SignInDrawAmountPolicy.draw(240, 239, new BigDecimal("0.004"), 10000));
        assertMoney("0.01", SignInDrawAmountPolicy.draw(240, 0, new BigDecimal("1.19"), 10000));
    }

    @Test
    void thinPool_eachOf240DrawsIsOneCent() {
        BigDecimal remain = new BigDecimal("2.40");
        BigDecimal granted = BigDecimal.ZERO.setScale(2);
        for (int signed = 0; signed < 240; signed++) {
            BigDecimal draw = SignInDrawAmountPolicy.draw(240, signed, remain, 10000);
            assertMoney("0.01", draw);
            granted = granted.add(draw);
            remain = new BigDecimal("2.40").subtract(granted).setScale(2);
        }
        assertMoney("0.00", remain);
        assertMoney("2.40", granted);
    }

    @Test
    void ensureMinimumPool_topsUp39_8At3PercentAcross240() {
        BigDecimal raw = new BigDecimal("39.80")
                .multiply(new BigDecimal("3"))
                .divide(new BigDecimal("100"), 2, java.math.RoundingMode.HALF_UP);
        assertMoney("1.19", raw);
        assertMoney("2.40", SignInDrawAmountPolicy.ensureMinimumPool(raw, 240));
        assertMoney("10.00", SignInDrawAmountPolicy.ensureMinimumPool(new BigDecimal("10.00"), 4));
        assertEquals(null, SignInDrawAmountPolicy.ensureMinimumPool(null, 4));
        assertMoney("0.00", SignInDrawAmountPolicy.ensureMinimumPool(BigDecimal.ZERO, 4));
    }

    @Test
    void singleSign_paysWholeRemain() {
        assertMoney("0.50", SignInDrawAmountPolicy.draw(1, 0, new BigDecimal("0.50"), 10000));
    }

    @Test
    void rejectsBadArguments() {
        assertThrows(IllegalArgumentException.class,
                () -> SignInDrawAmountPolicy.draw(0, 0, new BigDecimal("1.00"), 10000));
        assertThrows(IllegalArgumentException.class,
                () -> SignInDrawAmountPolicy.draw(4, 4, new BigDecimal("1.00"), 10000));
        assertThrows(IllegalArgumentException.class,
                () -> SignInDrawAmountPolicy.draw(4, 0, null, 10000));
        assertThrows(IllegalArgumentException.class,
                () -> SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), 8499));
        assertThrows(IllegalArgumentException.class,
                () -> SignInDrawAmountPolicy.draw(4, 0, new BigDecimal("10.00"), 11501));
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual));
    }
}
