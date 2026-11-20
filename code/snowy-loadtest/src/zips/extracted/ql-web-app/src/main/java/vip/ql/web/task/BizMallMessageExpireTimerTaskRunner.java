/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.web.task;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import vip.ql.biz.feign.BizMallMessageExpireFeign;
import vip.ql.common.timer.CommonTimerTaskRunner;

/**
 * 商城消息到期任务。本类在 web 被调度，实际扫描在 biz。
 */
@Slf4j
@Component
public class BizMallMessageExpireTimerTaskRunner implements CommonTimerTaskRunner {

    @Resource
    private BizMallMessageExpireFeign bizMallMessageExpireFeign;

    @Override
    public void action(String extJson) {
        Integer n = bizMallMessageExpireFeign.expireDue();
        log.info("商城消息到期处理完成，条数={}", n);
    }
}
