/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.degrade;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HotspotAdmissionTest {

    @Test
    void rejectsWhenPermitsAreHeld() {
        HotspotAdmission admission = new HotspotAdmission();
        AtomicInteger entered = new AtomicInteger();
        admission.call(HotspotAdmission.SIGN_IN, 1, () -> {
            entered.incrementAndGet();
            assertThrows(CommonException.class,
                    () -> admission.call(HotspotAdmission.SIGN_IN, 1, () -> null));
            return null;
        });
        assertEquals(1, entered.get());
        admission.call(HotspotAdmission.SIGN_IN, 1, () -> "again");
    }

    @Test
    void zeroMeansUnlimitedAndNamesAreSeparate() {
        HotspotAdmission admission = new HotspotAdmission();
        admission.call(HotspotAdmission.WITHDRAW, 1, () -> {
            admission.call(HotspotAdmission.SIGN_IN, 0, () -> "open");
            assertThrows(CommonException.class,
                    () -> admission.call(HotspotAdmission.WITHDRAW, 1, () -> null));
            return null;
        });
    }
}
