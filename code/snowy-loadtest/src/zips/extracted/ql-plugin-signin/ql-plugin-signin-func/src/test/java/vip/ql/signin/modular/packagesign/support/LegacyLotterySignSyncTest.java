/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import org.junit.jupiter.api.Test;
import vip.ql.legacy.sync.fund.LegacyFundPushCommand;
import vip.ql.order.modular.manage.entity.ShopOrder;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LegacyLotterySignSyncTest {

    @Test
    void balanceSignUsesTheBuyerAndSkipsCommission() {
        ShopOrder order = order(8L, null, "N");
        MemberFirstOrderSign sign = sign(8L, null, 2, new BigDecimal("3.00"));
        LegacyFundPushCommand command = LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("10.00"), 1, "2026-10-21", "2026-10-21 15:04:00");
        assertEquals("lottery-batch", command.apiCode());
        assertEquals("lottery:9:2", command.bizKey());
        assertTrue(command.requestBody().contains("\"lotteryType\":0"));
        assertTrue(command.requestBody().contains("\"isPayerSign\":0"));
        assertTrue(command.requestBody().contains("\"signedCount\":2"));
        sign.setActualAccount("SUBSIDY");
        sign.setStatus("COMPLETED");
        command = LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("4.00"), 1, "2026-10-21", "2026-10-21 15:04:00");
        assertTrue(command.requestBody().contains("\"lotteryType\":2"));
        assertTrue(command.requestBody().contains("\"isSignComplete\":1"));
        sign.setActualAccount("COMMISSION");
        assertNull(LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("4.00"), 1, "2026-10-21", "2026-10-21 15:04:00"));
    }

    @Test
    void proxyPayerIsSeparateFromTheBuyerAndExtraPackagesAreSkipped() {
        ShopOrder order = order(8L, 9L, "Y");
        MemberFirstOrderSign sign = sign(9L, "BALANCE", 1, new BigDecimal("1.00"));
        LegacyFundPushCommand command = LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("0.00"), 1, "2026-10-21", "2026-10-21 15:04:00");
        assertTrue(command.requestBody().contains("\"isPayerSign\":1"));
        assertNull(LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("0.00"), 2, "2026-10-21", "2026-10-21 15:04:00"));
        sign.setUserId(10L);
        assertNull(LegacyLotterySignSync.command(order, sign, new BigDecimal("1.00"),
                new BigDecimal("0.00"), 1, "2026-10-21", "2026-10-21 15:04:00"));
    }

    private static ShopOrder order(Long buyerId, Long proxyPayerId, String proxyPayLottery) {
        ShopOrder order = new ShopOrder();
        order.setUserId(buyerId);
        order.setProxyPayerId(proxyPayerId);
        order.setProxyPayLottery(proxyPayLottery);
        return order;
    }

    private static MemberFirstOrderSign sign(Long userId, String account, int signedTimes, BigDecimal granted) {
        MemberFirstOrderSign sign = new MemberFirstOrderSign();
        sign.setId(9L);
        sign.setUserId(userId);
        sign.setOrderId(7L);
        sign.setActualAccount(account);
        sign.setSignedTimes(signedTimes);
        sign.setTotalSignTimes(4);
        sign.setStatus("ACTIVE");
        sign.setGrantedBalance(granted);
        return sign;
    }
}
