/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import vip.ql.biz.api.PayMethodMetaApi;
import vip.ql.common.consts.FeignConstant;

import java.util.List;
import java.util.Map;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "PayMethodMetaFeign", primary = false)
public interface PayMethodMetaFeign extends PayMethodMetaApi {

    @Override
    @PostMapping("/feign/biz/payMethodMeta/syncClientSceneAllowedMethods")
    void syncClientSceneAllowedMethods(@RequestBody Map<String, List<String>> sceneToMethods);

    @Override
    @PostMapping("/feign/biz/payMethodMeta/refreshCache")
    void refreshCache();
}
