/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SignInIdentityResolverTest {

    @Test
    void emptyJsonIsMember() {
        assertEquals(SignInIdentityResolver.MEMBER, SignInIdentityResolver.resolve(""));
        assertEquals(SignInIdentityResolver.MEMBER, SignInIdentityResolver.resolve("[]"));
        assertEquals(SignInIdentityResolver.MEMBER, SignInIdentityResolver.resolve(null));
    }

    @Test
    void deliveryStationIsStation() {
        assertEquals(SignInIdentityResolver.STATION, SignInIdentityResolver.resolve(roles("deliveryStation")));
    }

    @Test
    void customStationmasterIsPromoter() {
        assertEquals(SignInIdentityResolver.PROMOTER, SignInIdentityResolver.resolve(roles("custom_stationmaster")));
    }

    @Test
    void stationBeatsPromoterWhenBothPresent() {
        assertEquals(SignInIdentityResolver.STATION,
                SignInIdentityResolver.resolve(roles("deliveryStation", "custom_meng")));
    }

    @Test
    void historicProviderAIsPromoter() {
        assertEquals(SignInIdentityResolver.PROMOTER, SignInIdentityResolver.resolve(roles("providerA")));
    }

    @Test
    void customCarIsStation() {
        assertEquals(SignInIdentityResolver.STATION, SignInIdentityResolver.resolve(roles("custom_car")));
    }

    private static String roles(String... codes) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < codes.length; i++) {
            if (i > 0) {
                json.append(',');
            }
            json.append("{\"beneficiaryCode\":\"").append(codes[i]).append("\",\"status\":\"active\"}");
        }
        json.append(']');
        return json.toString();
    }
}
