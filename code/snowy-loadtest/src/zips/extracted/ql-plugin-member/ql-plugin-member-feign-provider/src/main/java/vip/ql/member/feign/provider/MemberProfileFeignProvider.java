/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign.provider;

import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.RestController;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.param.MemberClientRealnameParam;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.param.MemberIdentitySyncParam;
import vip.ql.member.api.result.MemberLevelOption;
import vip.ql.member.api.result.MemberProfileSnapshot;
import vip.ql.member.feign.MemberProfileFeign;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@RestController
public class MemberProfileFeignProvider implements MemberProfileFeign {

    @Resource(name = "memberProfileApiProvider")
    private MemberProfileApi memberProfileApi;

    @Override
    public Long resolveToInternalIdLong(String input) {
        return memberProfileApi.resolveToInternalIdLong(input);
    }

    @Override
    public String resolveToInternalId(String input) {
        return memberProfileApi.resolveToInternalId(input);
    }

    @Override
    public String resolveForFilter(String input) {
        return memberProfileApi.resolveForFilter(input);
    }

    @Override
    public Long resolveForFilterLong(Long input) {
        return memberProfileApi.resolveForFilterLong(input);
    }

    @Override
    public Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds) {
        return memberProfileApi.mapCidByLongIds(userIds);
    }

    @Override
    public List<Long> listUserIdsByCid(Integer cid) {
        return memberProfileApi.listUserIdsByCid(cid);
    }

    @Override
    public List<Long> listUserIdsByBenefitLevel(String benefitLevel) {
        return memberProfileApi.listUserIdsByBenefitLevel(benefitLevel);
    }

    @Override
    public List<Long> listUserIdsByBeneficiaryCode(String beneficiaryCode) {
        return memberProfileApi.listUserIdsByBeneficiaryCode(beneficiaryCode);
    }

    @Override
    public boolean isDeliveryStationUser(Long userId) {
        return memberProfileApi.isDeliveryStationUser(userId);
    }

    @Override
    public MemberProfileSnapshot getSnapshot(Long userId) {
        return memberProfileApi.getSnapshot(userId);
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshots(Collection<Long> userIds) {
        return memberProfileApi.listSnapshots(userIds);
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshotsByIdentityTag(String identityTag) {
        return memberProfileApi.listSnapshotsByIdentityTag(identityTag);
    }

    @Override
    public MemberProfileSnapshot findFirstBySpecialIdentity(String specialIdentity) {
        return memberProfileApi.findFirstBySpecialIdentity(specialIdentity);
    }

    @Override
    public Long getDirectParentUserId(Long userId) {
        return memberProfileApi.getDirectParentUserId(userId);
    }

    @Override
    public List<Long> listChildUserIds(Long parentUserId) {
        return memberProfileApi.listChildUserIds(parentUserId);
    }

    @Override
    public long countChildren(Long parentUserId) {
        return memberProfileApi.countChildren(parentUserId);
    }

    @Override
    public BigDecimal getDiscountRate(String benefitLevel) {
        return memberProfileApi.getDiscountRate(benefitLevel);
    }

    @Override
    public void evaluateUserLevel(Long userId) {
        memberProfileApi.evaluateUserLevel(userId);
    }

    @Override
    public long getRegisteredUserCount() {
        return memberProfileApi.getRegisteredUserCount();
    }

    @Override
    public long getRegisteredUserCountBetween(long fromMillis, long toMillis) {
        return memberProfileApi.getRegisteredUserCountBetween(fromMillis, toMillis);
    }

    @Override
    public long getStatValue(String statsKey, long defaultValue) {
        return memberProfileApi.getStatValue(statsKey, defaultValue);
    }

    @Override
    public void setStatValue(String statsKey, long value) {
        memberProfileApi.setStatValue(statsKey, value);
    }

    @Override
    public List<MemberLevelOption> listLevelOptions() {
        return memberProfileApi.listLevelOptions();
    }

    @Override
    public boolean bindIfAbsent(Long userId, Long parentUserId) {
        return memberProfileApi.bindIfAbsent(userId, parentUserId);
    }

    @Override
    public void setBoundServiceProviderId(Long userId, Long providerId) {
        memberProfileApi.setBoundServiceProviderId(userId, providerId);
    }

    @Override
    public void editBenefitLevel(Long userId, String benefitLevel) {
        memberProfileApi.editBenefitLevel(userId, benefitLevel);
    }

    @Override
    public void syncIdentity(MemberIdentitySyncParam param) {
        memberProfileApi.syncIdentity(param);
    }

    @Override
    public boolean isDownlineOf(Long ancestorUserId, Long descendantUserId) {
        return memberProfileApi.isDownlineOf(ancestorUserId, descendantUserId);
    }

    @Override
    public List<Long> listAncestorUserIds(Long userId) {
        return memberProfileApi.listAncestorUserIds(userId);
    }

    @Override
    public void freezeClientUser(Long userId) {
        memberProfileApi.freezeClientUser(userId);
    }

    @Override
    public void updateClientRealname(MemberClientRealnameParam param) {
        memberProfileApi.updateClientRealname(param);
    }

    @Override
    public MemberClientUserExtParam getOrCreateClientUserExt(Long userId) {
        return memberProfileApi.getOrCreateClientUserExt(userId);
    }

    @Override
    public void upsertClientUserExt(MemberClientUserExtParam param) {
        memberProfileApi.upsertClientUserExt(param);
    }

    @Override
    public void assertCanTransfer(Long userId) {
        memberProfileApi.assertCanTransfer(userId);
    }
}
