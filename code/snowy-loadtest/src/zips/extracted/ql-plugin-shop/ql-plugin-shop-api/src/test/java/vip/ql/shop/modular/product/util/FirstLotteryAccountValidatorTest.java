/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import org.junit.jupiter.api.Test;
import vip.ql.member.modular.user.util.LotteryAccountResolver;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FirstLotteryAccountValidatorTest {

    @Test
    void redPacketOnRequiresProviderLeaderAndMember() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> FirstLotteryAccountValidator.validate(true, "BALANCE", "", "SUBSIDY"));
        assertEquals("请选择首单红包入账账户", ex.getMessage());
    }

    @Test
    void redPacketOnRejectsUnsupportedAccount() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> FirstLotteryAccountValidator.validate(true, "BALANCE", "POINT", "SUBSIDY"));
        assertEquals("首单红包入账账户只能选择余额、补贴或佣金", ex.getMessage());
    }

    @Test
    void memberCanUseCommission() {
        assertDoesNotThrow(() -> FirstLotteryAccountValidator.validate(true, "BALANCE", "COMMISSION", "COMMISSION"));
    }

    @Test
    void redPacketOnAllowsBalanceSubsidyAndCommission() {
        assertDoesNotThrow(() -> FirstLotteryAccountValidator.validate(true,
                LotteryAccountResolver.BALANCE, LotteryAccountResolver.SUBSIDY, LotteryAccountResolver.SUBSIDY));
        assertDoesNotThrow(() -> FirstLotteryAccountValidator.validate(true,
                LotteryAccountResolver.COMMISSION, LotteryAccountResolver.COMMISSION, LotteryAccountResolver.COMMISSION));
    }

    @Test
    void redPacketOffSkipsValidation() {
        assertDoesNotThrow(() -> FirstLotteryAccountValidator.validate(false, "", "POINT", "COMMISSION"));
    }
}
