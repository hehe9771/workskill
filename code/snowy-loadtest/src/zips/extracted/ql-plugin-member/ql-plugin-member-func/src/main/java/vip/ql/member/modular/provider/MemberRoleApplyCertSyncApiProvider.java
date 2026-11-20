/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.member.api.MemberRoleApplyCertSyncApi;
import vip.ql.member.api.param.MemberRoleApplyCertSyncParam;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.role.modular.portal.settings.result.EnterpriseDetailResult;

/**
 * 会员角色申请CertSyncAPI 实现
 *
 * @author lyq
 */
@Service("memberRoleApplyCertSyncApiProvider")
@Primary
public class MemberRoleApplyCertSyncApiProvider implements MemberRoleApplyCertSyncApi {

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;

    public static String mapCertStatus(String roleStatus) {
        return switch (StrUtil.blankToDefault(roleStatus, "")) {
            case "pending", "auditing" -> "pending";
            case "approved", "pending_payment", "active" -> "approved";
            case "rejected" -> "rejected";
            default -> null;
        };
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sync(MemberRoleApplyCertSyncParam param) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        String certStatus = mapCertStatus(param.getRoleStatus());
        if (certStatus == null) {
            return;
        }
        if ("company".equals(param.getApplyType())) {
            syncEnterprise(param, certStatus);
        } else if ("personal".equals(param.getApplyType())) {
            syncRealname(param, certStatus);
        }
    }

    private void syncEnterprise(MemberRoleApplyCertSyncParam param, String certStatus) {
        if (StrUtil.isBlank(param.getCompanyName()) || StrUtil.isBlank(param.getCreditCode())) {
            return;
        }
        MemberClientUserExt ext = ensureExt(param.getUserId());
        EnterpriseDetailResult current = parseEnterprise(ext.getEnterpriseJson());
        if ("approved".equals(current.getStatus()) && "pending".equals(certStatus)) {
            return;
        }
        EnterpriseDetailResult next = new EnterpriseDetailResult();
        next.setStatus(certStatus);
        next.setCompanyName(param.getCompanyName());
        next.setCreditCode(param.getCreditCode());
        next.setLicenseUrl(param.getLicenseUrl());
        if ("pending".equals(certStatus)) {
            next.setRejectReason(null);
            next.setSubmitTime(DateUtil.now());
            next.setAuditTime(null);
        } else if ("rejected".equals(certStatus)) {
            next.setRejectReason(param.getRejectReason());
            next.setAuditTime(DateUtil.now());
        } else {
            next.setRejectReason(null);
            next.setAuditTime(DateUtil.now());
        }
        ext.setEnterpriseJson(JSONUtil.toJsonStr(next));
        memberClientUserExtMapper.updateById(ext);
    }

    private void syncRealname(MemberRoleApplyCertSyncParam param, String certStatus) {
        if (StrUtil.isBlank(param.getRealName()) || StrUtil.isBlank(param.getIdCardNumber())) {
            return;
        }
        MemberClientUser user = memberClientUserMapper.selectById(param.getUserId());
        if (user == null) {
            return;
        }
        MemberClientUserExt ext = ensureExt(param.getUserId());
        if ("approved".equals(ext.getRealnameStatus()) && "pending".equals(certStatus)) {
            return;
        }
        user.setName(param.getRealName());
        user.setIdCardType("身份证");
        user.setIdCardNumber(param.getIdCardNumber());
        memberClientUserMapper.updateById(user);

        ext.setRealnameStatus(certStatus);
        ext.setIdCardFrontUrl(param.getIdCardImage());
        ext.setIdCardBackUrl(StrUtil.blankToDefault(param.getIdCardBackImage(), param.getIdCardImage()));
        if ("pending".equals(certStatus)) {
            ext.setRealnameSubmitTime(DateUtil.date());
            ext.setRealnameRejectReason(null);
            ext.setRealnameAuditTime(null);
            ext.setRealnameAuditUser(null);
        } else if ("rejected".equals(certStatus)) {
            ext.setRealnameRejectReason(param.getRejectReason());
            ext.setRealnameAuditTime(DateUtil.date());
        } else {
            ext.setRealnameRejectReason(null);
            ext.setRealnameAuditTime(DateUtil.date());
        }
        memberClientUserExtMapper.updateById(ext);
    }

    private MemberClientUserExt ensureExt(Long userId) {
        MemberClientUserExt ext = memberClientUserExtMapper.selectOne(new LambdaQueryWrapper<MemberClientUserExt>()
                .eq(MemberClientUserExt::getUserId, userId)
                .last("LIMIT 1"));
        if (ext != null) {
            return ext;
        }
        ext = new MemberClientUserExt();
        ext.setId(IdWorker.getId());
        ext.setUserId(userId);
        ext.setSourceFromType("SYSTEM_REGISTER");
        ext.setRealnameStatus("none");
        memberClientUserExtMapper.insert(ext);
        return ext;
    }

    private EnterpriseDetailResult parseEnterprise(String json) {
        if (StrUtil.isBlank(json)) {
            return new EnterpriseDetailResult();
        }
        try {
            EnterpriseDetailResult result = JSONUtil.toBean(json, EnterpriseDetailResult.class);
            return result == null ? new EnterpriseDetailResult() : result;
        } catch (RuntimeException ignored) {
            return new EnterpriseDetailResult();
        }
    }
}
