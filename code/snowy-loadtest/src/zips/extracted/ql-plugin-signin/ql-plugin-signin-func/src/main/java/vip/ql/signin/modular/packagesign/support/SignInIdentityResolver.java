/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.signin.modular.packagesign.support;

import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.member.modular.user.util.LotteryAccountResolver;

import java.util.Set;

/**
 * 一键签到身份：驿站优先于推广员，其余按会员。
 *
 * @author lyq
 */
public final class SignInIdentityResolver {

    public static final String STATION = "STATION";
    public static final String PROMOTER = "PROMOTER";
    public static final String MEMBER = "MEMBER";

    private SignInIdentityResolver() {}

    public static String resolve(String roleCodesJson) {
        Set<String> codes = LotteryAccountResolver.extractBeneficiaryCodes(roleCodesJson);
        for (String code : codes) {
            String c = BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code);
            if ("deliveryStation".equals(c) || "custom_car".equals(c)) {
                return STATION;
            }
        }
        for (String code : codes) {
            String c = BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code);
            if ("custom_stationmaster".equals(c)) {
                return PROMOTER;
            }
        }
        return MEMBER;
    }
}
