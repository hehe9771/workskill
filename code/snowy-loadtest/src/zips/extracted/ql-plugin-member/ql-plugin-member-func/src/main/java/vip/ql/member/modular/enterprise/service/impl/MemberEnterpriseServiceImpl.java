/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.enterprise.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.enterprise.param.MemberEnterpriseAuditParam;
import vip.ql.member.modular.enterprise.param.MemberEnterprisePageParam;
import vip.ql.member.modular.enterprise.result.MemberEnterpriseView;
import vip.ql.member.modular.enterprise.service.MemberEnterpriseService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.role.modular.portal.settings.result.EnterpriseDetailResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员企业服务实现
 *
 * @author lyq
 */
@Service
public class MemberEnterpriseServiceImpl implements MemberEnterpriseService {

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public Page<MemberEnterpriseView> page(MemberEnterprisePageParam param) {
        String status = StrUtil.trim(param.getStatus());
        // 企业状态在 JSON 内，先取有 ENTERPRISE_JSON 的行再内存过滤
        LambdaQueryWrapper<MemberClientUserExt> qw = new LambdaQueryWrapper<>();
        qw.isNotNull(MemberClientUserExt::getEnterpriseJson);
        qw.ne(MemberClientUserExt::getEnterpriseJson, "");
        qw.orderByDesc(MemberClientUserExt::getId);
        Page<MemberClientUserExt> extPage = memberClientUserExtMapper.selectPage(CommonPageRequest.defaultPage(), qw);

        List<Long> userIds = extPage.getRecords().stream().map(MemberClientUserExt::getUserId).filter(Objects::nonNull).toList();
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? Map.of()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));

        String searchKey = StrUtil.trim(param.getSearchKey());
        Long userId = param.getUserId();
        String startSubmitTime = StrUtil.trim(param.getStartSubmitTime());
        String endSubmitTime = StrUtil.trim(param.getEndSubmitTime());
        List<MemberEnterpriseView> records = new ArrayList<>();
        for (MemberClientUserExt ext : extPage.getRecords()) {
            EnterpriseDetailResult enterprise = parse(ext.getEnterpriseJson());
            if (StrUtil.isNotBlank(status)
                    && !status.equals(StrUtil.blankToDefault(enterprise.getStatus(), "none"))) {
                continue;
            }
            MemberClientUser user = userMap.get(ext.getUserId());
            if (user == null) {
                continue;
            }
            if (userId != null && !userId.equals(user.getId())
                    && !(user.getCid() != null && java.util.Objects.equals(user.getCid().longValue(), userId))) {
                continue;
            }
            String submitTime = StrUtil.blankToDefault(enterprise.getSubmitTime(), "");
            if (StrUtil.isNotBlank(startSubmitTime) && StrUtil.compare(submitTime, startSubmitTime, true) < 0) {
                continue;
            }
            if (StrUtil.isNotBlank(endSubmitTime) && StrUtil.compare(submitTime, endSubmitTime, true) > 0) {
                continue;
            }
            if (StrUtil.isNotBlank(searchKey)) {
                boolean match = StrUtil.containsIgnoreCase(StrUtil.blankToDefault(user.getAccount(), ""), searchKey)
                        || StrUtil.containsIgnoreCase(StrUtil.blankToDefault(enterprise.getCompanyName(), ""), searchKey);
                if (!match) {
                    continue;
                }
            }
            records.add(toView(ext.getUserId(), user, enterprise));
        }
        Page<MemberEnterpriseView> page = new Page<>(extPage.getCurrent(), extPage.getSize(), records.size());
        page.setRecords(records);
        return page;
    }

    /**
     * 企业认证通过：状态写在 ENTERPRISE_JSON 里，改完整段回写。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pass(MemberEnterpriseAuditParam param) {
        MemberClientUserExt ext = requireExt(param.getUserId());
        EnterpriseDetailResult enterprise = parse(ext.getEnterpriseJson());
        if (!"pending".equals(enterprise.getStatus())) {
            throw new CommonException("无可审核的企业认证申请");
        }
        enterprise.setStatus("approved");
        enterprise.setRejectReason(null);
        enterprise.setAuditTime(DateUtil.now());
        ext.setEnterpriseJson(JSONUtil.toJsonStr(enterprise));
        memberClientUserExtMapper.updateById(ext);
    }

    /**
     * 企业认证驳回：原因写入 JSON，列表页按 JSON 状态过滤。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(MemberEnterpriseAuditParam param) {
        if (StrUtil.isBlank(param.getRejectReason())) {
            throw new CommonException("请填写驳回原因");
        }
        MemberClientUserExt ext = requireExt(param.getUserId());
        EnterpriseDetailResult enterprise = parse(ext.getEnterpriseJson());
        if (!"pending".equals(enterprise.getStatus())) {
            throw new CommonException("无可审核的企业认证申请");
        }
        enterprise.setStatus("rejected");
        enterprise.setRejectReason(param.getRejectReason());
        enterprise.setAuditTime(DateUtil.now());
        ext.setEnterpriseJson(JSONUtil.toJsonStr(enterprise));
        memberClientUserExtMapper.updateById(ext);
    }

    private MemberClientUserExt requireExt(Long userId) {
        MemberClientUserExt ext = memberClientUserExtMapper.selectOne(new LambdaQueryWrapper<MemberClientUserExt>()
                .eq(MemberClientUserExt::getUserId, userId)
                .last("LIMIT 1"));
        if (ext == null) {
            throw new CommonException("用户扩展信息不存在");
        }
        return ext;
    }

    private EnterpriseDetailResult parse(String json) {
        if (StrUtil.isBlank(json)) {
            EnterpriseDetailResult empty = new EnterpriseDetailResult();
            empty.setStatus("none");
            return empty;
        }
        return JSONUtil.toBean(json, EnterpriseDetailResult.class);
    }

    private MemberEnterpriseView toView(Long userId, MemberClientUser user, EnterpriseDetailResult enterprise) {
        MemberEnterpriseView view = new MemberEnterpriseView();
        view.setUserId(userId);
        view.setCid(user.getCid());
        view.setAccount(user.getAccount());
        view.setName(user.getName());
        view.setCompanyName(enterprise.getCompanyName());
        view.setCreditCode(enterprise.getCreditCode());
        view.setLicenseUrl(enterprise.getLicenseUrl());
        view.setStatus(enterprise.getStatus());
        view.setStatusLabel(statusLabel(enterprise.getStatus()));
        view.setRejectReason(enterprise.getRejectReason());
        view.setSubmitTime(enterprise.getSubmitTime());
        view.setAuditTime(enterprise.getAuditTime());
        return view;
    }

    private String statusLabel(String status) {
        return switch (StrUtil.blankToDefault(status, "none")) {
            case "pending" -> "审核中";
            case "approved" -> "已认证";
            case "rejected" -> "已驳回";
            default -> "未认证";
        };
    }
}
