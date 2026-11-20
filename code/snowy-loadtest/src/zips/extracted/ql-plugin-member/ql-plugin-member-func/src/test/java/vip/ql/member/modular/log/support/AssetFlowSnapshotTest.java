package vip.ql.member.modular.log.support;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class AssetFlowSnapshotTest {

    @Test
    void creditSubtractsPositiveDelta() {
        assertEquals(new BigDecimal("80.00"),
                AssetFlowSnapshot.before(new BigDecimal("100.00"), new BigDecimal("20.00")));
    }

    @Test
    void debitSubtractsNegativeDelta() {
        assertEquals(new BigDecimal("100.00"),
                AssetFlowSnapshot.before(new BigDecimal("70.00"), new BigDecimal("-30.00")));
    }

    @Test
    void missingAmountStaysEmpty() {
        assertNull(AssetFlowSnapshot.before(new BigDecimal("1"), null));
    }
}
