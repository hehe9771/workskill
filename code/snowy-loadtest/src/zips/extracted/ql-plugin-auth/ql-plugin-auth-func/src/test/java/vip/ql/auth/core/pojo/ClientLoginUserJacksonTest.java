package vip.ql.auth.core.pojo;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * C 端登录用户 Feign 载荷必须带上 password。
 * 父类字段有 {@code @JsonIgnore}，继承 ClientLoginUser 再给 Spring MVC Jackson 序列化会丢掉哈希。
 */
class ClientLoginUserJacksonTest {

    @Test
    void jacksonMustWritePasswordOnFeignDto() throws Exception {
        ObjectMapper om = new ObjectMapper();
        String json = om.writeValueAsString(ClientLoginUserFeignDto.of(sampleUser()));
        assertTrue(json.contains("sm3-or-sha-hash-value"),
                "Spring MVC Jackson must include password hash, got: " + json);

        ClientLoginUser restored = om.readValue(json, ClientLoginUserFeignDto.class).restore();
        assertEquals("sm3-or-sha-hash-value", restored.getPassword());
        assertEquals("13800138000", restored.getAccount());
    }

    @Test
    void jsonStringRoundTripKeepsPasswordHash() {
        String json = ClientLoginUserFeignDto.of(sampleUser()).toJsonString();
        assertTrue(json.contains("sm3-or-sha-hash-value"),
                "Feign JSON must include password hash, got: " + json);

        ClientLoginUser restored = ClientLoginUserFeignDto.fromJson(json).restore();
        assertEquals("sm3-or-sha-hash-value", restored.getPassword());
        assertEquals("13800138000", restored.getAccount());
    }

    @Test
    void flatUserJsonRestoresAccountInsteadOfNull() {
        String json = """
                {"id":"1001","account":"13800138000","phone":"13800138000",\
                "userStatus":"ENABLE","enabled":true,"password":"sm3-or-sha-hash-value"}
                """;

        ClientLoginUser restored = ClientLoginUserFeignDto.fromJson(json).restore();
        assertNotNull(restored, "flat Feign JSON must restore a user, otherwise login shows 账号错误");
        assertEquals("1001", restored.getId());
        assertEquals("13800138000", restored.getAccount());
        assertEquals("sm3-or-sha-hash-value", restored.getPassword());
    }

    private static ClientLoginUser sampleUser() {
        ClientLoginUser user = new ClientLoginUser();
        user.setId("1001");
        user.setAccount("13800138000");
        user.setPhone("13800138000");
        user.setUserStatus("ENABLE");
        user.setPassword("sm3-or-sha-hash-value");
        return user;
    }
}
