/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.common.consts.FeignConstant;

@FeignClient(name = FeignConstant.BIZ_APP, contextId = "MallMessageNotifyFeign", primary = false)
public interface MallMessageNotifyFeign extends MallMessageNotifyApi {

    @Override
    @PostMapping("/feign/biz/mallMessage/sendToUser")
    void sendToUser(@RequestParam(value = "userId", required = false) Long userId,
                    @RequestParam(value = "title", required = false) String title,
                    @RequestParam(value = "summary", required = false) String summary,
                    @RequestParam(value = "jumpUrl", required = false) String jumpUrl);
}
