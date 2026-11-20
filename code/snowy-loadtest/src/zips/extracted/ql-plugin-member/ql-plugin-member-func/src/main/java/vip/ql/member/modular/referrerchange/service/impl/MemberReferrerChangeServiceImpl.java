/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.referrerchange.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.dromara.trans.service.impl.TransService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.mapper.MemberReferrerMapper;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import vip.ql.member.modular.referrerchange.entity.MemberReferrerChange;
import vip.ql.member.modular.referrerchange.enums.MemberReferrerChangeStatusEnum;
import vip.ql.member.modular.referrerchange.mapper.MemberReferrerChangeMapper;
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangeAuditParam;
import vip.ql.member.modular.referrerchange.param.MemberReferrerChangePageParam;
import vip.ql.member.modular.referrerchange.result.MemberReferrerChangeView;
import vip.ql.member.modular.referrerchange.service.MemberReferrerChangeService;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.param.MemberUserBindReferrerParam;
import vip.ql.member.modular.user.result.MemberClientProfileResult;
import vip.ql.shopconfig.core.enums.ShopConfigSettingKeyEnum;
import vip.ql.shopconfig.modular.setting.service.ShopConfigSettingService;
import vip.ql.ten.core.context.TenContextHolder;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 没有推荐人时直接绑定；已有推荐人只记待审核，通过后才改绑。
 */
@Slf4j
@Service
public class MemberReferrerChangeServiceImpl extends ServiceImpl<MemberReferrerChangeMapper, MemberReferrerChange>
        implements MemberReferrerChangeService {

    private static final String DEFAULT_TENANT = "-1";

    @Resource
    private MemberClientUserMapper memberClientUserMapper;

    @Resource
    private MemberReferrerMapper memberReferrerMapper;

    @Resource
    private MemberReferrerService memberReferrerService;

    @Resource
    private MemberReferrerChainHelper chainHelper;

    @Resource
    private ShopConfigSettingService shopConfigSettingService;

    @Resource
    private TransService transService;

    @Override
    public void fillProfile(MemberClientProfileResult result, Long userId) {
        if (result == null || userId == null) {
            return;
        }
        MemberReferrer referrer = memberReferrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"));
        if (referrer != null && referrer.getParentUserId() != null) {
            result.setReferrerUserId(referrer.getParentUserId());
            MemberClientUser parent = findBrief(referrer.getParentUserId());
            if (parent != null) {
                result.setReferrerCid(parent.getCid());
            }
        }
        MemberReferrerChange pending = this.getOne(new LambdaQueryWrapper<MemberReferrerChange>()
                .eq(MemberReferrerChange::getUserId, userId)
                .eq(MemberReferrerChange::getStatus, MemberReferrerChangeStatusEnum.PENDING.getValue())
                .orderByDesc(MemberReferrerChange::getCreateTime)
                .last("LIMIT 1"), false);
        if (pending != null) {
            result.setReferrerChangeStatus(MemberReferrerChangeStatusEnum.PENDING.getValue());
        }
        result.setAllowChangeReferrer(allowChangeReferrer());
    }

    @Override
    public boolean allowChangeReferrer() {
        if (shopConfigSettingService == null) {
            return true;
        }
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.MEMBER_REFERRER.getValue());
        if (json == null || !json.containsKey("allowChangeReferrer")) {
            return true;
        }
        return json.getBool("allowChangeReferrer", true);
    }

    @Override
    public void saveAllowChangeReferrer(boolean allow) {
        JSONObject json = shopConfigSettingService.getJson(ShopConfigSettingKeyEnum.MEMBER_REFERRER.getValue());
        if (json == null) {
            json = new JSONObject();
        }
        json.set("allowChangeReferrer", allow);
        shopConfigSettingService.setJson(ShopConfigSettingKeyEnum.MEMBER_REFERRER.getValue(), json);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bindByKeyword(Long userId, String keyword) {
        if (memberReferrerService.hasParent(userId)) {
            throw new CommonException("已有推荐人，更改需要提交审核");
        }
        MemberClientUser target = requireUser(keyword);
        assertCanBind(userId, target.getId());
        MemberUserBindReferrerParam param = new MemberUserBindReferrerParam();
        param.setUserId(userId);
        param.setParentUserId(target.getId());
        memberReferrerService.bindReferrer(param);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void submitChange(Long userId, String keyword) {
        if (!allowChangeReferrer()) {
            throw new CommonException("当前不允许更改推荐人");
        }
        MemberReferrer referrer = memberReferrerMapper.selectOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"));
        if (referrer == null || referrer.getParentUserId() == null) {
            throw new CommonException("当前没有推荐人，请直接绑定");
        }
        long pending = this.count(new LambdaQueryWrapper<MemberReferrerChange>()
                .eq(MemberReferrerChange::getUserId, userId)
                .eq(MemberReferrerChange::getStatus, MemberReferrerChangeStatusEnum.PENDING.getValue()));
        if (pending > 0) {
            throw new CommonException("已有待审核的推荐人变更");
        }
        MemberClientUser target = requireUser(keyword);
        if (target.getId().equals(referrer.getParentUserId())) {
            throw new CommonException("新推荐人与当前推荐人相同");
        }
        assertCanBind(userId, target.getId());
        MemberReferrerChange row = new MemberReferrerChange();
        row.setTenantId(StrUtil.blankToDefault(TenContextHolder.get(), DEFAULT_TENANT));
        row.setUserId(userId);
        row.setOldParentUserId(referrer.getParentUserId());
        row.setNewParentUserId(target.getId());
        row.setStatus(MemberReferrerChangeStatusEnum.PENDING.getValue());
        this.save(row);
    }

    @Override
    public Page<MemberReferrerChangeView> page(MemberReferrerChangePageParam param) {
        LambdaQueryWrapper<MemberReferrerChange> query = new LambdaQueryWrapper<>();
        if (StrUtil.isNotBlank(param.getStatus())) {
            query.eq(MemberReferrerChange::getStatus, param.getStatus().trim());
        }
        String searchKey = StrUtil.trim(param.getSearchKey());
        if (StrUtil.isNotBlank(searchKey)) {
            MemberClientUser matched = findUser(searchKey);
            if (matched == null || matched.getId() == null) {
                Page<MemberReferrerChangeView> empty = new Page<>();
                empty.setRecords(List.of());
                return empty;
            }
            query.eq(MemberReferrerChange::getUserId, matched.getId());
        }
        query.orderByDesc(MemberReferrerChange::getCreateTime).orderByDesc(MemberReferrerChange::getId);
        Page<MemberReferrerChange> source = this.page(CommonPageRequest.defaultPage(), query);
        Page<MemberReferrerChangeView> result = new Page<>(source.getCurrent(), source.getSize(), source.getTotal());
        result.setRecords(toViews(source.getRecords()));
        return result;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void pass(MemberReferrerChangeAuditParam param) {
        MemberReferrerChange row = requirePending(param.getId());
        MemberUserBindReferrerParam bind = new MemberUserBindReferrerParam();
        bind.setUserId(row.getUserId());
        bind.setParentUserId(row.getNewParentUserId());
        memberReferrerService.bindReferrer(bind);
        row.setStatus(MemberReferrerChangeStatusEnum.PASS.getValue());
        row.setAuditTime(new Date());
        row.setAuditUser(StpLoginUserUtil.getLoginUser().getId());
        this.updateById(row);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void reject(MemberReferrerChangeAuditParam param) {
        if (StrUtil.isBlank(param.getRejectReason())) {
            throw new CommonException("请填写驳回原因");
        }
        MemberReferrerChange row = requirePending(param.getId());
        row.setStatus(MemberReferrerChangeStatusEnum.REJECT.getValue());
        row.setRejectReason(param.getRejectReason().trim());
        row.setAuditTime(new Date());
        row.setAuditUser(StpLoginUserUtil.getLoginUser().getId());
        this.updateById(row);
    }

    private MemberReferrerChange requirePending(Long id) {
        MemberReferrerChange row = this.getById(id);
        if (row == null) {
            throw new CommonException("申请不存在，id值为：{}", id);
        }
        if (!MemberReferrerChangeStatusEnum.PENDING.getValue().equals(row.getStatus())) {
            throw new CommonException("该申请已审核");
        }
        return row;
    }

    private void assertCanBind(Long userId, Long parentUserId) {
        if (userId.equals(parentUserId) || chainHelper.wouldCreateCycle(userId, parentUserId)) {
            throw new CommonException("不能绑定自己或下级为推荐人");
        }
    }

    private MemberClientUser requireUser(String keyword) {
        MemberClientUser user = findUser(keyword);
        if (user == null || user.getId() == null) {
            throw new CommonException("未找到该用户");
        }
        return user;
    }

    private MemberClientUser findUser(String keyword) {
        String key = StrUtil.trim(keyword);
        if (StrUtil.isBlank(key)) {
            throw new CommonException("请输入用户编码或手机号");
        }
        Integer cid = null;
        if (key.matches("\\d+") && key.length() <= 9) {
            cid = Integer.valueOf(key);
        }
        String phoneCipher = key;
        try {
            phoneCipher = CommonCryptogramUtil.doSm4CbcEncrypt(key);
        } catch (Exception ignored) {
            phoneCipher = key;
        }
        return memberClientUserMapper.selectByKeywordIgnoreTenant(key, cid, phoneCipher);
    }

    private MemberClientUser findBrief(Long userId) {
        if (userId == null) {
            return null;
        }
        List<MemberClientUser> users = memberClientUserMapper.selectBriefByIds(List.of(userId));
        return ObjectUtil.isEmpty(users) ? null : users.get(0);
    }

    private List<MemberReferrerChangeView> toViews(List<MemberReferrerChange> rows) {
        if (ObjectUtil.isEmpty(rows)) {
            return List.of();
        }
        Set<Long> ids = new HashSet<>();
        for (MemberReferrerChange row : rows) {
            if (row.getUserId() != null) {
                ids.add(row.getUserId());
            }
            if (row.getOldParentUserId() != null) {
                ids.add(row.getOldParentUserId());
            }
            if (row.getNewParentUserId() != null) {
                ids.add(row.getNewParentUserId());
            }
        }
        fillAuditUsers(rows);
        Map<Long, MemberClientUser> users = loadUsers(ids);
        List<MemberReferrerChangeView> views = new ArrayList<>();
        for (MemberReferrerChange row : rows) {
            MemberReferrerChangeView view = new MemberReferrerChangeView();
            view.setId(row.getId());
            view.setUserId(row.getUserId());
            view.setUserCid(cidOf(users.get(row.getUserId())));
            MemberClientUser oldParent = users.get(row.getOldParentUserId());
            view.setOldReferrerCid(cidOf(oldParent));
            view.setOldReferrerName(nameOf(oldParent));
            view.setOldReferrerPhone(phoneOf(oldParent));
            MemberClientUser newParent = users.get(row.getNewParentUserId());
            view.setNewReferrerCid(cidOf(newParent));
            view.setNewReferrerName(nameOf(newParent));
            view.setNewReferrerPhone(phoneOf(newParent));
            view.setStatus(row.getStatus());
            view.setStatusLabel(MemberReferrerChangeStatusEnum.labelOf(row.getStatus()));
            view.setRejectReason(row.getRejectReason());
            view.setAuditLog(auditLogOf(row));
            view.setAuditUserName(row.getAuditUserName());
            view.setAuditTime(row.getAuditTime());
            view.setCreateTime(row.getCreateTime());
            views.add(view);
        }
        return views;
    }

    private void fillAuditUsers(List<MemberReferrerChange> rows) {
        if (transService == null || ObjectUtil.isEmpty(rows)) {
            return;
        }
        try {
            transService.transBatch(rows);
        } catch (Exception ex) {
            log.warn("referrer change audit user translate failed", ex);
        }
    }

    private String auditLogOf(MemberReferrerChange row) {
        if (row == null || (row.getAuditTime() == null && StrUtil.isBlank(row.getAuditUser()))) {
            return null;
        }
        if (MemberReferrerChangeStatusEnum.PASS.getValue().equals(row.getStatus())) {
            return "通过";
        }
        if (MemberReferrerChangeStatusEnum.REJECT.getValue().equals(row.getStatus())) {
            if (StrUtil.isBlank(row.getRejectReason())) {
                return "驳回";
            }
            return "驳回：" + row.getRejectReason().trim();
        }
        return null;
    }

    private Map<Long, MemberClientUser> loadUsers(Collection<Long> ids) {
        if (ObjectUtil.isEmpty(ids)) {
            return Map.of();
        }
        return memberClientUserMapper.selectBriefByIds(ids).stream()
                .filter(user -> user.getId() != null)
                .collect(Collectors.toMap(MemberClientUser::getId, user -> user, (left, right) -> left));
    }

    private Integer cidOf(MemberClientUser user) {
        return user == null ? null : user.getCid();
    }

    private String nameOf(MemberClientUser user) {
        if (user == null) {
            return null;
        }
        return StrUtil.blankToDefault(user.getNickname(), user.getName());
    }

    private String phoneOf(MemberClientUser user) {
        return user == null ? null : user.getPhone();
    }
}
