/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;

import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 首次支付方式支撑
 *
 * @author lyq
 */
public final class FirstPayMethodsSupport {

    public static final List<String> ASSET_BAN_CODES = List.of(
            "BALANCE", "SUBSIDY", "VOUCHER", "POINT", "REFUND_CREDIT", "RECHARGE_CREDIT");

    private static final Set<String> ASSET_BAN_SET = Set.copyOf(ASSET_BAN_CODES);

    private FirstPayMethodsSupport() {}

    /** CSV 拆成去重后的支付码，空串当没勾选。 */
    public static List<String> parse(String csv) {
        if (StrUtil.isBlank(csv)) {
            return List.of();
        }
        // LinkedHashSet 去重且保勾选顺序
        return Arrays.stream(csv.split(","))
                .map(String::trim)
                .filter(StrUtil::isNotBlank)
                .map(FirstPayMethodsSupport::normalize)
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.collectingAndThen(
                        Collectors.toCollection(LinkedHashSet::new),
                        List::copyOf));
    }

    /**
     * 保存前校验：仅体验开启时检查 CSV，且只能勾选钱包类资产。
     */
    public static void validateForSave(String csv) {
        List<String> methods = parse(csv);
        if (methods.isEmpty()) {
            return;
        }
        if (methods.stream().anyMatch(code -> !ASSET_BAN_SET.contains(code))) {
            throw new IllegalArgumentException("第一次购买禁用支付方式只能选择钱包资产");
        }
    }

    /**
     * 自己支付要藏掉的方式：第一次购买先看第一次购买禁用，再并上营销设置里的禁止支付方式。
     * 名单留空表示这一层不额外禁用。
     */
    public static List<String> mergeDisabled(boolean firstPurchase, String firstPayMethods, String bannedPayMethods) {
        LinkedHashSet<String> disabled = new LinkedHashSet<>();
        if (firstPurchase) {
            disabled.addAll(parse(firstPayMethods));
        }
        disabled.addAll(parse(bannedPayMethods));
        return List.copyOf(disabled);
    }

    /**
     * 下单运行时：解析失败或含非法码时回落到默认全禁钱包资产。
     */
    public static List<String> parseForRuntime(String csv) {
        List<String> parsed = parse(csv);
        if (parsed.isEmpty() || parsed.stream().anyMatch(code -> !ASSET_BAN_SET.contains(code))) {
            return ASSET_BAN_CODES;
        }
        return parsed;
    }

    /** 体验首段是否禁了该钱包资产；微信/支付宝这类现金码一律不算禁。 */
    public static boolean isBannedOnFirstPortion(String csv, String payType) {
        String code = normalize(payType);
        if (!ASSET_BAN_SET.contains(code)) {
            return false;
        }
        return parseForRuntime(csv).contains(code);
    }

    /** 余额/补贴/积分/退款金全禁时，首段只能走现金。复购券不挡现金判定。 */
    public static boolean firstPortionRequiresCash(String csv) {
        List<String> banned = parseForRuntime(csv);
        return banned.contains("BALANCE")
                && banned.contains("SUBSIDY")
                && banned.contains("POINT")
                && banned.contains("REFUND_CREDIT");
    }

    /** 没填比例：必须现金就默认 100，否则 0。 */
    public static int normalizeCashPayRatio(Integer ratio, boolean firstPortionRequiresCash) {
        if (ratio != null) {
            if (ratio < 0 || ratio > 100) {
                throw new IllegalArgumentException("体验单现金支付比例须为0到100");
            }
            return ratio;
        }
        return firstPortionRequiresCash ? 100 : 0;
    }

    /** 体验关着或没填比例就不拦；填了必须 0~100。 */
    public static void validateCashPayRatioForSave(boolean firstExperienceOn, Integer ratio) {
        if (!firstExperienceOn) {
            return;
        }
        if (ratio == null) {
            return;
        }
        if (ratio < 0 || ratio > 100) {
            throw new IllegalArgumentException("体验单现金支付比例须为0到100");
        }
    }

    /** 钱包资产中文名，给下单拦截文案用。 */
    public static String assetDisplayName(String payType) {
        return switch (normalize(payType)) {
            case "BALANCE" -> "余额";
            case "SUBSIDY" -> "补贴券";
            case "VOUCHER" -> "复购券";
            case "POINT" -> "积分";
            case "REFUND_CREDIT" -> "退款金";
            case "RECHARGE_CREDIT" -> "充值金";
            default -> StrUtil.blankToDefault(payType, "该方式");
        };
    }

    /** 统一大写；POINTS 兼容成 POINT。 */
    private static String normalize(String code) {
        String value = StrUtil.blankToDefault(code, "").trim().toUpperCase(Locale.ROOT);
        if ("POINTS".equals(value)) {
            return "POINT";
        }
        return value;
    }
}
