/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.dev.api.context;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.dev.api.DevConfigApi;
import vip.ql.dev.feign.DevConfigFeign;

/**
 * 配置API上下文Bean
 *
 * @author yubaoshan
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class DevConfigApiContextBean implements DevConfigApi {

    final private DevConfigFeign devConfigFeign;

    /**
     * 根据键获取值
     *
     * @author yubaoshan
     * @date 2026/8/12 16:51
     **/
    @Override
    public String getValueByKey(String key) {
        return devConfigFeign.getValueByKey(key);
    }
}
