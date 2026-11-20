package vip.ql.common.id;

import com.baomidou.mybatisplus.core.incrementer.DefaultIdentifierGenerator;
import com.baomidou.mybatisplus.core.incrementer.IdentifierGenerator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(QlIdProperties.class)
public class QlIdentifierGeneratorConfig {

    @Bean
    public IdentifierGenerator identifierGenerator(QlIdProperties props) {
        if (props.getWorkerId() < 1 || props.getWorkerId() > 31) {
            throw new IllegalStateException("ql.id.worker-id 必须在 1–31");
        }
        return new DefaultIdentifierGenerator(props.getWorkerId(), props.getDatacenterId());
    }
}
