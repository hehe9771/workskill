package vip.ql.pay.modular.channel.support;

import org.junit.jupiter.api.Test;
import vip.ql.pay.modular.channel.entity.PayRouteMerchant;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PayMerchantPickerTest {

    @Test
    void roundRobinPicksMinCallCount() {
        PayRouteMerchant a = link(1L, 1, 5L);
        PayRouteMerchant b = link(2L, 1, 1L);
        assertEquals(2L, PayMerchantPicker.pick(List.of(a, b), 1).getId());
    }

    @Test
    void randomPicksFromList() {
        PayRouteMerchant only = link(1L, 1, 0L);
        assertEquals(1L, PayMerchantPicker.pick(List.of(only), 3).getId());
    }

    @Test
    void emptyReturnsNull() {
        assertNull(PayMerchantPicker.pick(List.of(), 1));
    }

    @Test
    void weightPicksFirstTierWithZeroRandom() {
        PayRouteMerchant a = link(1L, 1, 0L);
        PayRouteMerchant b = link(2L, 2, 0L);
        assertEquals(1L, PayMerchantPicker.pick(List.of(a, b), 2, () -> 0.0).getId());
    }

    private static PayRouteMerchant link(Long id, int weight, long callCount) {
        PayRouteMerchant m = new PayRouteMerchant();
        m.setId(id);
        m.setWeight(weight);
        m.setCallCount(callCount);
        return m;
    }
}
