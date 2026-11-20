/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.dev.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;

/**
 * 配置Feign接口
 *
 * @author dongxiayu
 */
@FeignClient(name= FeignConstant.WEB_APP, contextId = "DevConfigFeign")
public interface DevConfigFeign {

    /**
     * 根据键获取值
     *
     * @author dongxiayu
     * @date 2026/8/11 12:36
     **/
    @PostMapping("/feign/dev/config/getValueByKey")
    String getValueByKey(@RequestParam("key") String key);

}