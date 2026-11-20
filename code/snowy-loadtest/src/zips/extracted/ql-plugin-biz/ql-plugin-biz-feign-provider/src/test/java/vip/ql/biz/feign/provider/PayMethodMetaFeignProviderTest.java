/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import vip.ql.biz.api.PayMethodMetaApi;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PayMethodMetaFeignProviderTest {

    private static PayMethodMetaFeignProvider provider(PayMethodMetaApi api) {
        PayMethodMetaFeignProvider provider = new PayMethodMetaFeignProvider();
        ReflectionTestUtils.setField(provider, "payMethodMetaApi", api);
        return provider;
    }

    @Test
    void refreshCacheDelegates() {
        PayMethodMetaApi api = mock(PayMethodMetaApi.class);
        PayMethodMetaFeignProvider provider = provider(api);
        provider.refreshCache();
        verify(api).refreshCache();
    }

    @Test
    void syncDelegates() {
        PayMethodMetaApi api = mock(PayMethodMetaApi.class);
        PayMethodMetaFeignProvider provider = provider(api);
        Map<String, List<String>> body = Map.of("H5", List.of("WECHAT"));
        provider.syncClientSceneAllowedMethods(body);
        verify(api).syncClientSceneAllowedMethods(body);
    }
}
