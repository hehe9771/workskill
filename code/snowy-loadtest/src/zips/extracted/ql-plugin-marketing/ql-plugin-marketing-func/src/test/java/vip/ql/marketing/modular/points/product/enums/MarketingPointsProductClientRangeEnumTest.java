package vip.ql.marketing.modular.points.product.enums;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.*;

class MarketingPointsProductClientRangeEnumTest {

    @Test
    void blankResolvesToNullMeaningAll() {
        assertNull(MarketingPointsProductClientRangeEnum.resolve(null));
        assertNull(MarketingPointsProductClientRangeEnum.resolve(""));
        assertNull(MarketingPointsProductClientRangeEnum.resolve("  "));
    }

    @Test
    void knownRangesHaveBounds() {
        assertEquals(0, MarketingPointsProductClientRangeEnum.resolve("0_99").getMinPoints());
        assertEquals(99, MarketingPointsProductClientRangeEnum.resolve("0_99").getMaxPoints());
        assertEquals(100, MarketingPointsProductClientRangeEnum.resolve("100_500").getMinPoints());
        assertEquals(500, MarketingPointsProductClientRangeEnum.resolve("100_500").getMaxPoints());
        assertEquals(501, MarketingPointsProductClientRangeEnum.resolve("501_1000").getMinPoints());
        assertEquals(1000, MarketingPointsProductClientRangeEnum.resolve("501_1000").getMaxPoints());
    }

    @Test
    void illegalRangeThrows() {
        assertThrows(CommonException.class, () -> MarketingPointsProductClientRangeEnum.resolve("999_999"));
    }
}
