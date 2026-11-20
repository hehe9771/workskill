/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;
import vip.ql.common.exception.CommonException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SignInAccountSupportTest {

    @Test
    void requireAccountAcceptsThreeZones() {
        assertEquals("BALANCE", SignInAccountSupport.requireAccount("balance"));
        assertEquals("COMMISSION", SignInAccountSupport.requireAccount("COMMISSION"));
        assertEquals("SUBSIDY", SignInAccountSupport.requireAccount(" subsidy "));
    }

    @Test
    void requireAccountRejectsBlank() {
        CommonException ex = assertThrows(CommonException.class, () -> SignInAccountSupport.requireAccount(" "));
        assertEquals("请选择抽奖账户", ex.getMessage());
    }

    @Test
    void requireAccountRejectsUnknown() {
        CommonException ex = assertThrows(CommonException.class, () -> SignInAccountSupport.requireAccount("VOUCHER"));
        assertEquals("抽奖账户不正确", ex.getMessage());
    }
}
