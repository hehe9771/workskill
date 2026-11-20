/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.core.config;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Long 雪花 ID 必须序列化为 JSON 字符串，避免前端 Number 精度丢失。
 */
class JacksonConfigureLongSerializationTest {

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new JacksonConfigure().jacksonObjectMapper(new Jackson2ObjectMapperBuilder());
    }

    @Test
    void serializesSnowflakeLongAsJsonString() throws Exception {
        JsonNode node = objectMapper.readTree(objectMapper.writeValueAsString(new IdHolder(9007199254740993L)));
        assertTrue(node.get("id").isTextual(), "id must be JSON string, not number");
        assertEquals("9007199254740993", node.get("id").asText());
    }

    @Test
    void serializesSmallLongAsJsonString() throws Exception {
        JsonNode node = objectMapper.readTree(objectMapper.writeValueAsString(new IdHolder(1L)));
        assertTrue(node.get("id").isTextual(), "id must be JSON string, not number");
        assertEquals("1", node.get("id").asText());
    }

    static class IdHolder {
        public Long id;

        IdHolder(Long id) {
            this.id = id;
        }
    }
}
