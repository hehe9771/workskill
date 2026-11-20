/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.api.support;

import org.junit.jupiter.api.Test;
import vip.ql.signin.api.result.SignInRules;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SignInOneClickSupportTest {

    @Test
    void showAndDrawCount() {
        assertEquals(false, SignInOneClickSupport.show("MEMBER", rules(true, false, false), "DENY"));
        assertEquals(true, SignInOneClickSupport.show("MEMBER", rules(false, false, false), "ALLOW"));
        assertEquals(false, SignInOneClickSupport.show("MEMBER", rules(false, false, false), null));
        assertEquals(true, SignInOneClickSupport.show("MEMBER", rules(true, false, false), null));
        assertEquals(true, SignInOneClickSupport.show("STATION", rules(false, false, true), null));
        assertEquals(2, SignInOneClickSupport.drawCount(false, 5, 2));
        assertEquals(4, SignInOneClickSupport.drawCount(true, 1, 4));
        assertEquals(0, SignInOneClickSupport.drawCount(true, 3, 0));
    }

    private static SignInRules rules(boolean member, boolean promoter, boolean station) {
        SignInRules rules = new SignInRules();
        rules.setOneClickMember(member);
        rules.setOneClickPromoter(promoter);
        rules.setOneClickStation(station);
        return rules;
    }
}
