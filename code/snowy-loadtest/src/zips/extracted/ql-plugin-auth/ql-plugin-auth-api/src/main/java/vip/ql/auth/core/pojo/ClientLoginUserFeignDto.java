/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.auth.core.pojo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Getter;
import lombok.Setter;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * member-app → web-app 的 C 端登录用户 Feign 载荷。
 * 不能继承 {@link ClientLoginUser}：父类 password 带 {@code @JsonIgnore}，
 * Spring MVC Jackson 序列化时会丢掉哈希，登录就会误报「密码错误」。
 */
@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonSerialize(using = ClientLoginUserFeignDto.JacksonSerializer.class)
@JsonDeserialize(using = ClientLoginUserFeignDto.JacksonDeserializer.class)
public class ClientLoginUserFeignDto {

    private ClientLoginUser user;

    private String password;

    public static ClientLoginUserFeignDto of(ClientLoginUser user) {
        if (user == null) {
            return null;
        }
        ClientLoginUserFeignDto dto = new ClientLoginUserFeignDto();
        dto.setUser(user);
        dto.setPassword(user.getPassword());
        return dto;
    }

    public ClientLoginUser restore() {
        if (user == null) {
            return null;
        }
        if (StrUtil.isNotBlank(password)) {
            user.setPassword(password);
        }
        return user;
    }

    public String toJsonString() {
        Map<String, Object> map = user == null
                ? new LinkedHashMap<>()
                : BeanUtil.beanToMap(user, false, true);
        map.put("password", password);
        return JSONUtil.toJsonStr(map, JSONConfig.create().setIgnoreNullValue(false));
    }

    public static ClientLoginUserFeignDto fromJson(String json) {
        if (StrUtil.isBlank(json) || "null".equalsIgnoreCase(json.trim())) {
            return null;
        }
        JSONObject obj = JSONUtil.parseObj(json);
        if (obj.containsKey("user") && obj.get("user") instanceof JSONObject nested) {
            String hash = obj.getStr("password");
            obj = nested;
            if (StrUtil.isNotBlank(hash) && StrUtil.isBlank(obj.getStr("password"))) {
                obj.set("password", hash);
            }
        }
        ClientLoginUser parsed = JSONUtil.toBean(obj, ClientLoginUser.class);
        if (parsed == null) {
            return null;
        }
        String hash = obj.getStr("password");
        if (StrUtil.isNotBlank(hash)) {
            parsed.setPassword(hash);
        }
        ClientLoginUserFeignDto dto = new ClientLoginUserFeignDto();
        dto.setUser(parsed);
        dto.setPassword(hash);
        return dto;
    }

    public static class JacksonSerializer extends JsonSerializer<ClientLoginUserFeignDto> {
        @Override
        public void serialize(ClientLoginUserFeignDto value, JsonGenerator gen,
                              SerializerProvider serializers) throws IOException {
            if (value == null) {
                gen.writeNull();
                return;
            }
            gen.writeRawValue(value.toJsonString());
        }
    }

    public static class JacksonDeserializer extends JsonDeserializer<ClientLoginUserFeignDto> {
        @Override
        public ClientLoginUserFeignDto deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
            JsonNode node = p.readValueAsTree();
            if (node == null || node.isNull()) {
                return null;
            }
            return ClientLoginUserFeignDto.fromJson(node.toString());
        }
    }
}
