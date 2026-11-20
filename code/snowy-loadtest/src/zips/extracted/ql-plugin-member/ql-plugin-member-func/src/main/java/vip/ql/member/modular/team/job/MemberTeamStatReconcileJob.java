/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.job;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.entity.UserTeamClosure;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.enums.MemberClosureStatusEnum;
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.util.Date;
import java.util.List;

/**
 * 团队统计对账：抽样 READY 用户，比对 stat 与 agent_user / closure 计数，偏差则修复。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.member.team.reconcile-enabled", havingValue = "true", matchIfMissing = true)
public class MemberTeamStatReconcileJob {

    static final int DEFAULT_BATCH_SIZE = 200;

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Resource
    private UserTeamClosureMapper closureMapper;

    @Resource
    private UserTeamStatMapper statMapper;

    @Resource
    private MemberTeamStatService teamStatService;

    @Value("${ql.member.team.reconcile-batch-size:200}")
    private int batchSize;

    private long cursorUserId = 0L;

    @Scheduled(cron = "${ql.member.team.reconcile-cron:0 0 * * * ?}")
    public void run() {
        try {
            reconcileBatch();
        } catch (Exception e) {
            log.error("member team stat reconcile failed", e);
        }
    }

    /**
     * 按 userId 游标分页抽取 READY 用户，逐条对账；游标扫完后从头继续。
     *
     * @return 本批修复条数
     */
    public int reconcileBatch() {
        int limit = batchSize <= 0 ? DEFAULT_BATCH_SIZE : batchSize;
        List<MemberReferrer> readyUsers = listReadyUsersAfter(cursorUserId, limit);
        if (readyUsers.isEmpty() && cursorUserId > 0L) {
            cursorUserId = 0L;
            readyUsers = listReadyUsersAfter(cursorUserId, limit);
        }
        int fixed = 0;
        for (MemberReferrer referrer : readyUsers) {
            if (reconcileUser(referrer.getUserId())) {
                fixed++;
            }
        }
        if (!readyUsers.isEmpty()) {
            cursorUserId = readyUsers.get(readyUsers.size() - 1).getUserId();
        }
        return fixed;
    }

    /**
     * 单用户对账：direct_count vs parent 计数；team_count vs closure ancestor 计数。
     *
     * @return 是否发生修复
     */
    boolean reconcileUser(Long userId) {
        if (userId == null) {
            return false;
        }
        UserTeamStat stat = teamStatService.getOrCreate(userId);
        int actualDirect = countDirectReferrals(userId);
        int actualTeam = countClosureDescendants(userId);
        int storedDirect = nullToZero(stat.getDirectCount());
        int storedTeam = nullToZero(stat.getTeamCount());
        if (storedDirect == actualDirect && storedTeam == actualTeam) {
            return false;
        }
        log.warn("team stat drift userId={} direct {}->{} team {}->{}",
                userId, storedDirect, actualDirect, storedTeam, actualTeam);
        stat.setDirectCount(actualDirect);
        stat.setTeamCount(actualTeam);
        stat.setStatVersion(nullToZeroLong(stat.getStatVersion()) + 1);
        stat.setUpdateTime(new Date());
        statMapper.updateById(stat);
        return true;
    }

    private List<MemberReferrer> listReadyUsersAfter(long afterUserId, int limit) {
        return referrerMapper.selectList(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getClosureStatus, MemberClosureStatusEnum.READY.getValue())
                .gt(MemberReferrer::getUserId, afterUserId)
                .orderByAsc(MemberReferrer::getUserId)
                .last("LIMIT " + limit));
    }

    private int countDirectReferrals(Long userId) {
        Long count = referrerMapper.selectCount(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getParentUserId, userId));
        return count == null ? 0 : count.intValue();
    }

    private int countClosureDescendants(Long userId) {
        Long count = closureMapper.selectCount(new LambdaQueryWrapper<UserTeamClosure>()
                .eq(UserTeamClosure::getAncestorId, userId));
        return count == null ? 0 : count.intValue();
    }

    private static int nullToZero(Integer value) {
        return value == null ? 0 : value;
    }

    private static long nullToZeroLong(Long value) {
        return value == null ? 0L : value;
    }
}
