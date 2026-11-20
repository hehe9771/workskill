/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.provider;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.biz.modular.mallmessage.param.BizMallMessageSaveParam;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;

import java.util.List;

/**
 * 指定用户站内信。biz-app 上以本实现为准，避免打到 Feign 自己调自己。
 */
@Primary
@Service("mallMessageNotifyApiProvider")
public class MallMessageNotifyApiProvider implements MallMessageNotifyApi {

    @Resource
    private BizMallMessageService bizMallMessageService;

    @Override
    public void sendToUser(Long userId, String title, String summary, String jumpUrl) {
        if (userId == null || StrUtil.isBlank(title) || StrUtil.isBlank(jumpUrl)) {
            return;
        }
        String text = StrUtil.blankToDefault(summary, title);
        BizMallMessageSaveParam message = new BizMallMessageSaveParam();
        message.setTitle(title);
        message.setSummary(text);
        message.setContent("<p>" + title + "</p><p>" + text + "</p>");
        message.setMessageType("BUSINESS");
        message.setTargetType(60);
        message.setTargetIds(List.of(String.valueOf(userId)));
        message.setJumpType("INTERNAL");
        message.setJumpUrl(jumpUrl);
        message.setSendMode("IMMEDIATE");
        message.setPriority(1);
        bizMallMessageService.publish(message);
    }
}
