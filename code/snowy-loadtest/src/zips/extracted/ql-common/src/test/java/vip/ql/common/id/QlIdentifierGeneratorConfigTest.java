package vip.ql.common.id;

import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class QlIdentifierGeneratorConfigTest {

    @Test
    void createsGeneratorWithValidWorkerId() {
        QlIdProperties props = new QlIdProperties();
        props.setWorkerId(3);
        props.setDatacenterId(1);

        QlIdentifierGeneratorConfig config = new QlIdentifierGeneratorConfig();
        IdentifierGenerator generator = config.identifierGenerator(props);

        assertNotNull(generator);
        Number id = generator.nextId(new Object());
        assertTrue(id.longValue() > 0);
        int digits = String.valueOf(id.longValue()).length();
        assertTrue(digits >= 18 && digits <= 19, "expected 18-19 digit snowflake id, got " + digits);
    }

    @Test
    void rejectsWorkerIdOutOfRange() {
        QlIdProperties props = new QlIdProperties();
        props.setWorkerId(32);

        QlIdentifierGeneratorConfig config = new QlIdentifierGeneratorConfig();
        assertThrows(IllegalStateException.class, () -> config.identifierGenerator(props));
    }

    @Test
    void defaultIdentifierGeneratorConstructorExists() {
        DefaultIdentifierGenerator generator = new DefaultIdentifierGenerator(1L, 1L);
        assertNotNull(generator.nextId(new Object()));
    }
}
