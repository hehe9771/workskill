/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.seckill.controller;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import vip.ql.marketing.modular.seckill.param.MarketingSeckillHomeZoneParam;

import static org.junit.jupiter.api.Assertions.assertTrue;

class MarketingSeckillHomeZoneContractTest {

    private static final ValidatorFactory VALIDATOR_FACTORY = Validation.buildDefaultValidatorFactory();
    private static final Validator VALIDATOR = VALIDATOR_FACTORY.getValidator();

    @AfterAll
    static void closeValidatorFactory() {
        VALIDATOR_FACTORY.close();
    }

    @Test
    void rejectsLimitOutsideOneToTen() {
        MarketingSeckillHomeZoneParam param = new MarketingSeckillHomeZoneParam();
        param.setMode("auto");
        param.setLimit(11);
        assertTrue(VALIDATOR.validate(param).stream()
                .anyMatch(item -> "limit最大为10".equals(item.getMessage())));

        param.setLimit(0);
        assertTrue(VALIDATOR.validate(param).stream()
                .anyMatch(item -> "limit最小为1".equals(item.getMessage())));
    }

    @Test
    void acceptsAutoMode() {
        MarketingSeckillHomeZoneParam param = new MarketingSeckillHomeZoneParam();
        param.setMode("auto");
        param.setLimit(4);
        assertTrue(VALIDATOR.validate(param).isEmpty());
    }

    @Test
    void acceptsFixedMode() {
        MarketingSeckillHomeZoneParam param = new MarketingSeckillHomeZoneParam();
        param.setMode("fixed");
        param.setActivityId(101L);
        param.setLimit(4);
        assertTrue(VALIDATOR.validate(param).isEmpty());
    }
}
