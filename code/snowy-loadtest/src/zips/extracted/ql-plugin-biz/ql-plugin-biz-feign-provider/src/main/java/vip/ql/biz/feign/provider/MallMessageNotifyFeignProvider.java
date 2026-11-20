/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.biz.feign.MallMessageNotifyFeign;

/**
 * 必须按名称注入本地实现，避免 Feign 代理打回本机。
 */
@RestController
public class MallMessageNotifyFeignProvider implements MallMessageNotifyFeign {

    @Resource(name = "mallMessageNotifyApiProvider")
    private MallMessageNotifyApi mallMessageNotifyApi;

    @Override
    public void sendToUser(Long userId, String title, String summary, String jumpUrl) {
        mallMessageNotifyApi.sendToUser(userId, title, summary, jumpUrl);
    }
}
