/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.config;

import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.balance.service.MemberBalanceAsyncTransferService;

/**
 * 会员余额异步转账Scheduler
 *
 * @author lyq
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.member.balance.transfer.async.enabled", havingValue = "true", matchIfMissing = true)
public class MemberBalanceAsyncTransferScheduler {

    @Resource
    private MemberBalanceAsyncTransferService memberBalanceAsyncTransferService;

    /** 每 15 秒扫 PENDING 入账 */
    @Scheduled(fixedDelayString = "${ql.member.balance.transfer.async.delay-ms:15000}")
    public void processPending() {
        try {
            memberBalanceAsyncTransferService.processPendingBatch(50);
        } catch (Exception e) {
            log.error("用户余额异步转账调度失败", e);
        }
    }
}
