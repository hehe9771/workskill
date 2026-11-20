/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.biz.feign.PayMethodMetaFeign;

import java.util.List;
import java.util.Map;

/**
 * 支付方式元数据 Feign 服务端（部署于 ql-biz-app）。
 * 必须按名称注入本地 payMethodMetaApiProvider：PayMethodMetaFeign 继承 PayMethodMetaApi，
 * 裸注入 PayMethodMetaApi 可能拿到 Feign 代理，形成本机自调用死循环并拖垮 Tomcat 线程池。
 *
 * @author lyq
 */
@RestController
public class PayMethodMetaFeignProvider implements PayMethodMetaFeign {

    @Resource(name = "payMethodMetaApiProvider")
    private PayMethodMetaApi payMethodMetaApi;

    @Override
    public void syncClientSceneAllowedMethods(Map<String, List<String>> sceneToMethods) {
        payMethodMetaApi.syncClientSceneAllowedMethods(sceneToMethods);
    }

    @Override
    public void refreshCache() {
        payMethodMetaApi.refreshCache();
    }
}
