/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.biz.feign.MallMessageNotifyFeign;

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "mallMessageNotifyApiProvider")
public class MallMessageNotifyApiContextBean implements MallMessageNotifyApi {

    private final MallMessageNotifyFeign mallMessageNotifyFeign;

    @Override
    public void sendToUser(Long userId, String title, String summary, String jumpUrl) {
        mallMessageNotifyFeign.sendToUser(userId, title, summary, jumpUrl);
    }
}
