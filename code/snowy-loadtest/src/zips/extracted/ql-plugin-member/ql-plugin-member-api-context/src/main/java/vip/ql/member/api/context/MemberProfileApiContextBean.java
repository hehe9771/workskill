/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api.context;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;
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

@Component
@Primary
@RequiredArgsConstructor
@ConditionalOnMissingBean(name = "memberProfileApiProvider")
public class MemberProfileApiContextBean implements MemberProfileApi {

    private final MemberProfileFeign memberProfileFeign;

    @Override
    public Long resolveToInternalIdLong(String input) {
        return memberProfileFeign.resolveToInternalIdLong(input);
    }

    @Override
    public String resolveToInternalId(String input) {
        return memberProfileFeign.resolveToInternalId(input);
    }

    @Override
    public String resolveForFilter(String input) {
        return memberProfileFeign.resolveForFilter(input);
    }

    @Override
    public Long resolveForFilterLong(Long input) {
        return memberProfileFeign.resolveForFilterLong(input);
    }

    @Override
    public Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds) {
        return memberProfileFeign.mapCidByLongIds(userIds);
    }

    @Override
    public List<Long> listUserIdsByCid(Integer cid) {
        return memberProfileFeign.listUserIdsByCid(cid);
    }

    @Override
    public List<Long> listUserIdsByBenefitLevel(String benefitLevel) {
        return memberProfileFeign.listUserIdsByBenefitLevel(benefitLevel);
    }

    @Override
    public List<Long> listUserIdsByBeneficiaryCode(String beneficiaryCode) {
        return memberProfileFeign.listUserIdsByBeneficiaryCode(beneficiaryCode);
    }

    @Override
    public boolean isDeliveryStationUser(Long userId) {
        return memberProfileFeign.isDeliveryStationUser(userId);
    }

    @Override
    public MemberProfileSnapshot getSnapshot(Long userId) {
        return memberProfileFeign.getSnapshot(userId);
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshots(Collection<Long> userIds) {
        return memberProfileFeign.listSnapshots(userIds);
    }

    @Override
    public List<MemberProfileSnapshot> listSnapshotsByIdentityTag(String identityTag) {
        return memberProfileFeign.listSnapshotsByIdentityTag(identityTag);
    }

    @Override
    public MemberProfileSnapshot findFirstBySpecialIdentity(String specialIdentity) {
        return memberProfileFeign.findFirstBySpecialIdentity(specialIdentity);
    }

    @Override
    public Long getDirectParentUserId(Long userId) {
        return memberProfileFeign.getDirectParentUserId(userId);
    }

    @Override
    public List<Long> listChildUserIds(Long parentUserId) {
        return memberProfileFeign.listChildUserIds(parentUserId);
    }

    @Override
    public long countChildren(Long parentUserId) {
        return memberProfileFeign.countChildren(parentUserId);
    }

    @Override
    public BigDecimal getDiscountRate(String benefitLevel) {
        return memberProfileFeign.getDiscountRate(benefitLevel);
    }

    @Override
    public void evaluateUserLevel(Long userId) {
        memberProfileFeign.evaluateUserLevel(userId);
    }

    @Override
    public long getRegisteredUserCount() {
        return memberProfileFeign.getRegisteredUserCount();
    }

    @Override
    public long getRegisteredUserCountBetween(long fromMillis, long toMillis) {
        return memberProfileFeign.getRegisteredUserCountBetween(fromMillis, toMillis);
    }

    @Override
    public long getStatValue(String statsKey, long defaultValue) {
        return memberProfileFeign.getStatValue(statsKey, defaultValue);
    }

    @Override
    public void setStatValue(String statsKey, long value) {
        memberProfileFeign.setStatValue(statsKey, value);
    }

    @Override
    public List<MemberLevelOption> listLevelOptions() {
        return memberProfileFeign.listLevelOptions();
    }

    @Override
    public boolean bindIfAbsent(Long userId, Long parentUserId) {
        return memberProfileFeign.bindIfAbsent(userId, parentUserId);
    }

    @Override
    public void setBoundServiceProviderId(Long userId, Long providerId) {
        memberProfileFeign.setBoundServiceProviderId(userId, providerId);
    }

    @Override
    public void editBenefitLevel(Long userId, String benefitLevel) {
        memberProfileFeign.editBenefitLevel(userId, benefitLevel);
    }

    @Override
    public void syncIdentity(MemberIdentitySyncParam param) {
        memberProfileFeign.syncIdentity(param);
    }

    @Override
    public boolean isDownlineOf(Long ancestorUserId, Long descendantUserId) {
        return memberProfileFeign.isDownlineOf(ancestorUserId, descendantUserId);
    }

    @Override
    public List<Long> listAncestorUserIds(Long userId) {
        return memberProfileFeign.listAncestorUserIds(userId);
    }

    @Override
    public void freezeClientUser(Long userId) {
        memberProfileFeign.freezeClientUser(userId);
    }

    @Override
    public void updateClientRealname(MemberClientRealnameParam param) {
        memberProfileFeign.updateClientRealname(param);
    }

    @Override
    public MemberClientUserExtParam getOrCreateClientUserExt(Long userId) {
        return memberProfileFeign.getOrCreateClientUserExt(userId);
    }

    @Override
    public void upsertClientUserExt(MemberClientUserExtParam param) {
        memberProfileFeign.upsertClientUserExt(param);
    }

    @Override
    public void assertCanTransfer(Long userId) {
        memberProfileFeign.assertCanTransfer(userId);
    }
}
