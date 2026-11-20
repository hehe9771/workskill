package vip.ql.marketing.modular.points.service.impl;

import org.junit.jupiter.api.Test;
import vip.ql.marketing.modular.points.param.MarketingPointsSignRuleParam;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MarketingPointsSignMatchTest {

    @Test
    void matchUsesHighestDayNotExceedingConsecutive() {
        List<MarketingPointsSignRuleParam> rules = List.of(
                rule(1, 5),
                rule(3, 10),
                rule(7, 20));
        assertEquals(5, MarketingPointsSignServiceImpl.matchPoints(rules, 1));
        assertEquals(5, MarketingPointsSignServiceImpl.matchPoints(rules, 2));
        assertEquals(10, MarketingPointsSignServiceImpl.matchPoints(rules, 3));
        assertEquals(20, MarketingPointsSignServiceImpl.matchPoints(rules, 7));
        assertEquals(0, MarketingPointsSignServiceImpl.matchPoints(rules, 0));
    }

    private static MarketingPointsSignRuleParam rule(int day, int points) {
        MarketingPointsSignRuleParam r = new MarketingPointsSignRuleParam();
        r.setDay(day);
        r.setPoints(points);
        return r;
    }
}
