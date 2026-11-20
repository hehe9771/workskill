/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import org.junit.jupiter.api.Test;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FinanceOrderIncomeSplitSupportTest {

    @Test
    void splitWxMixedAndRandomSumsToPayAmount() {
        ShopOrder order = new ShopOrder();
        order.setPayType("20");
        order.setPayAmount(new BigDecimal("10.00"));
        order.setBalanceDeductAmount(new BigDecimal("6.00"));
        order.setRandomMoney(new BigDecimal("0.05"));
        order.setCashAmount(new BigDecimal("3.95"));
        List<FinanceOrderIncomeSplitSupport.Leg> legs = FinanceOrderIncomeSplitSupport.split(order);
        BigDecimal sum = legs.stream().map(FinanceOrderIncomeSplitSupport.Leg::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("10.00").compareTo(sum));
        assertEquals(new BigDecimal("3.95"), amountOf(legs, FinancePayMethodCashSupport.WECHAT));
        assertEquals(new BigDecimal("6.00"), amountOf(legs, FinancePayMethodCashSupport.BALANCE));
        assertEquals(new BigDecimal("0.05"), amountOf(legs, FinancePayMethodCashSupport.RANDOM_REDUCE));
        assertEquals(false, FinancePayMethodCashSupport.isCash(FinancePayMethodCashSupport.RANDOM_REDUCE));
    }

    @Test
    void splitCashCurrencyAddsRmbOutsidePayAmount() {
        ShopOrder order = new ShopOrder();
        order.setPayType("20");
        order.setPayAmount(new BigDecimal("8.00"));
        order.setCashAmount(new BigDecimal("8.00"));
        order.setCurrencyCode("gold");
        order.setCurrencyAmount(new BigDecimal("2.00"));
        List<FinanceOrderIncomeSplitSupport.Leg> legs = FinanceOrderIncomeSplitSupport.split(order, Set.of("GOLD"));
        assertEquals(new BigDecimal("8.00"), amountOf(legs, FinancePayMethodCashSupport.WECHAT));
        assertEquals(new BigDecimal("2.00"), amountOf(legs, "GOLD"));
        assertEquals(new BigDecimal("2.00"),
                FinanceOrderIncomeSplitSupport.cashCurrencyIncome(List.of(order), Set.of("GOLD")));
        assertEquals(true, FinancePayMethodCashSupport.isCash("GOLD", Set.of("GOLD")));
    }

    @Test
    void splitNonCashCurrencyStaysOutOfCashIncome() {
        ShopOrder order = new ShopOrder();
        order.setPayType("20");
        order.setPayAmount(new BigDecimal("8.00"));
        order.setCashAmount(new BigDecimal("8.00"));
        order.setCurrencyCode("POINTS");
        order.setCurrencyAmount(new BigDecimal("2.00"));
        List<FinanceOrderIncomeSplitSupport.Leg> legs = FinanceOrderIncomeSplitSupport.split(order, Set.of());
        assertEquals(BigDecimal.ZERO, amountOf(legs, "POINTS"));
        assertEquals(false, FinancePayMethodCashSupport.isCash("POINTS", Set.of()));
        assertEquals(true, FinancePayMethodCashSupport.countsAsCashIncome(null, "WECHAT"));
        assertEquals(false, FinancePayMethodCashSupport.countsAsCashIncome(Boolean.FALSE, "WECHAT"));
    }

    @Test
    void splitPureBalanceGoesToBalance() {
        ShopOrder order = new ShopOrder();
        order.setPayType("BALANCE");
        order.setPayAmount(new BigDecimal("10.00"));
        order.setCashAmount(new BigDecimal("10.00"));
        List<FinanceOrderIncomeSplitSupport.Leg> legs = FinanceOrderIncomeSplitSupport.split(order);
        assertEquals(new BigDecimal("10.00"), amountOf(legs, FinancePayMethodCashSupport.BALANCE));
    }

    private static BigDecimal amountOf(List<FinanceOrderIncomeSplitSupport.Leg> legs, String method) {
        return legs.stream().filter(leg -> method.equals(leg.method())).map(FinanceOrderIncomeSplitSupport.Leg::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
