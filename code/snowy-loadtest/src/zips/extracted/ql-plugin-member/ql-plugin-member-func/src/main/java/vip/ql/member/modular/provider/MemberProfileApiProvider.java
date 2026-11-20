/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.param.MemberClientRealnameParam;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.param.MemberIdentitySyncParam;
import vip.ql.member.api.result.MemberLevelOption;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.modular.balance.service.MemberTransferRelationService;
import vip.ql.member.modular.blacklist.service.MemberUserBlacklistService;
import vip.ql.member.modular.level.entity.MemberLevel;
import vip.ql.member.modular.level.service.MemberLevelService;
import vip.ql.member.modular.referrer.entity.MemberReferrer;
import vip.ql.member.modular.referrer.service.MemberReferrerService;
import vip.ql.member.modular.team.service.MemberReferrerChainHelper;
import vip.ql.member.modular.stats.service.MemberStatsService;
import vip.ql.delivery.modular.local.entity.DeliveryStation;
import vip.ql.delivery.modular.local.mapper.DeliveryStationMapper;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberClientUserExt;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserExtMapper;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.param.MemberUserEditBasicParam;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.member.modular.user.support.MemberUserIdResolveSupport;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 会员画像 API 实现。ID 解析委托 Support；资料/推荐人/等级/统计委托现有服务。
 *
 * @author lyq
 */
@Component("memberProfileApiProvider")
public class MemberProfileApiProvider implements MemberProfileApi {

    @Resource
    private MemberUserIdResolveSupport memberUserIdResolveSupport;
    @Resource
    private MemberUserExtService memberUserExtService;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;
    @Resource
    private MemberClientUserExtMapper memberClientUserExtMapper;
    @Resource
    private MemberReferrerService memberReferrerService;
    @Resource
    private MemberTransferRelationService memberTransferRelationService;

    @Resource
    private MemberReferrerChainHelper memberReferrerChainHelper;
    @Resource
    private MemberLevelService memberLevelService;
    @Resource
    private MemberStatsService memberStatsService;
    @Resource
    private MemberUserBlacklistService memberUserBlacklistService;
    @Resource
    private DeliveryStationMapper deliveryStationMapper;

    @Override
    public Long resolveToInternalIdLong(String input) {
        return memberUserIdResolveSupport.resolveToInternalIdLong(input);
    }

    @Override
    public String resolveToInternalId(String input) {
        return memberUserIdResolveSupport.resolveToInternalId(input);
    }

    @Override
    public String resolveForFilter(String input) {
        return memberUserIdResolveSupport.resolveForFilter(input);
    }

    @Override
    public Long resolveForFilterLong(Long input) {
        return memberUserIdResolveSupport.resolveForFilter(input);
    }

    @Override
    public Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds) {
        return memberUserIdResolveSupport.mapCidByLongIds(userIds);
    }

    @Override
    public List<Long> listUserIdsByCid(Integer cid) {
        if (cid == null) {
            return Collections.emptyList();
        }
        return memberClientUserMapper.selectList(new LambdaQueryWrapper<MemberClientUser>()
                        .select(MemberClientUser::getId)
                        .eq(MemberClientUser::getCid, cid))
                .stream()
                .map(MemberClientUser::getId)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Long> listUserIdsByBenefitLevel(String benefitLevel) {
        if (StrUtil.isBlank(benefitLevel)) {
            return Collections.emptyList();
        }
        return memberUserExtService.list(new LambdaQueryWrapper<MemberUserExt>()
                        .select(MemberUserExt::getId)
                        .eq(MemberUserExt::getBenefitLevel, benefitLevel))
                .stream()
                .map(MemberUserExt::getId)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public List<Long> listUserIdsByBeneficiaryCode(String beneficiaryCode) {
        if (StrUtil.isBlank(beneficiaryCode)) {
            return Collections.emptyList();
        }
        Set<String> codes = BeneficiaryMemberRoleMapper.expandFilterCodes(beneficiaryCode).stream()
                .filter(code -> code.matches("[A-Za-z0-9_]+"))
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (codes.isEmpty()) {
            return Collections.emptyList();
        }
        LambdaQueryWrapper<MemberUserExt> wrapper = new LambdaQueryWrapper<>();
        wrapper.and(w -> {
            boolean first = true;
            for (String code : codes) {
                String jsonNeedle = "\"beneficiaryCode\":\"" + code + "\"";
                if (first) {
                    w.eq(MemberUserExt::getSpecialIdentity, code)
                            .or(q -> q.eq(MemberUserExt::getRoleCodesPresent, 1)
                                    .like(MemberUserExt::getRoleCodesJson, jsonNeedle));
                    first = false;
                } else {
                    w.or().eq(MemberUserExt::getSpecialIdentity, code)
                            .or(q -> q.eq(MemberUserExt::getRoleCodesPresent, 1)
                                    .like(MemberUserExt::getRoleCodesJson, jsonNeedle));
                }
            }
        });
        Set<Long> ids = memberUserExtService.list(wrapper.select(MemberUserExt::getId)).stream()
                .map(MemberUserExt::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (codes.contains("deliveryStation")) {
            deliveryStationMapper.selectList(new LambdaQueryWrapper<DeliveryStation>()
                            .select(DeliveryStation::getUserId)
                            .isNotNull(DeliveryStation::getUserId))
                    .stream()
                    .map(DeliveryStation::getUserId)
                    .filter(Objects::nonNull)
                    .forEach(ids::add);
        }
        return new ArrayList<>(ids);
    }

    @Override
    public boolean isDeliveryStationUser(Long userId) {
        if (userId == null) {
            return false;
        }
        Long count = deliveryStationMapper.selectCount(new LambdaQueryWrapper<DeliveryStation>()
                .eq(DeliveryStation::getUserId, userId));
        return count != null && count > 0;
    }

    @Override
    public MemberProfileSnapshot getSnapshot(Long userId) {
        if (userId == null) {
            return null;
        }
        MemberUserExt ext = memberUserExtService.getById(userId);
        MemberClientUser client = memberClientUserMapper.selectById(userId);
        if (ext == null && client == null) {
            return null;
        }
        return toSnapshot(userId, ext, client, getDirectParentUserId(userId));
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshots(Collection<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = userIds.stream().filter(Objects::nonNull).distinct().toList();
        if (ids.isEmpty()) {
            return Collections.emptyList();
        }
        Map<Long, MemberUserExt> extMap = memberUserExtService.listByIds(ids).stream()
                .filter(e -> e.getId() != null)
                .collect(Collectors.toMap(MemberUserExt::getId, Function.identity(), (a, b) -> a));
        Map<Long, MemberClientUser> clientMap = memberClientUserMapper.selectBatchIds(ids).stream()
                .filter(c -> c.getId() != null)
                .collect(Collectors.toMap(MemberClientUser::getId, Function.identity(), (a, b) -> a));
        Map<Long, Long> parentMap = loadParentMap(ids);
        List<MemberProfileSnapshot> result = new ArrayList<>();
        for (Long id : ids) {
            MemberUserExt ext = extMap.get(id);
            MemberClientUser client = clientMap.get(id);
            if (ext == null && client == null) {
                continue;
            }
            result.add(toSnapshot(id, ext, client, parentMap.get(id)));
        }
        return result;
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshotsByIdentityTag(String identityTag) {
        if (StrUtil.isBlank(identityTag)) {
            return Collections.emptyList();
        }
        List<MemberUserExt> exts = memberUserExtService.list(new LambdaQueryWrapper<MemberUserExt>()
                .eq(MemberUserExt::getIdentityTag, identityTag)
                .orderByDesc(MemberUserExt::getId));
        return toSnapshots(exts);
    }

    @Override
    public MemberProfileSnapshot findFirstBySpecialIdentity(String specialIdentity) {
        if (StrUtil.isBlank(specialIdentity)) {
            return null;
        }
        MemberUserExt ext = memberUserExtService.getOne(new LambdaQueryWrapper<MemberUserExt>()
                .eq(MemberUserExt::getSpecialIdentity, specialIdentity)
                .orderByDesc(MemberUserExt::getId)
                .last("LIMIT 1"), false);
        if (ext == null || ext.getId() == null) {
            return null;
        }
        MemberClientUser client = memberClientUserMapper.selectById(ext.getId());
        return toSnapshot(ext.getId(), ext, client, getDirectParentUserId(ext.getId()));
    }

    @Override
    public Long getDirectParentUserId(Long userId) {
        if (userId == null) {
            return null;
        }
        MemberReferrer referrer = memberReferrerService.getOne(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getUserId, userId)
                .last("LIMIT 1"), false);
        return referrer == null ? null : referrer.getParentUserId();
    }

    @Override
    public List<Long> listChildUserIds(Long parentUserId) {
        if (parentUserId == null) {
            return Collections.emptyList();
        }
        return memberReferrerService.list(new LambdaQueryWrapper<MemberReferrer>()
                        .select(MemberReferrer::getUserId)
                        .eq(MemberReferrer::getParentUserId, parentUserId))
                .stream()
                .map(MemberReferrer::getUserId)
                .filter(Objects::nonNull)
                .toList();
    }

    @Override
    public long countChildren(Long parentUserId) {
        if (parentUserId == null) {
            return 0L;
        }
        return memberReferrerService.count(new LambdaQueryWrapper<MemberReferrer>()
                .eq(MemberReferrer::getParentUserId, parentUserId));
    }

    @Override
    public BigDecimal getDiscountRate(String benefitLevel) {
        return memberLevelService.getDiscountRate(benefitLevel);
    }

    @Override
    public void evaluateUserLevel(Long userId) {
        memberLevelService.evaluateUserLevel(userId);
    }

    @Override
    public long getRegisteredUserCount() {
        return memberStatsService.getRegisteredUserCount();
    }

    @Override
    public long getRegisteredUserCountBetween(long fromMillis, long toMillis) {
        return memberStatsService.getRegisteredUserCount(new Date(fromMillis), new Date(toMillis));
    }

    @Override
    public long getStatValue(String statsKey, long defaultValue) {
        return memberStatsService.getStatValue(statsKey, defaultValue, "");
    }

    @Override
    public void setStatValue(String statsKey, long value) {
        memberStatsService.setStatValue(statsKey, value, "");
    }

    @Override
    public List<MemberLevelOption> listLevelOptions() {
        List<MemberLevel> levels = memberLevelService.selector();
        if (levels == null || levels.isEmpty()) {
            return Collections.emptyList();
        }
        List<MemberLevelOption> options = new ArrayList<>(levels.size());
        for (MemberLevel level : levels) {
            MemberLevelOption option = new MemberLevelOption();
            option.setId(level.getId());
            option.setCode(level.getLevelCode());
            option.setName(level.getLevelName());
            option.setDiscountRate(level.getDiscountRate());
            options.add(option);
        }
        return options;
    }

    @Override
    public boolean bindIfAbsent(Long userId, Long parentUserId) {
        return memberReferrerService.bindIfAbsent(userId, parentUserId);
    }

    @Override
    public void setBoundServiceProviderId(Long userId, Long providerId) {
        if (userId == null) {
            return;
        }
        memberUserExtService.ensureExt(userId, "-1");
        LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                .eq(MemberUserExt::getId, userId);
        if (providerId != null) {
            wrapper.set(MemberUserExt::getBoundServiceProviderId, providerId);
        }
        // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动
        memberUserExtService.update(new MemberUserExt(), wrapper);
    }

    @Override
    public void editBenefitLevel(Long userId, String benefitLevel) {
        MemberUserEditBasicParam edit = new MemberUserEditBasicParam();
        edit.setUserId(userId);
        edit.setBenefitLevel(benefitLevel);
        memberUserExtService.editBasic(edit);
    }

    @Override
    public void syncIdentity(MemberIdentitySyncParam param) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        MemberUserExt ext = memberUserExtService.ensureExt(param.getUserId(), "-1");
        LambdaUpdateWrapper<MemberUserExt> wrapper = new LambdaUpdateWrapper<MemberUserExt>()
                .eq(MemberUserExt::getId, param.getUserId());
        if (param.getRoleCodesJson() != null) {
            wrapper.set(MemberUserExt::getRoleCodesJson, param.getRoleCodesJson());
        }
        if (!param.isClearIdentity()) {
            if (param.getSpecialIdentity() != null) {
                wrapper.set(MemberUserExt::getSpecialIdentity, param.getSpecialIdentity());
            }
            if (param.getIdentityTag() != null) {
                wrapper.set(MemberUserExt::getIdentityTag, param.getIdentityTag());
            }
            if (StrUtil.isNotBlank(param.getProvince())) {
                wrapper.set(MemberUserExt::getRegionProvince, param.getProvince());
            }
            if (param.getCity() != null) {
                wrapper.set(MemberUserExt::getRegionCity, param.getCity());
            }
            if (param.getDistrict() != null) {
                wrapper.set(MemberUserExt::getRegionDistrict, param.getDistrict());
            }
        }
        if (StrUtil.isNotBlank(param.getCommissionCalcEnabled())
                && StrUtil.isBlank(ext.getCommissionCalcEnabled())) {
            wrapper.set(MemberUserExt::getCommissionCalcEnabled, param.getCommissionCalcEnabled());
        }
        // 只更新目标列，避免整行回写覆盖 C 端并发的钱包变动。
        // 注：clearIdentity 置空身份的分支在 updateById 的 NOT_NULL 策略下本就不落库，这里保持同等行为
        memberUserExtService.update(new MemberUserExt(), wrapper);
    }

    @Override
    public boolean isDownlineOf(Long ancestorUserId, Long descendantUserId) {
        return memberTransferRelationService.isDownlineOf(ancestorUserId, descendantUserId);
    }

    @Override
    public List<Long> listAncestorUserIds(Long userId) {
        return memberReferrerChainHelper.listAncestorsInclusiveParent(userId);
    }

    @Override
    public void freezeClientUser(Long userId) {
        if (userId == null) {
            return;
        }
        MemberClientUser user = memberClientUserMapper.selectById(userId);
        if (user == null || "DISABLE".equals(user.getUserStatus())) {
            return;
        }
        user.setUserStatus("DISABLE");
        memberClientUserMapper.updateById(user);
    }

    @Override
    public void updateClientRealname(MemberClientRealnameParam param) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        MemberClientUser user = memberClientUserMapper.selectById(param.getUserId());
        if (user == null) {
            return;
        }
        user.setName(param.getRealName());
        user.setIdCardType(param.getIdCardType());
        user.setIdCardNumber(param.getIdCardNumber());
        memberClientUserMapper.updateById(user);
    }

    @Override
    public MemberClientUserExtParam getOrCreateClientUserExt(Long userId) {
        if (userId == null) {
            return null;
        }
        return toExtParam(ensureClientUserExt(userId));
    }

    @Override
    public void upsertClientUserExt(MemberClientUserExtParam param) {
        if (param == null || param.getUserId() == null) {
            return;
        }
        MemberClientUserExt ext = ensureClientUserExt(param.getUserId());
        if (param.getRealnameStatus() != null) {
            ext.setRealnameStatus(param.getRealnameStatus());
        }
        if (param.getRealnameRejectReason() != null) {
            ext.setRealnameRejectReason(param.getRealnameRejectReason());
        }
        if (param.getIdCardFrontUrl() != null) {
            ext.setIdCardFrontUrl(param.getIdCardFrontUrl());
        }
        if (param.getIdCardBackUrl() != null) {
            ext.setIdCardBackUrl(param.getIdCardBackUrl());
        }
        if (param.getRealnameSubmitTime() != null) {
            ext.setRealnameSubmitTime(param.getRealnameSubmitTime());
        }
        if (param.getRealnameAuditTime() != null) {
            ext.setRealnameAuditTime(param.getRealnameAuditTime());
        }
        if (param.getRealnameAuditUser() != null) {
            ext.setRealnameAuditUser(param.getRealnameAuditUser());
        }
        if (param.getPayeeAccountsJson() != null) {
            ext.setPayeeAccountsJson(param.getPayeeAccountsJson());
        }
        if (param.getEnterpriseJson() != null) {
            ext.setEnterpriseJson(param.getEnterpriseJson());
        }
        if (param.getContractsJson() != null) {
            ext.setContractsJson(param.getContractsJson());
        }
        memberClientUserExtMapper.updateById(ext);
    }

    @Override
    public void assertCanTransfer(Long userId) {
        memberUserBlacklistService.assertCanTransfer(userId);
    }

    private MemberClientUserExt ensureClientUserExt(Long userId) {
        MemberClientUserExt ext = memberClientUserExtMapper.selectOne(new LambdaQueryWrapper<MemberClientUserExt>()
                .eq(MemberClientUserExt::getUserId, userId)
                .last("LIMIT 1"));
        if (ext != null) {
            if (StrUtil.isBlank(ext.getRealnameStatus())) {
                ext.setRealnameStatus("none");
            }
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

    private MemberClientUserExtParam toExtParam(MemberClientUserExt ext) {
        MemberClientUserExtParam param = new MemberClientUserExtParam();
        param.setUserId(ext.getUserId());
        param.setRealnameStatus(ext.getRealnameStatus());
        param.setRealnameRejectReason(ext.getRealnameRejectReason());
        param.setIdCardFrontUrl(ext.getIdCardFrontUrl());
        param.setIdCardBackUrl(ext.getIdCardBackUrl());
        param.setRealnameSubmitTime(ext.getRealnameSubmitTime());
        param.setRealnameAuditTime(ext.getRealnameAuditTime());
        param.setRealnameAuditUser(ext.getRealnameAuditUser());
        param.setPayeeAccountsJson(ext.getPayeeAccountsJson());
        param.setEnterpriseJson(ext.getEnterpriseJson());
        param.setContractsJson(ext.getContractsJson());
        return param;
    }

    private List<MemberProfileSnapshot> toSnapshots(List<MemberUserExt> exts) {
        if (exts == null || exts.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> ids = exts.stream().map(MemberUserExt::getId).filter(Objects::nonNull).toList();
        Map<Long, MemberClientUser> clientMap = ids.isEmpty() ? Map.of()
                : memberClientUserMapper.selectBatchIds(ids).stream()
                .filter(c -> c.getId() != null)
                .collect(Collectors.toMap(MemberClientUser::getId, Function.identity(), (a, b) -> a));
        Map<Long, Long> parentMap = loadParentMap(ids);
        List<MemberProfileSnapshot> result = new ArrayList<>(exts.size());
        for (MemberUserExt ext : exts) {
            if (ext.getId() == null) {
                continue;
            }
            result.add(toSnapshot(ext.getId(), ext, clientMap.get(ext.getId()), parentMap.get(ext.getId())));
        }
        return result;
    }

    private Map<Long, Long> loadParentMap(Collection<Long> userIds) {
        Map<Long, Long> parentMap = new HashMap<>();
        if (userIds == null || userIds.isEmpty()) {
            return parentMap;
        }
        memberReferrerService.list(new LambdaQueryWrapper<MemberReferrer>()
                        .select(MemberReferrer::getUserId, MemberReferrer::getParentUserId)
                        .in(MemberReferrer::getUserId, userIds))
                .forEach(r -> {
                    if (r.getUserId() != null) {
                        parentMap.put(r.getUserId(), r.getParentUserId());
                    }
                });
        return parentMap;
    }

    private MemberProfileSnapshot toSnapshot(Long userId, MemberUserExt ext, MemberClientUser client, Long parentUserId) {
        MemberProfileSnapshot snapshot = new MemberProfileSnapshot();
        snapshot.setUserId(userId);
        snapshot.setParentUserId(parentUserId);
        if (client != null) {
            snapshot.setCid(client.getCid());
            snapshot.setName(StrUtil.blankToDefault(client.getNickname(),
                    StrUtil.blankToDefault(client.getName(), client.getAccount())));
            snapshot.setCreateTime(client.getCreateTime());
        }
        if (ext != null) {
            snapshot.setIdentityTag(ext.getIdentityTag());
            snapshot.setBenefitLevel(ext.getBenefitLevel());
            snapshot.setRoleCodesJson(ext.getRoleCodesJson());
            snapshot.setBoundServiceProviderId(ext.getBoundServiceProviderId());
            snapshot.setCommissionCalcEnabled(ext.getCommissionCalcEnabled());
            snapshot.setSpecialIdentity(ext.getSpecialIdentity());
            snapshot.setProvince(ext.getRegionProvince());
            snapshot.setCity(ext.getRegionCity());
            snapshot.setDistrict(ext.getRegionDistrict());
        }
        return snapshot;
    }
}
