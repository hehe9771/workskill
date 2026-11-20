/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.member.modular.team.entity.UserTeamStat;
import vip.ql.member.modular.team.mapper.UserTeamStatMapper;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.team.service.MemberTeamStatService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 用户团队统计 Service 实现。
 */
@Service
public class MemberTeamStatServiceImpl extends ServiceImpl<UserTeamStatMapper, UserTeamStat>
        implements MemberTeamStatService {

    private static final String DEFAULT_TENANT = "-1";

    @Resource
    private MemberReferrerChainHelper chainHelper;

    @Override
    public UserTeamStat getOrCreate(Long userId) {
        if (userId == null) {
            return null;
        }
        UserTeamStat existing = this.getById(userId);
        if (existing != null) {
            return existing;
        }
        synchronized (lockFor(userId)) {
            existing = this.getById(userId);
            if (existing != null) {
                return existing;
            }
            UserTeamStat created = new UserTeamStat();
            created.setUserId(userId);
            created.setTenantId(DEFAULT_TENANT);
            created.setDirectCount(0);
            created.setTeamCount(0);
            created.setTeamAmount(BigDecimal.ZERO);
            created.setStatVersion(0L);
            created.setUpdateTime(new Date());
            this.save(created);
            return created;
        }
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bumpDirect(Long userId, int delta) {
        if (userId == null || delta == 0) {
            return;
        }
        getOrCreate(userId);
        this.baseMapper.bumpDirectCount(userId, delta);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void applyRebindDelta(Long oldParentId, Long newParentId, int subtreeCountSnap,
                                 BigDecimal subtreeAmountSnap) {
        int countDelta = subtreeCountSnap + 1;
        BigDecimal amountDelta = subtreeAmountSnap == null ? BigDecimal.ZERO : subtreeAmountSnap;
        if (oldParentId != null) {
            applyDeltaToChain(ancestorChainInclusive(oldParentId), -countDelta, amountDelta.negate());
        }
        if (newParentId != null) {
            applyDeltaToChain(ancestorChainInclusive(newParentId), countDelta, amountDelta);
        }
    }

    private List<Long> ancestorChainInclusive(Long parentId) {
        List<Long> chain = new ArrayList<>();
        chain.add(parentId);
        chain.addAll(chainHelper.listAncestorsInclusiveParent(parentId));
        return chain;
    }

    private void applyDeltaToChain(List<Long> chain, int countDelta, BigDecimal amountDelta) {
        for (Long userId : chain) {
            getOrCreate(userId);
            this.baseMapper.applyTeamDelta(userId, countDelta, amountDelta);
        }
    }

    private Object lockFor(Long userId) {
        return ("user-team-stat:" + userId).intern();
    }
}
