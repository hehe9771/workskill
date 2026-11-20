/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrer.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.biz.api.MallMessageNotifyApi;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import vip.ql.member.modular.team.result.MemberRebindResult;
import vip.ql.member.modular.team.service.MemberTeamRebindService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;

import java.util.List;

/**
 * 会员推荐人服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class MemberReferrerServiceImpl extends ServiceImpl<MemberReferrerMapper, MemberReferrer>
        implements MemberReferrerService {

    @Resource
    private MemberTeamRebindService memberTeamRebindService;

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private ObjectProvider<MallMessageNotifyApi> mallMessageNotifyApi;

    /**
     * 是否已有推荐人：没有 referrer 行或 parent 为空都算没有。
     */
    @Override
    public boolean hasParent(Long userId) {
        MemberReferrer referrer = this.getOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId), false);
        return ObjectUtil.isNotEmpty(referrer) && referrer.getParentUserId() != null;
    }

    /**
     * 物码绑推荐人：已有上级直接跳过，失败只打日志不挡主流程。
     */
    @Override
    public boolean bindIfAbsent(Long userId, Long parentUserId) {
        if (hasParent(userId)) {
            return false;
        }
        try {
            MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
            param.setUserId(userId);
            param.setParentUserId(parentUserId);
            bindReferrer(param);
            return true;
        } catch (Exception e) {
            log.warn("physical coupon bind referrer skipped, user={}, parent={}", userId, parentUserId, e);
            return false;
        }
    }

    /**
     * 绑定推荐人：无上级走首次绑定（异步重建），已有相同上级则幂等返回，不同上级走改绑。
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public MemberRebindResult bindReferrer(MemberUserBindReferrerParam param) {
        Long userId = param.getUserId();
        Long parentUserId = param.getParentUserId();

        MemberReferrer referrer = this.getOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId), false);
        if (ObjectUtil.isNotEmpty(referrer) && parentUserId != null
                && parentUserId.equals(referrer.getParentUserId())) {
            MemberRebindResult result = new MemberRebindResult();
            result.setUserId(referrer.getUserId());
            result.setParentUserId(referrer.getParentUserId());
            result.setClosureStatus(referrer.getClosureStatus());
            result.setRelationVersion(referrer.getRelationVersion());
            return result;
        }
        // 首次绑定与改绑一律走 rebind（写 root/depth/REBUILDING + PENDING 任务）
        MemberRebindResult result = memberTeamRebindService.rebind(userId, parentUserId);
        Long oldParentUserId = ObjectUtil.isNotEmpty(referrer) ? referrer.getParentUserId() : null;
        if (oldParentUserId != null && !oldParentUserId.equals(parentUserId)) {
            notifyOldReferrer(oldParentUserId, userId);
        }
        return result;
    }

    /**
     * 改绑成功后给原推荐人发商城站内信，发信失败不影响改绑主流程。
     */
    private void notifyOldReferrer(Long oldParentUserId, Long userId) {
        MallMessageNotifyApi api = mallMessageNotifyApi == null ? null : mallMessageNotifyApi.getIfAvailable();
        if (api == null) {
            return;
        }
        try {
            String memberKey = memberKeyOf(userId);
            String summary = memberKey == null
                    ? "您的团队成员已变更推荐人"
                    : "您的团队成员（编号：" + memberKey + "）已变更推荐人";
            api.sendToUser(oldParentUserId, "团队成员变更通知", summary,
                    "/pages/team/index/index");
        } catch (RuntimeException ex) {
            log.warn("推荐人变更通知发送失败 userId={} oldParent={}", userId, oldParentUserId, ex);
        }
    }

    /** 展示用编号取 cid，缺失时不回落雪花ID。 */
    private String memberKeyOf(Long userId) {
        if (memberClientUserMapper == null || userId == null) {
            return null;
        }
        List<MemberClientUser> users = memberClientUserMapper.selectBriefByIds(List.of(userId));
        MemberClientUser user = ObjectUtil.isEmpty(users) ? null : users.get(0);
        if (user == null || user.getCid() == null) {
            return null;
        }
        return String.valueOf(user.getCid());
    }

}
