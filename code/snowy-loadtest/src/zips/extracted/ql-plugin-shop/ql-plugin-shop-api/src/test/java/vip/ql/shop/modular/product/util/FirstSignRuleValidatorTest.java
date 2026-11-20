/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.user.util.LotteryAccountResolver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FirstSignRuleValidatorTest {

    @Test
    void unifiedMultipleRowsFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(true, 3, List.of(
                        new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null),
                        new FirstSignRuleValidator.Row(2, 1, 10, "SUBSIDY", null))));
        assertEquals("统一规则只能有一条签到配置", ex.getMessage());
    }

    @Test
    void nonUnifiedRowCountMismatchFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(false, 3, List.of(
                        new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null))));
        assertEquals("非统一规则行数须等于体验次数", ex.getMessage());
    }

    @Test
    void validConfigPasses() {
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null))));
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(false, 2, List.of(
                new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null),
                new FirstSignRuleValidator.Row(2, 1, 20, LotteryAccountResolver.COMMISSION, "BALANCE"))));
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 1, 0, "SUBSIDY", null))));
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 1, 100, "SUBSIDY", null))));
    }

    @Test
    void subsidyRatioOver100Fails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(true, 1, List.of(
                        new FirstSignRuleValidator.Row(1, 1, 101, "SUBSIDY", null))));
        assertEquals("补贴比例须为0到100", ex.getMessage());
    }

    @Test
    void voucherRatioOver100Fails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(true, 1, List.of(
                        new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null, 101))));
        assertEquals("复购券比例须为0到100", ex.getMessage());
    }

    @Test
    void voucherRatioZeroPasses() {
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 1, 10, "SUBSIDY", null, 0))));
    }

    @Test
    void signTimesZeroFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(true, 1, List.of(
                        new FirstSignRuleValidator.Row(1, 0, 10, "SUBSIDY", null))));
        assertEquals("签到次数须大于0", ex.getMessage());
    }

    @Test
    void dailyTwoWithSignTimes24Passes() {
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 24, 10, "SUBSIDY", null, 7, 2))));
    }

    @Test
    void dailyEqualToSignTimesPasses() {
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 24, 10, "SUBSIDY", null, null, 24))));
    }

    @Test
    void dailyNullOrZeroPasses() {
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 24, 10, "SUBSIDY", null, null, null))));
        assertDoesNotThrow(() -> FirstSignRuleValidator.validate(true, 1, List.of(
                new FirstSignRuleValidator.Row(1, 24, 10, "SUBSIDY", null, null, 0))));
    }

    @Test
    void dailyGreaterThanSignTimesFails() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                FirstSignRuleValidator.validate(true, 1, List.of(
                        new FirstSignRuleValidator.Row(1, 3, 10, "SUBSIDY", null, null, 5))));
        assertEquals("每日签到次数不能大于签到次数", ex.getMessage());
    }

    @Test
    void normalizeDailySignTimesDefaultsBlankAndZeroToOne() {
        assertEquals(1, FirstSignRuleValidator.normalizeDailySignTimes(null));
        assertEquals(1, FirstSignRuleValidator.normalizeDailySignTimes(0));
        assertEquals(1, FirstSignRuleValidator.normalizeDailySignTimes(-2));
        assertEquals(2, FirstSignRuleValidator.normalizeDailySignTimes(2));
    }
}
