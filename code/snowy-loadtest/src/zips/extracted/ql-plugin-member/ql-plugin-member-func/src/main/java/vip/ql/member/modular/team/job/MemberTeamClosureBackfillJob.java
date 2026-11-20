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
import vip.ql.member.modular.team.mapper.UserTeamClosureMapper;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.MemberTeamClosureService;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.util.Date;
import java.util.List;

/**
 * 首次全量闭包回填（上线一次）：分页扫 agent_user 重建闭包，再重算 direct_count / team_count。
 * <p>
 * 默认关闭，手工开启 {@code ql.member.team.backfill-enabled=true} 后按批执行直至完成。
 * team_amount 无历史业绩来源，本轮不回溯，保持 getOrCreate 默认值 0 或库中已有值。
 */
@Slf4j
@Component
@ConditionalOnProperty(name = "ql.member.team.backfill-enabled", havingValue = "true")
public class MemberTeamClosureBackfillJob {

    static final int DEFAULT_BATCH_SIZE = 500;

    enum BackfillPhase {
        CLOSURE,
        STATS,
        DONE
    }

    @Resource
    private MemberReferrerMapper referrerMapper;

    @Resource
    private MemberTeamClosureService closureService;

    @Resource
    private UserTeamClosureMapper closureMapper;

    @Resource
    private MemberTeamStatService teamStatService;

    @Resource
    private UserTeamStatMapper statMapper;

    @Value("${ql.member.team.backfill-batch-size:500}")
    private int batchSize;

    private BackfillPhase phase = BackfillPhase.CLOSURE;

    private long cursorUserId = 0L;

    @Scheduled(fixedDelayString = "${ql.member.team.backfill-fixed-delay-ms:2000}")
    public void run() {
        if (phase == BackfillPhase.DONE) {
            return;
        }
        try {
            if (phase == BackfillPhase.CLOSURE) {
                backfillClosureBatch();
            } else if (phase == BackfillPhase.STATS) {
                backfillStatsBatch();
            }
        } catch (Exception e) {
            log.error("member team closure backfill failed phase={}", phase, e);
        }
    }

    /**
     * 分页重建每个 user_id 的祖先闭包边。
     *
     * @return 本批处理用户数
     */
    int backfillClosureBatch() {
        int limit = batchSize <= 0 ? DEFAULT_BATCH_SIZE : batchSize;
        List<MemberReferrer> users = listUsersAfter(cursorUserId, limit);
        if (users.isEmpty()) {
            advancePhaseAfterScan();
            return 0;
        }
        for (MemberReferrer user : users) {
            closureService.rebuildMemberAncestors(user.getUserId());
        }
        cursorUserId = users.get(users.size() - 1).getUserId();
        log.info("closure backfill batch size={} cursorUserId={}", users.size(), cursorUserId);
        return users.size();
    }

    /**
     * 闭包就绪后，按 agent_user 邻接与 closure 重算 direct_count / team_count（不写 team_amount）。
     *
     * @return 本批刷新用户数
     */
    int backfillStatsBatch() {
        int limit = batchSize <= 0 ? DEFAULT_BATCH_SIZE : batchSize;
        List<MemberReferrer> users = listUsersAfter(cursorUserId, limit);
        if (users.isEmpty()) {
            advancePhaseAfterScan();
            return 0;
        }
        for (MemberReferrer user : users) {
            refreshUserStats(user.getUserId());
        }
        cursorUserId = users.get(users.size() - 1).getUserId();
        log.info("stats backfill batch size={} cursorUserId={}", users.size(), cursorUserId);
        return users.size();
    }

    /**
     * 单用户统计回填：direct_count 来自 parent_user_id 计数；team_count 来自 closure 后代计数。
     * team_amount 本轮无历史业绩来源，保持不变。
     *
     * @return 是否写入 stat 行
     */
    boolean refreshUserStats(Long userId) {
        if (userId == null) {
            return false;
        }
        UserTeamStat stat = teamStatService.getOrCreate(userId);
        int actualDirect = countDirectReferrals(userId);
        int actualTeam = countClosureDescendants(userId);
        stat.setDirectCount(actualDirect);
        stat.setTeamCount(actualTeam);
        stat.setStatVersion(nullToZeroLong(stat.getStatVersion()) + 1);
        stat.setUpdateTime(new Date());
        statMapper.updateById(stat);
        return true;
    }

    private void advancePhaseAfterScan() {
        if (phase == BackfillPhase.CLOSURE) {
            phase = BackfillPhase.STATS;
            cursorUserId = 0L;
            log.info("closure backfill scan complete, starting stats refresh");
            return;
        }
        if (phase == BackfillPhase.STATS) {
            phase = BackfillPhase.DONE;
            cursorUserId = 0L;
            log.info("team closure backfill complete");
        }
    }

    private List<MemberReferrer> listUsersAfter(long afterUserId, int limit) {
        return referrerMapper.selectList(new LambdaQueryWrapper<MemberReferrer>()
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

    private static long nullToZeroLong(Long value) {
        return value == null ? 0L : value;
    }
}
