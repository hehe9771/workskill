package vip.ql.marketing.modular.points.product.result;

import org.junit.jupiter.api.Test;
import vip.ql.marketing.modular.points.product.entity.MarketingPointsProduct;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MarketingPointsProductClientResultTest {

    @Test
    void fromListOmitsDetailContent() {
        MarketingPointsProduct entity = sample();
        entity.setDetailContent("<p>x</p>");
        MarketingPointsProductClientResult r = MarketingPointsProductClientResult.from(entity, false);
        assertEquals(1L, r.getId());
        assertEquals("桶装水", r.getProductName());
        assertNull(r.getDetailContent());
        assertEquals(50, r.getExchangePoints());
        assertEquals(0, BigDecimal.ZERO.compareTo(r.getExchangeAmount()));
    }

    @Test
    void fromDetailIncludesDetailContent() {
        MarketingPointsProduct entity = sample();
        entity.setDetailContent("<p>x</p>");
        assertEquals("<p>x</p>", MarketingPointsProductClientResult.from(entity, true).getDetailContent());
    }

    private static MarketingPointsProduct sample() {
        MarketingPointsProduct e = new MarketingPointsProduct();
        e.setId(1L);
        e.setProductName("桶装水");
        e.setMainImage("https://img/a.png");
        e.setExchangePoints(50);
        e.setExchangeAmount(BigDecimal.ZERO);
        e.setStock(10);
        e.setSold(3);
        e.setLimitPerUser(0);
        return e;
    }
}
