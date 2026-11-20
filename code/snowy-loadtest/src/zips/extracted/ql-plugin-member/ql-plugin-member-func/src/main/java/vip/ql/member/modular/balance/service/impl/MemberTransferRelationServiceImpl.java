/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.balance.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.balance.enums.MemberBalanceTransferRelationEnum;
import vip.ql.member.modular.balance.service.MemberTransferRelationService;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;

/**
 * 会员转账关系服务实现
 *
 * @author lyq
 */
@Service
public class MemberTransferRelationServiceImpl implements MemberTransferRelationService {

    private static final int MAX_DEPTH = 64;

    @Resource
    private MemberReferrerMapper memberReferrerMapper;

    /**
     * 只允许团队下级或直线上级互转，其它关系直接拒绝。
     */
    @Override
    public String resolveAllowedRelation(Long fromUserId, Long toUserId) {
        if (fromUserId == null || toUserId == null) {
            throw new CommonException("转账用户不能为空");
        }
        if (java.util.Objects.equals(fromUserId, toUserId)) {
            throw new CommonException("不能向自己转账");
        }
        if (isAncestor(fromUserId, toUserId)) {
            return MemberBalanceTransferRelationEnum.DOWNLINE.getValue();
        }
        if (isAncestor(toUserId, fromUserId)) {
            return MemberBalanceTransferRelationEnum.UPLINE.getValue();
        }
        throw new CommonException("仅可向团队下级或直线上级转账");
    }

    @Override
    public boolean isDownlineOf(Long ancestorUserId, Long descendantUserId) {
        if (ancestorUserId == null || descendantUserId == null) {
            return false;
        }
        if (ancestorUserId.equals(descendantUserId)) {
            return true;
        }
        return isAncestor(ancestorUserId, descendantUserId);
    }

    /** ancestorUserId 是否为 descendantUserId 的上级（沿 parent 向上） */
    private boolean isAncestor(Long ancestorUserId, Long descendantUserId) {
        Long current = descendantUserId;
        for (int i = 0; i < MAX_DEPTH; i++) {
            MemberReferrer row = memberReferrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                    .eq(MemberReferrer::getUserId, current)
                    .last("LIMIT 1"));
            if (row == null || row.getParentUserId() == null) {
                return false;
            }
            if (java.util.Objects.equals(ancestorUserId, row.getParentUserId())) {
                return true;
            }
            current = row.getParentUserId();
        }
        return false;
    }
}
