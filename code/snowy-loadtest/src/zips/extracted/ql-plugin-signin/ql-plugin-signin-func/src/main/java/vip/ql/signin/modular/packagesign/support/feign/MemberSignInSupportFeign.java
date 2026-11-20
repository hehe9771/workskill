/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support.feign;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import vip.ql.common.consts.FeignConstant;
import vip.ql.member.api.MemberSignInSupportApi;
import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;

import java.util.List;
import java.util.Map;

/**
 * 签到 → 会员支撑 Feign（指向 ql-member-app）。
 *
 * @author lyq
 */
@FeignClient(name = FeignConstant.MEMBER_APP, contextId = "MemberSignInSupportFeign", primary = false)
public interface MemberSignInSupportFeign extends MemberSignInSupportApi {

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogs")
    long countRewardLogs(@RequestBody(required = false) MemberSignInRewardQueryParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByOrderIds")
    Map<Long, Long> countRewardLogsByOrderIds(@RequestBody(required = false) MemberSignInRewardQueryParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByPackageId")
    long countRewardLogsByPackageId(@RequestBody(required = false) MemberSignInRewardQueryParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/countRewardLogsByPackageIds")
    Map<Long, Long> countRewardLogsByPackageIds(@RequestBody(required = false) MemberSignInRewardQueryParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/listRewardLogs")
    List<MemberSignInRewardLogResult> listRewardLogs(@RequestBody(required = false) MemberSignInRewardQueryParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/creditRewardBalance")
    void creditRewardBalance(@RequestBody(required = false) MemberSignInCreditParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/creditRewardSubsidy")
    void creditRewardSubsidy(@RequestBody(required = false) MemberSignInCreditParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/creditRewardCommission")
    void creditRewardCommission(@RequestBody(required = false) MemberSignInCreditParam param);

    @Override
    @PostMapping("/feign/member/signInSupport/findRoleCodesJson")
    String findRoleCodesJson(@RequestParam(value = "userId", required = false) Long userId);
}
