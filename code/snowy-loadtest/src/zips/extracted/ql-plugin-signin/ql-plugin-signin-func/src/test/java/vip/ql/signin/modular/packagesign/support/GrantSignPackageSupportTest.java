/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import org.junit.jupiter.api.Test;
import vip.ql.signin.api.support.GrantSignPackageSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrantSignPackageSupportTest {

    @Test
    void nullSeqTreatedAsOneForUniqueness() {
        assertEquals(1, GrantSignPackageSupport.normalizeExperienceSeq(null));
        assertEquals(1, GrantSignPackageSupport.normalizeExperienceSeq(0));
        assertEquals(3, GrantSignPackageSupport.normalizeExperienceSeq(3));
        assertTrue(GrantSignPackageSupport.isSameGrantKey(null, 1));
        assertTrue(GrantSignPackageSupport.isSameGrantKey(1, null));
        assertFalse(GrantSignPackageSupport.isSameGrantKey(null, 2));
        assertFalse(GrantSignPackageSupport.isSameGrantKey(2, 3));
        assertTrue(GrantSignPackageSupport.isSameGrantKey(2, 2));
    }

    @Test
    void skipGrantWhenRedPacketOffOrSignTimesNonPositive() {
        assertFalse(GrantSignPackageSupport.shouldGrant("N", 24));
        assertFalse(GrantSignPackageSupport.shouldGrant("Y", 0));
        assertFalse(GrantSignPackageSupport.shouldGrant("Y", null));
        assertTrue(GrantSignPackageSupport.shouldGrant("Y", 24));
        assertTrue(GrantSignPackageSupport.shouldGrant("y", 1));
    }

    @Test
    void missingSlotSkipsGrantEvenIfProductTimesWouldGrant() {
        Integer productSignTimes = 24;
        assertFalse(GrantSignPackageSupport.shouldGrant("Y", null, productSignTimes));
        assertFalse(GrantSignPackageSupport.shouldGrant("Y", null, null));
        Object presentSlot = new Object();
        assertTrue(GrantSignPackageSupport.shouldGrant("Y", presentSlot, 24));
        assertFalse(GrantSignPackageSupport.shouldGrant("Y", presentSlot, 0));
    }
}
