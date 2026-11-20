/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.realname.service.impl;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.realname.param.MemberRealnameAuditParam;
import vip.ql.member.modular.realname.param.MemberRealnamePageParam;
import vip.ql.member.modular.realname.result.MemberRealnameView;
import vip.ql.member.modular.realname.service.MemberRealnameService;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 会员实名服务实现
 *
 * @author lyq
 */
@Service
public class MemberRealnameServiceImpl implements MemberRealnameService {

    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Override
    public Page<MemberRealnameView> page(MemberRealnamePageParam param) {
        LambdaQueryWrapper<MemberClientUserExt> qw = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(param.getStatus())) {
            qw.eq(MemberClientUserExt::getRealnameStatus, param.getStatus());
        } else {
            qw.isNotNull(MemberClientUserExt::getRealnameStatus);
            qw.ne(MemberClientUserExt::getRealnameStatus, "");
        }
        if (StrUtil.isNotBlank(param.getStartSubmitTime())) {
            qw.ge(MemberClientUserExt::getRealnameSubmitTime, DateUtil.parse(param.getStartSubmitTime()));
        }
        if (StrUtil.isNotBlank(param.getEndSubmitTime())) {
            qw.le(MemberClientUserExt::getRealnameSubmitTime, DateUtil.parse(param.getEndSubmitTime()));
        }
        qw.orderByDesc(MemberClientUserExt::getRealnameSubmitTime);
        Page<MemberClientUserExt> extPage = memberClientUserExtMapper.selectPage(CommonPageRequest.defaultPage(), qw);
        List<Long> userIds = extPage.getRecords().stream().map(MemberClientUserExt::getUserId).filter(Objects::nonNull).toList();
        Map<Long, MemberClientUser> userMap = userIds.isEmpty() ? Map.of()
                : memberClientUserMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));

        String searchKey = StrUtil.trim(param.getSearchKey());
        Long userId = param.getUserId();
        List<MemberRealnameView> records = new ArrayList<>();
        for (MemberClientUserExt ext : extPage.getRecords()) {
            MemberClientUser user = userMap.get(ext.getUserId());
            if (user == null) {
                continue;
            }
            if (userId != null && !userId.equals(user.getId())
                    && !(user.getCid() != null && java.util.Objects.equals(user.getCid().longValue(), userId))) {
                continue;
            }
            if (StrUtil.isNotBlank(searchKey)) {
                boolean match = StrUtil.containsIgnoreCase(StrUtil.blankToDefault(user.getAccount(), ""), searchKey)
                        || StrUtil.containsIgnoreCase(StrUtil.blankToDefault(user.getName(), ""), searchKey);
                if (!match) {
                    continue;
                }
            }
            records.add(toView(ext, user));
        }
        Page<MemberRealnameView> page = new Page<>(extPage.getCurrent(), extPage.getSize(), extPage.getTotal());
        page.setRecords(records);
        return page;
    }

    @Override
    public Map<String, Long> countForTabs() {
        Map<String, Long> result = new HashMap<>();
        Long personal = memberClientUserExtMapper.selectCount(new LambdaQueryWrapper<MemberClientUserExt>()
                .isNotNull(MemberClientUserExt::getRealnameStatus)
                .ne(MemberClientUserExt::getRealnameStatus, ""));
        result.put("personal", personal == null ? 0L : personal);
        Long enterprise = memberClientUserExtMapper.selectCount(new LambdaQueryWrapper<MemberClientUserExt>()
                .isNotNull(MemberClientUserExt::getEnterpriseJson)
                .ne(MemberClientUserExt::getEnterpriseJson, ""));
        result.put("enterprise", enterprise == null ? 0L : enterprise);
        return result;
    }

    /**
     * 实名通过：只处理 pending，通过后清掉驳回原因。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void pass(MemberRealnameAuditParam param) {
        MemberClientUserExt ext = requirePending(param.getUserId());
        ext.setRealnameStatus("approved");
        ext.setRealnameRejectReason(null);
        ext.setRealnameAuditTime(new Date());
        ext.setRealnameAuditUser(StpUtil.getLoginIdAsString());
        memberClientUserExtMapper.updateById(ext);
    }

    /**
     * 实名驳回：必须填原因，状态改 rejected 后用户可重新提交。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(MemberRealnameAuditParam param) {
        if (StrUtil.isBlank(param.getRejectReason())) {
            throw new CommonException("请填写驳回原因");
        }
        MemberClientUserExt ext = requirePending(param.getUserId());
        ext.setRealnameStatus("rejected");
        ext.setRealnameRejectReason(param.getRejectReason());
        ext.setRealnameAuditTime(new Date());
        ext.setRealnameAuditUser(StpUtil.getLoginIdAsString());
        memberClientUserExtMapper.updateById(ext);
    }

    private MemberClientUserExt requirePending(Long userId) {
        MemberClientUserExt ext = memberClientUserExtMapper.selectOne(new LambdaQueryWrapper<MemberClientUserExt>()
                .eq(MemberClientUserExt::getUserId, userId)
                .last("LIMIT 1"));
        if (ext == null || !"pending".equals(ext.getRealnameStatus())) {
            throw new CommonException("无可审核的实名申请");
        }
        return ext;
    }

    private MemberRealnameView toView(MemberClientUserExt ext, MemberClientUser user) {
        MemberRealnameView view = new MemberRealnameView();
        view.setUserId(user.getId());
        view.setCid(user.getCid());
        view.setAccount(user.getAccount());
        view.setName(user.getName());
        view.setIdCardNumber(user.getIdCardNumber());
        view.setIdCardNumberMasked(maskIdCard(user.getIdCardNumber()));
        view.setIdCardFrontUrl(ext.getIdCardFrontUrl());
        view.setIdCardBackUrl(ext.getIdCardBackUrl());
        view.setStatus(ext.getRealnameStatus());
        view.setStatusLabel(statusLabel(ext.getRealnameStatus()));
        view.setRejectReason(ext.getRealnameRejectReason());
        view.setSubmitTime(ext.getRealnameSubmitTime());
        view.setAuditTime(ext.getRealnameAuditTime());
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

    private String maskIdCard(String idCard) {
        if (StrUtil.isBlank(idCard) || idCard.length() < 8) {
            return idCard;
        }
        return idCard.substring(0, 4) + "**********" + idCard.substring(idCard.length() - 4);
    }
}
