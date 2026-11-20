/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.core.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.JsonStreamContext;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.module.SimpleModule;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Date;
import java.util.Map;

/**
 * Jackson 序列化配置。
 * C 端 APP 请求把 null 改成类型默认值，避免客户端解析空字段报错；
 * Long / BigInteger 超过 JS 安全整数时改成字符串，防止前端精度丢失。
 *
 * @author lyq
 */
@Configuration
public class JacksonConfigure {

    /** 当前请求是否走 C 端 APP 路径，序列化时按线程读取 */
    private static final ThreadLocal<Boolean> IS_APP_REQUEST = ThreadLocal.withInitial(() -> false);

    /**
     * 主 ObjectMapper：APP 空值默认化 + 大整数转字符串
     */
    @Bean
    @Primary
    @ConditionalOnMissingBean(ObjectMapper.class)
    public ObjectMapper jacksonObjectMapper(Jackson2ObjectMapperBuilder builder) {
        ObjectMapper objectMapper = builder.createXmlMapper(false).build();

        objectMapper.getSerializerProvider().setNullValueSerializer(new JsonSerializer<>() {
            @Override
            public void serialize(Object value, JsonGenerator gen, SerializerProvider provider) throws IOException {
                // APP 端把 null 写成空串/0/[]，管理端保持 JSON null
                if (IS_APP_REQUEST.get()) {
                    handleNullValue(gen);
                } else {
                    gen.writeNull();
                }
            }

            private void handleNullValue(JsonGenerator gen) throws IOException {
                JsonStreamContext context = gen.getOutputContext();
                if (context.inObject()) {
                    String fieldName = context.getCurrentName();
                    Object currentObj = context.getCurrentValue();
                    if (currentObj != null) {
                        Class<?> clazz = currentObj.getClass();
                        Field field = getField(clazz, fieldName);
                        if (field != null) {
                            // 按字段类型写 0 / "" / [] / {}
                            setDefaultByType(field.getType(), gen);
                            return;
                        }
                    }
                }
                // 找不到字段类型时按空串处理
                gen.writeString("");
            }

            private Field getField(Class<?> clazz, String fieldName) {
                try {
                    Field field = clazz.getDeclaredField(fieldName);
                    field.setAccessible(true);
                    return field;
                } catch (NoSuchFieldException e) {
                    // 查找父类字段
                    Class<?> superClass = clazz.getSuperclass();
                    while (superClass != null) {
                        try {
                            Field field = superClass.getDeclaredField(fieldName);
                            field.setAccessible(true);
                            return field;
                        } catch (NoSuchFieldException ex) {
                            superClass = superClass.getSuperclass();
                        }
                    }
                }
                return null;
            }

            private void setDefaultByType(Class<?> type, JsonGenerator gen) throws IOException {
                if (type.isPrimitive()) {
                    handlePrimitive(type, gen);
                } else if (type == String.class) {
                    gen.writeString("");
                } else if (Number.class.isAssignableFrom(type)) {
                    gen.writeNumber(0);
                } else if (type == Boolean.class) {
                    gen.writeBoolean(false);
                } else if (type == Date.class) {
                    gen.writeString("");
                } else if (type.isArray() || Collection.class.isAssignableFrom(type)) {
                    gen.writeStartArray();
                    gen.writeEndArray();
                } else if (Map.class.isAssignableFrom(type)) {
                    gen.writeStartObject();
                    gen.writeEndObject();
                } else {
                    gen.writeStartObject();
                    gen.writeEndObject();
                }
            }

            private void handlePrimitive(Class<?> type, JsonGenerator gen) throws IOException {
                if (type == int.class) {
                    gen.writeNumber(0);
                } else if (type == long.class) {
                    gen.writeNumber(0L);
                } else if (type == double.class) {
                    gen.writeNumber(0.0);
                } else if (type == float.class) {
                    gen.writeNumber(0.0f);
                } else if (type == boolean.class) {
                    gen.writeBoolean(false);
                } else if (type == char.class) {
                    gen.writeString(String.valueOf('\0'));
                } else {
                    gen.writeNull();
                }
            }
        });

        // Long / BigInteger 一律序列化为字符串，防止前端精度丢失
        JsonSerializer<Long> longSerializer = new JsonSerializer<>() {
            private static final long JS_MAX_SAFE_INTEGER = 9007199254740991L;

            @Override
            public void serialize(Long value, JsonGenerator gen, SerializerProvider provider) throws IOException {
                if (value == null) {
                    gen.writeNull();
                    return;
                }
                if (value <= JS_MAX_SAFE_INTEGER && value >= -JS_MAX_SAFE_INTEGER) {
                    gen.writeNumber(value);
                } else {
                    gen.writeString(value.toString());
                }
            }
        };
        // BIGINT UNSIGNED 经 JDBC 是 BigInteger，同样要防精度丢失
        JsonSerializer<java.math.BigInteger> bigIntSerializer = new JsonSerializer<>() {
            @Override
            public void serialize(java.math.BigInteger value, JsonGenerator gen, SerializerProvider provider) throws IOException {
                if (value == null) {
                    gen.writeNull();
                    return;
                }
                gen.writeString(value.toString());
            }
        };
        objectMapper.registerModule(new SimpleModule() {{
            addSerializer(Long.class, longSerializer);
            addSerializer(Long.TYPE, longSerializer);
            addSerializer(java.math.BigInteger.class, bigIntSerializer);
        }});

        return objectMapper;
    }

    /**
     * 按请求路径标记是否 APP 端，请求结束后清掉 ThreadLocal，避免线程复用串数据
     */
    @Bean
    public WebMvcConfigurer webMvcConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addInterceptors(InterceptorRegistry registry) {
                registry.addInterceptor(new HandlerInterceptor() {
                    @Override
                    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
                        IS_APP_REQUEST.set(isAppRequest(request));
                        return true;
                    }

                    @Override
                    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
                        IS_APP_REQUEST.remove();
                    }
                });
            }
        };
    }

    /**
     * C 端 APP / 登录接口视为移动端请求
     */
    private boolean isAppRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        return path.startsWith("/client/c/app/") || path.startsWith("/auth/c/");
    }
}
