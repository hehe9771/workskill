/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.team.service;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.team.result.RootDepth;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 推荐链向上遍历：防环、祖先列表、根深度解析。
 */
@Component
public class MemberReferrerChainHelper {

    @Resource
    private MemberReferrerMapper referrerMapper;

    /**
     * 若把 userId 的上级改为 newParentUserId 是否会成环。
     */
    public boolean wouldCreateCycle(Long userId, Long newParentUserId) {
        if (userId == null || newParentUserId == null) {
            return false;
        }
        if (userId.equals(newParentUserId)) {
            return true;
        }
        Set<Long> seen = new HashSet<>();
        Long current = newParentUserId;
        while (current != null && seen.add(current)) {
            if (userId.equals(current)) {
                return true;
            }
            MemberReferrer row = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                    .eq(MemberReferrer::getUserId, current)
                    .last("LIMIT 1"));
            if (row == null || row.getParentUserId() == null) {
                return false;
            }
            current = row.getParentUserId();
        }
        return current != null;
    }

    /**
     * 从直推上级起向上列出祖先 userId，不含 userId 自身。
     */
    public List<Long> listAncestorsInclusiveParent(Long userId) {
        if (userId == null) {
            return Collections.emptyList();
        }
        MemberReferrer self = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"));
        if (self == null || self.getParentUserId() == null) {
            return Collections.emptyList();
        }
        List<Long> ancestors = new ArrayList<>();
        Set<Long> seen = new HashSet<>();
        Long current = self.getParentUserId();
        while (current != null && seen.add(current)) {
            ancestors.add(current);
            MemberReferrer row = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                    .eq(MemberReferrer::getUserId, current)
                    .last("LIMIT 1"));
            if (row == null || row.getParentUserId() == null) {
                break;
            }
            current = row.getParentUserId();
        }
        return ancestors;
    }

    /**
     * 解析 parentUserId 所在网体的 root 与 depth；无上级时 root=自己、depth=0。
     */
    public RootDepth resolveRootDepth(Long parentUserId) {
        if (parentUserId == null) {
            return new RootDepth(null, 0);
        }
        MemberReferrer parent = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, parentUserId)
                .last("LIMIT 1"));
        if (ObjectUtil.isEmpty(parent) || parent.getParentUserId() == null) {
            return new RootDepth(parentUserId, 0);
        }
        if (parent.getRootUserId() != null && parent.getDepth() != null) {
            return new RootDepth(parent.getRootUserId(), parent.getDepth());
        }
        int depth = 0;
        Long rootUserId = parentUserId;
        Long current = parentUserId;
        Set<Long> seen = new HashSet<>();
        while (current != null && seen.add(current)) {
            MemberReferrer row = referrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                    .eq(MemberReferrer::getUserId, current)
                    .last("LIMIT 1"));
            if (ObjectUtil.isEmpty(row) || row.getParentUserId() == null) {
                rootUserId = current;
                break;
            }
            depth++;
            current = row.getParentUserId();
            rootUserId = current;
        }
        return new RootDepth(rootUserId, depth);
    }
}
