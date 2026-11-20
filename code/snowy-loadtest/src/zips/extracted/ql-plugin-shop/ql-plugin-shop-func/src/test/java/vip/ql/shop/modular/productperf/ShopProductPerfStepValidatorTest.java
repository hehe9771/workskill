/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.productperf.param.ShopProductPerfStepParam;
import vip.ql.shop.modular.productperf.validator.ShopProductPerfStepValidator;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ShopProductPerfStepValidatorTest {

    private final ShopProductPerfStepValidator validator = new ShopProductPerfStepValidator();

    @Test
    void enabledWithStartingZeroAndIncreasingThresholdsIsValid() {
        List<ShopProductPerfStepParam> steps = List.of(
                step(0, new BigDecimal("0.00"), 1),
                step(1, new BigDecimal("100"), 2),
                step(2, new BigDecimal("500"), 5));

        assertDoesNotThrow(() -> validator.validate("Y", "LONG_TERM", null, steps));
    }

    @Test
    void disabledAllowsEmptyOrNullSteps() {
        assertDoesNotThrow(() -> validator.validate("N", "LONG_TERM", null, null));
        assertDoesNotThrow(() -> validator.validate("N", "DAYS", 0, List.of()));
    }

    @Test
    void enabledRequiresAtLeastOneStep() {
        assertThrows(CommonException.class,
                () -> validator.validate("Y", "LONG_TERM", null, List.of()));
    }

    @Test
    void enabledRequiresStartingZeroThreshold() {
        assertThrows(CommonException.class,
                () -> validator.validate("Y", "LONG_TERM", null,
                        List.of(step(0, new BigDecimal("100"), 3))));
    }

    @Test
    void laterThresholdMustBeStrictlyIncreasing() {
        assertThrows(CommonException.class,
                () -> validator.validate("Y", "LONG_TERM", null, List.of(
                        step(0, BigDecimal.ZERO, 1),
                        step(1, new BigDecimal("100"), 2),
                        step(2, new BigDecimal("100.00"), 3))));
    }

    @Test
    void quotaMustBePositive() {
        assertThrows(CommonException.class,
                () -> validator.validate("Y", "LONG_TERM", null,
                        List.of(step(0, BigDecimal.ZERO, 0))));
    }

    @Test
    void daysRequiresPositiveWindow() {
        assertThrows(CommonException.class,
                () -> validator.validate("Y", "DAYS", 0,
                        List.of(step(0, BigDecimal.ZERO, 3))));
    }

    private ShopProductPerfStepParam step(int sortCode, BigDecimal threshold, int quotaQty) {
        ShopProductPerfStepParam step = new ShopProductPerfStepParam();
        step.setSortCode(sortCode);
        step.setRequiredDirectPerf(threshold);
        step.setQuotaQty(quotaQty);
        return step;
    }
}
