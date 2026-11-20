/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.param.MemberClientRealnameParam;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.param.MemberIdentitySyncParam;
import vip.ql.member.api.result.MemberLevelOption;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface MemberProfileApi {
    Long resolveToInternalIdLong(String input);
    String resolveToInternalId(String input);
    String resolveForFilter(String input);
    Long resolveForFilterLong(Long input);
    Map<Long, Integer> mapCidByLongIds(Collection<Long> userIds);
    List<Long> listUserIdsByCid(Integer cid);
    List<Long> listUserIdsByBenefitLevel(String benefitLevel);
    List<Long> listUserIdsByBeneficiaryCode(String beneficiaryCode);
    boolean isDeliveryStationUser(Long userId);
    MemberProfileSnapshot getSnapshot(Long userId);
    List<MemberProfileSnapshot> listSnapshots(Collection<Long> userIds);
    List<MemberProfileSnapshot> listSnapshotsByIdentityTag(String identityTag);
    MemberProfileSnapshot findFirstBySpecialIdentity(String specialIdentity);
    Long getDirectParentUserId(Long userId);
    List<Long> listChildUserIds(Long parentUserId);
    long countChildren(Long parentUserId);
    BigDecimal getDiscountRate(String benefitLevel);
    void evaluateUserLevel(Long userId);
    long getRegisteredUserCount();
    long getRegisteredUserCountBetween(long fromMillis, long toMillis);
    long getStatValue(String statsKey, long defaultValue);
    void setStatValue(String statsKey, long value);
    List<MemberLevelOption> listLevelOptions();
    boolean bindIfAbsent(Long userId, Long parentUserId);
    void setBoundServiceProviderId(Long userId, Long providerId);
    void editBenefitLevel(Long userId, String benefitLevel);
    void syncIdentity(MemberIdentitySyncParam param);
    boolean isDownlineOf(Long ancestorUserId, Long descendantUserId);

    /** 从直推上级起向上的祖先 userId 列表，不含 userId 自身。 */
    List<Long> listAncestorUserIds(Long userId);
    void freezeClientUser(Long userId);
    void updateClientRealname(MemberClientRealnameParam param);
    MemberClientUserExtParam getOrCreateClientUserExt(Long userId);
    void upsertClientUserExt(MemberClientUserExtParam param);
    void assertCanTransfer(Long userId);
}
