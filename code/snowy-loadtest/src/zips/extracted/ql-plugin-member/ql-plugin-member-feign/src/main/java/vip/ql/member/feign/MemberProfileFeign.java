/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.param.MemberClientRealnameParam;
import vip.ql.member.api.param.MemberClientUserExtParam;
import vip.ql.member.api.param.MemberIdentitySyncParam;
import vip.ql.member.api.result.MemberLevelOption;
import vip.ql.member.api.result.MemberProfileSnapshot;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Map;

@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberProfileFeign", primary = false)
public interface MemberProfileFeign {

    @PostMapping("/feign/member/profile/resolveToInternalIdLong")
    Long resolveToInternalIdLong(@RequestParam("input") String input);

    @PostMapping("/feign/member/profile/resolveToInternalId")
    String resolveToInternalId(@RequestParam("input") String input);

    @PostMapping("/feign/member/profile/resolveForFilter")
    String resolveForFilter(@RequestParam("input") String input);

    @PostMapping("/feign/member/profile/resolveForFilterLong")
    Long resolveForFilterLong(@RequestParam("input") Long input);

    @PostMapping("/feign/member/profile/mapCidByLongIds")
    Map<Long, Integer> mapCidByLongIds(@RequestBody Collection<Long> userIds);

    @PostMapping("/feign/member/profile/listUserIdsByCid")
    List<Long> listUserIdsByCid(@RequestParam("cid") Integer cid);

    @PostMapping("/feign/member/profile/listUserIdsByBenefitLevel")
    List<Long> listUserIdsByBenefitLevel(@RequestParam("benefitLevel") String benefitLevel);

    @PostMapping("/feign/member/profile/listUserIdsByBeneficiaryCode")
    List<Long> listUserIdsByBeneficiaryCode(@RequestParam("beneficiaryCode") String beneficiaryCode);

    @PostMapping("/feign/member/profile/isDeliveryStationUser")
    boolean isDeliveryStationUser(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/getSnapshot")
    MemberProfileSnapshot getSnapshot(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/listSnapshots")
    List<MemberProfileSnapshot> listSnapshots(@RequestBody Collection<Long> userIds);

    @PostMapping("/feign/member/profile/listSnapshotsByIdentityTag")
    List<MemberProfileSnapshot> listSnapshotsByIdentityTag(@RequestParam("identityTag") String identityTag);

    @PostMapping("/feign/member/profile/findFirstBySpecialIdentity")
    MemberProfileSnapshot findFirstBySpecialIdentity(@RequestParam("specialIdentity") String specialIdentity);

    @PostMapping("/feign/member/profile/getDirectParentUserId")
    Long getDirectParentUserId(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/listChildUserIds")
    List<Long> listChildUserIds(@RequestParam("parentUserId") Long parentUserId);

    @PostMapping("/feign/member/profile/countChildren")
    long countChildren(@RequestParam("parentUserId") Long parentUserId);

    @PostMapping("/feign/member/profile/getDiscountRate")
    BigDecimal getDiscountRate(@RequestParam("benefitLevel") String benefitLevel);

    @PostMapping("/feign/member/profile/evaluateUserLevel")
    void evaluateUserLevel(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/getRegisteredUserCount")
    long getRegisteredUserCount();

    @PostMapping("/feign/member/profile/getRegisteredUserCountBetween")
    long getRegisteredUserCountBetween(@RequestParam("fromMillis") long fromMillis,
                                       @RequestParam("toMillis") long toMillis);

    @PostMapping("/feign/member/profile/getStatValue")
    long getStatValue(@RequestParam("statsKey") String statsKey, @RequestParam("defaultValue") long defaultValue);

    @PostMapping("/feign/member/profile/setStatValue")
    void setStatValue(@RequestParam("statsKey") String statsKey, @RequestParam("value") long value);

    @PostMapping("/feign/member/profile/listLevelOptions")
    List<MemberLevelOption> listLevelOptions();

    @PostMapping("/feign/member/profile/bindIfAbsent")
    boolean bindIfAbsent(@RequestParam("userId") Long userId, @RequestParam("parentUserId") Long parentUserId);

    @PostMapping("/feign/member/profile/setBoundServiceProviderId")
    void setBoundServiceProviderId(@RequestParam("userId") Long userId,
                                   @RequestParam("providerId") Long providerId);

    @PostMapping("/feign/member/profile/editBenefitLevel")
    void editBenefitLevel(@RequestParam("userId") Long userId, @RequestParam("benefitLevel") String benefitLevel);

    @PostMapping("/feign/member/profile/syncIdentity")
    void syncIdentity(@RequestBody MemberIdentitySyncParam param);

    @PostMapping("/feign/member/profile/isDownlineOf")
    boolean isDownlineOf(@RequestParam("ancestorUserId") Long ancestorUserId,
                         @RequestParam("descendantUserId") Long descendantUserId);

    @PostMapping("/feign/member/profile/listAncestorUserIds")
    List<Long> listAncestorUserIds(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/freezeClientUser")
    void freezeClientUser(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/updateClientRealname")
    void updateClientRealname(@RequestBody MemberClientRealnameParam param);

    @PostMapping("/feign/member/profile/getOrCreateClientUserExt")
    MemberClientUserExtParam getOrCreateClientUserExt(@RequestParam("userId") Long userId);

    @PostMapping("/feign/member/profile/upsertClientUserExt")
    void upsertClientUserExt(@RequestBody MemberClientUserExtParam param);

    @PostMapping("/feign/member/profile/assertCanTransfer")
    void assertCanTransfer(@RequestParam("userId") Long userId);
}
