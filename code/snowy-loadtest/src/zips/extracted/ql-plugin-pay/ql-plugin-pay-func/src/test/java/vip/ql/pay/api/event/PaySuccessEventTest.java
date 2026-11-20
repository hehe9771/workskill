package vip.ql.pay.api.event;

import org.junit.jupiter.api.Test;
import java.util.Date;
import static org.junit.jupiter.api.Assertions.*;

class PaySuccessEventTest {

    @Test
    void fiveArgConstructorIsNotInternalSync() {
        PaySuccessEvent event = new PaySuccessEvent(this, "NO-1", "T1", "1.00", "WXPAY", new Date());
        assertFalse(event.isInternalSync());
    }

    @Test
    void sixArgConstructorKeepsFlag() {
        PaySuccessEvent event = new PaySuccessEvent(this, "NO-1", "T1", "15.00", "BALANCE", new Date(), true);
        assertTrue(event.isInternalSync());
        assertEquals("NO-1", event.getOutTradeNo());
    }
}
