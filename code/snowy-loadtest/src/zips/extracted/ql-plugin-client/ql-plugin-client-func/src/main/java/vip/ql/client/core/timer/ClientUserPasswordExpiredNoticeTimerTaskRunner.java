/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.client.core.timer;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.client.modular.user.service.ClientUserService;
import vip.ql.common.timer.CommonTimerTaskRunner;

/**
 * 通知用户密码即将到期定时类
 *
 * @author xuyuxiang
 **/
@Slf4j
@Component
public class ClientUserPasswordExpiredNoticeTimerTaskRunner implements CommonTimerTaskRunner {

    @Resource
    private ClientUserService clientUserService;

    @Override
    public void action(String extJson) {
        // 通知用户密码即将到期
        clientUserService.noticeUserPasswordAboutToExpired();
    }
}
