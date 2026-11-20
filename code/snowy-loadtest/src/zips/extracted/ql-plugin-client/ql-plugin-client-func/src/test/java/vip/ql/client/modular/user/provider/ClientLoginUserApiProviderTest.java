package vip.ql.client.modular.user.provider;

import org.junit.jupiter.api.Test;
import vip.ql.auth.core.pojo.ClientLoginUser;
import vip.ql.auth.core.pojo.SaBaseClientLoginUser;
import vip.ql.client.modular.user.entity.ClientUser;
import vip.ql.client.modular.user.service.ClientUserService;

import java.lang.reflect.Field;
import java.lang.reflect.Proxy;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class ClientLoginUserApiProviderTest {

    @Test
    void createClientUserWithPhoneCopiesOntoConcreteLoginUser() throws Exception {
        ClientUser saved = new ClientUser();
        saved.setId(12L);
        saved.setAccount("13800138000");
        saved.setName("13800138000");
        saved.setPhone("13800138000");
        ClientLoginUserApiProvider provider = providerReturning(saved, null);
        SaBaseClientLoginUser loginUser = provider.createClientUserWithPhone("13800138000");
        assertInstanceOf(ClientLoginUser.class, loginUser);
        assertEquals("12", loginUser.getId());
        assertEquals("13800138000", loginUser.getPhone());
    }

    @Test
    void createClientUserWithEmailCopiesOntoConcreteLoginUser() throws Exception {
        ClientUser saved = new ClientUser();
        saved.setId(13L);
        saved.setAccount("a@example.com");
        saved.setEmail("a@example.com");
        ClientLoginUserApiProvider provider = providerReturning(null, saved);
        SaBaseClientLoginUser loginUser = provider.createClientUserWithEmail("a@example.com");
        assertInstanceOf(ClientLoginUser.class, loginUser);
        assertEquals("13", loginUser.getId());
        assertEquals("a@example.com", loginUser.getEmail());
    }

    private static ClientLoginUserApiProvider providerReturning(ClientUser byPhone, ClientUser byEmail) throws Exception {
        ClientUserService service = (ClientUserService) Proxy.newProxyInstance(
                ClientUserService.class.getClassLoader(),
                new Class<?>[]{ClientUserService.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "createUserWithPhone" -> byPhone;
                    case "createUserWithEmail" -> byEmail;
                    default -> null;
                });
        ClientLoginUserApiProvider provider = new ClientLoginUserApiProvider();
        Field field = ClientLoginUserApiProvider.class.getDeclaredField("clientUserService");
        field.setAccessible(true);
        field.set(provider, service);
        return provider;
    }
}
