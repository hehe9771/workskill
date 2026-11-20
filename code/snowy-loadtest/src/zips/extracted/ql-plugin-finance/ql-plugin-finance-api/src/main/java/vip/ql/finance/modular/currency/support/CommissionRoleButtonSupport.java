package vip.ql.finance.modular.currency.support;

import cn.hutool.core.util.StrUtil;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 佣金转余额、佣金转补贴券按角色编码判断。USER 是普通会员。
 * 盟主的历史编码视为同一个角色。
 */
public final class CommissionRoleButtonSupport {

    public static final String ORDINARY_MEMBER = "USER";

    private static final Set<String> ALLIANCE = Set.of("providera", "custom_stationmaster", "custom_meng");

    private CommissionRoleButtonSupport() {
    }

    public static String normalize(String roleCode) {
        return StrUtil.blankToDefault(roleCode, ORDINARY_MEMBER).trim().toLowerCase(Locale.ROOT);
    }

    /**
     * 名单为空表示都没开。名单里的编码与当前角色相同，或同属盟主别名时允许。
     */
    public static boolean allows(List<String> configured, String roleCode) {
        if (configured == null || configured.isEmpty()) {
            return false;
        }
        String current = normalize(roleCode);
        for (String item : configured) {
            if (StrUtil.isBlank(item)) {
                continue;
            }
            String configuredCode = item.trim().toLowerCase(Locale.ROOT);
            if (configuredCode.equals(current) || sameAlliance(configuredCode, current)) {
                return true;
            }
        }
        return false;
    }

    /** 盟主、服务商转余额和转补贴券时按全部佣金扣。其余身份只扣签到进入佣金的部分。 */
    public static boolean convertsFullCommission(String roleCode) {
        String current = normalize(roleCode);
        return "providerb".equals(current) || ALLIANCE.contains(current);
    }

    private static boolean sameAlliance(String left, String right) {
        return ALLIANCE.contains(left) && ALLIANCE.contains(right);
    }
}
