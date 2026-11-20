/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.user.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

/**
 * LotteryAccountResolver
 *
 * @author lyq
 */
public final class LotteryAccountResolver {
    public static final String BALANCE = "BALANCE";
    public static final String SUBSIDY = "SUBSIDY";
    public static final String COMMISSION = "COMMISSION";

    public static final String PROVIDER = "PROVIDER";
    public static final String LEADER = "LEADER";
    public static final String MEMBER = "MEMBER";

    private static final Set<String> PROVIDER_CODES = Set.of("providerB");
    private static final Set<String> LEADER_CODES = Set.of(
            "custom_stationmaster", "custom_meng", "providerA");

    private LotteryAccountResolver() {}

    public static String normalizeAccount(String account) {
        return StrUtil.blankToDefault(account, BALANCE).trim().toUpperCase(Locale.ROOT);
    }

    public record RoleAccounts(String provider, String leader, String member) {}

    public record Resolved(String matchedRole, String account) {}

    public static boolean hasCommissionAccount(String identityTag) {
        return StrUtil.isNotBlank(BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(identityTag));
    }

    public static String resolveActual(String lotteryAccount, String fallbackAccount, String identityTag) {
        String dest = StrUtil.blankToDefault(lotteryAccount, BALANCE);
        if (!COMMISSION.equals(dest)) {
            return dest;
        }
        if (hasCommissionAccount(identityTag)) {
            return COMMISSION;
        }
        String fallback = StrUtil.blankToDefault(fallbackAccount, BALANCE);
        if (COMMISSION.equals(fallback)) {
            return BALANCE;
        }
        return fallback;
    }

    public static Set<String> extractBeneficiaryCodes(String roleCodesJson) {
        if (StrUtil.isBlank(roleCodesJson)) {
            return Collections.emptySet();
        }
        Set<String> codes = new HashSet<>();
        try {
            if (!JSONUtil.isTypeJSONArray(roleCodesJson)) {
                return Collections.emptySet();
            }
            JSONArray arr = JSONUtil.parseArray(roleCodesJson);
            for (Object item : arr) {
                JSONObject obj = JSONUtil.parseObj(item);
                String status = obj.getStr("status");
                if (StrUtil.isNotBlank(status) && !"active".equalsIgnoreCase(status)) {
                    continue;
                }
                String code = obj.getStr("beneficiaryCode");
                if (StrUtil.isNotBlank(code)) {
                    codes.add(BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code));
                }
            }
        } catch (Exception ignored) {
            return Collections.emptySet();
        }
        return codes;
    }

    public static Resolved resolve(Collection<String> codes, RoleAccounts accounts) {
        Collection<String> safeCodes = codes != null ? codes : Collections.emptyList();
        for (String code : safeCodes) {
            if (PROVIDER_CODES.contains(code)) {
                return new Resolved(PROVIDER, normalizeAccount(accounts.provider()));
            }
        }
        for (String code : safeCodes) {
            if (LEADER_CODES.contains(code)) {
                return new Resolved(LEADER, normalizeAccount(accounts.leader()));
            }
        }
        return new Resolved(MEMBER, normalizeAccount(accounts.member()));
    }
}
