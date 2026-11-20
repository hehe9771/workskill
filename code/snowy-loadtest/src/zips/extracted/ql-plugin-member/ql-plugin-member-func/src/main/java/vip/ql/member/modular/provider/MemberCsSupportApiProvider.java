/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberCsSupportApi;
import vip.ql.member.api.result.MemberCsSnapshotResult;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 客服会员支撑（部署于 ql-biz-app，供 ql-cs-app Feign）。
 *
 * @author lyq
 */
@Service
@RestController
public class MemberCsSupportApiProvider implements MemberCsSupportApi {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberUserExtMapper memberUserExtMapper;

    @Override
    @PostMapping("/feign/member/csSupport/memberSnapshot")
    public MemberCsSnapshotResult memberSnapshot(@RequestParam(value = "userId", required = false) Long userId) {
        if (userId == null) {
            return null;
        }
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (user == null) {
            return null;
        }
        return toSnapshot(user, memberUserExtMapper.selectById(userId));
    }

    @Override
    @PostMapping("/feign/member/csSupport/memberSnapshotBatch")
    public List<MemberCsSnapshotResult> memberSnapshotBatch(@RequestBody List<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = new ArrayList<>();
        for (Long userId : userIds) {
            if (userId != null) {
                ids.add(userId);
            }
        }
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        List<MemberClientUser> users = memberClientUserMapper.selectBatchIds(ids);
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MemberUserExt> extMap = new HashMap<>();
        List<MemberUserExt> exts = memberUserExtMapper.selectBatchIds(ids);
        if (exts != null) {
            for (MemberUserExt ext : exts) {
                if (ext != null && ext.getId() != null) {
                    extMap.put(ext.getId(), ext);
                }
            }
        }
        List<MemberCsSnapshotResult> results = new ArrayList<>();
        for (MemberClientUser user : users) {
            if (user == null) {
                continue;
            }
            results.add(toSnapshot(user, extMap.get(user.getId())));
        }
        return results;
    }

    @Override
    @PostMapping("/feign/member/csSupport/updateNickname")
    public void updateNickname(@RequestParam("userId") Long userId,
                               @RequestParam("nickname") String nickname) {
        if (userId == null || StrUtil.isBlank(nickname)) {
            throw new CommonException("昵称不能为空");
        }
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (user == null) {
            throw new CommonException("用户不存在，id值为：{}", userId);
        }
        MemberClientUser patch = new MemberClientUser();
        patch.setId(userId);
        patch.setNickname(nickname);
        memberClientUserMapper.updateById(patch);
    }

    private static MemberCsSnapshotResult toSnapshot(MemberClientUser user, MemberUserExt ext) {
        MemberCsSnapshotResult result = new MemberCsSnapshotResult();
        result.setUserId(user.getId());
        result.setCid(user.getCid());
        result.setAccount(user.getAccount());
        result.setNickname(user.getNickname());
        result.setAvatar(user.getAvatar());
        result.setPhone(user.getPhone());
        if (ext == null) {
            return result;
        }
        result.setRoleCodesJson(ext.getRoleCodesJson());
        result.setIdentityTag(ext.getIdentityTag());
        result.setIdentityTagName(MemberIdentityTagEnum.getLabel(ext.getIdentityTag()));
        result.setBeneficiaryCode(StrUtil.blankToDefault(ext.getSpecialIdentity(),
                BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(ext.getIdentityTag())));
        return result;
    }
}
