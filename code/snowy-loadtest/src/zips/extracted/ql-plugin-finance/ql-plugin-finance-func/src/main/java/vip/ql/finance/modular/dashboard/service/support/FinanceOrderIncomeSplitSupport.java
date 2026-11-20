/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.ObjectUtil;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class FinanceOrderIncomeSplitSupport {

    private FinanceOrderIncomeSplitSupport() {
    }

    public record Leg(String method, BigDecimal amount) {
    }

    public static List<Leg> split(ShopOrder order) {
        return split(order, Set.of());
    }

    public static List<Leg> split(ShopOrder order, Set<String> cashCurrencyCodes) {
        List<Leg> legs = new ArrayList<>();
        if (order == null) {
            return legs;
        }
        BigDecimal pay = nvl(order.getPayAmount());
        BigDecimal random = nvl(order.getRandomMoney());
        BigDecimal balance = nvl(order.getBalanceDeductAmount());
        String payType = FinancePayMethodCashSupport.normalize(order.getPayType());
        if (FinancePayMethodCashSupport.BALANCE.equals(payType)) {
            add(legs, FinancePayMethodCashSupport.BALANCE, pay.subtract(random).max(BigDecimal.ZERO));
            add(legs, FinancePayMethodCashSupport.RANDOM_REDUCE, random);
            addCashCurrency(legs, order, cashCurrencyCodes);
            return legs;
        }
        BigDecimal cash = nvl(order.getCashAmount());
        if (balance.compareTo(BigDecimal.ZERO) > 0 && cash.compareTo(pay) == 0) {
            cash = pay.subtract(balance).subtract(random).max(BigDecimal.ZERO);
        } else if (cash.compareTo(BigDecimal.ZERO) == 0) {
            cash = pay.subtract(balance).subtract(random).max(BigDecimal.ZERO);
        }
        String channel = payType == null ? FinancePayMethodCashSupport.UNCLASSIFIED : payType;
        add(legs, channel, cash);
        add(legs, FinancePayMethodCashSupport.BALANCE, balance);
        add(legs, FinancePayMethodCashSupport.RANDOM_REDUCE, random);
        addCashCurrency(legs, order, cashCurrencyCodes);
        return legs;
    }

    /** 标成现金的货币抵扣，按人民币金额计入现金收入。实付金额里不含这笔。 */
    public static BigDecimal cashCurrencyIncome(Collection<ShopOrder> orders, Set<String> cashCurrencyCodes) {
        BigDecimal sum = BigDecimal.ZERO;
        if (orders == null || cashCurrencyCodes == null || cashCurrencyCodes.isEmpty()) {
            return sum;
        }
        for (ShopOrder order : orders) {
            String code = currencyCode(order);
            if (code != null && cashCurrencyCodes.contains(code)) {
                sum = sum.add(nvl(order.getCurrencyAmount()));
            }
        }
        return sum;
    }

    private static void addCashCurrency(List<Leg> legs, ShopOrder order, Set<String> cashCurrencyCodes) {
        String code = currencyCode(order);
        if (code != null && cashCurrencyCodes != null && cashCurrencyCodes.contains(code)) {
            add(legs, code, nvl(order.getCurrencyAmount()));
        }
    }

    private static String currencyCode(ShopOrder order) {
        if (order == null || order.getCurrencyCode() == null || order.getCurrencyCode().isBlank()) {
            return null;
        }
        return order.getCurrencyCode().trim().toUpperCase(Locale.ROOT);
    }

    private static void add(List<Leg> legs, String method, BigDecimal amount) {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
            legs.add(new Leg(method, amount));
        }
    }

    private static BigDecimal nvl(BigDecimal value) {
        return ObjectUtil.defaultIfNull(value, BigDecimal.ZERO);
    }
}
