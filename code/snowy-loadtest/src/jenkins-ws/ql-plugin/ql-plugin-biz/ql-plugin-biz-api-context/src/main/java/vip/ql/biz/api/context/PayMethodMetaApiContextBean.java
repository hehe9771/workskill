/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.biz.feign.PayMethodMetaFeign;

import java.util.List;
import java.util.Map;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "payMethodMetaApiProvider")
public class PayMethodMetaApiContextBean implements PayMethodMetaApi {

    private final PayMethodMetaFeign payMethodMetaFeign;

    @Override
    public void syncClientSceneAllowedMethods(Map<String, List<String>> sceneToMethods) {
        payMethodMetaFeign.syncClientSceneAllowedMethods(sceneToMethods);
    }

    @Override
    public void refreshCache() {
        payMethodMetaFeign.refreshCache();
    }
}
