/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.api;

import vip.ql.member.api.param.MemberSignInCreditParam;
import vip.ql.member.api.param.MemberSignInRewardQueryParam;
import vip.ql.member.api.result.MemberSignInRewardLogResult;

import java.util.List;
import java.util.Map;

/**
 * 签到红包对会员域依赖（余额入账 / 奖励流水），由 biz 侧实现，signin-app 经 Feign 调用。
 *
 * @author lyq
 */
public interface MemberSignInSupportApi {

    long countRewardLogs(MemberSignInRewardQueryParam param);

    Map<Long, Long> countRewardLogsByOrderIds(MemberSignInRewardQueryParam param);

    long countRewardLogsByPackageId(MemberSignInRewardQueryParam param);

    Map<Long, Long> countRewardLogsByPackageIds(MemberSignInRewardQueryParam param);

    List<MemberSignInRewardLogResult> listRewardLogs(MemberSignInRewardQueryParam param);

    void creditRewardBalance(MemberSignInCreditParam param);

    void creditRewardSubsidy(MemberSignInCreditParam param);

    void creditRewardCommission(MemberSignInCreditParam param);

    String findRoleCodesJson(Long userId);
}
