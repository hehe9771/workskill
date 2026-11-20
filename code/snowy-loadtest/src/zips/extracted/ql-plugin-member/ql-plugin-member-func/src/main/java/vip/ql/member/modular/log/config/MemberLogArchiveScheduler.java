/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.log.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.log.service.MemberLogArchiveService;

/**
 * 会员资产流水月归档调度。
 *
 * @author lyq
 */
@Component
@ConditionalOnProperty(name = "ql.member.log.archive.enabled", havingValue = "true")
public class MemberLogArchiveScheduler {

    private final MemberLogArchiveService archiveService;

    public MemberLogArchiveScheduler(MemberLogArchiveService archiveService) {
        this.archiveService = archiveService;
    }

    @Scheduled(cron = "${ql.member.log.archive.cron:0 15 2 * * ?}")
    public void archiveExpiredLogs() {
        archiveService.archiveExpiredLogs();
    }
}
