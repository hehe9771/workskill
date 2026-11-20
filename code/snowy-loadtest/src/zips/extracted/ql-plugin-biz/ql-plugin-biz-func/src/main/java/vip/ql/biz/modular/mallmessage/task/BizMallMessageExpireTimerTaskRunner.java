/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.mallmessage.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.biz.modular.mallmessage.service.BizMallMessageService;
import vip.ql.common.timer.CommonTimerTaskRunner;

import java.util.Date;

/**
 * 商城消息失效时间到期处理定时任务
 *
 * <p>扫描已发布且失效时间已到的消息，将状态置为已失效。
 * 在后台「运维 → 任务调度」中新增任务并选择本类，建议每分钟执行一次（cron 见运维文档）。</p>
 */
@Slf4j
@Component
public class BizMallMessageExpireTimerTaskRunner implements CommonTimerTaskRunner {

    @Resource
    private BizMallMessageService bizMallMessageService;

    @Override
    public void action(String extJson) {
        int n = bizMallMessageService.expireDue(new Date());
        log.info("商城消息到期处理完成，条数={}", n);
    }
}
