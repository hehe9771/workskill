/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 阶段付比例、各阶段支付方式，以及体验单前置抵扣账户。
 */
public final class ShopProductStagePayRules {

    public static final String ACCOUNT_SUBSIDY = "SUBSIDY";
    public static final String ACCOUNT_VOUCHER = "VOUCHER";
    public static final String ACCOUNT_COUPON = "COUPON";

    public static final String METHOD_WECHAT = "WECHAT";
    public static final String METHOD_ALIPAY = "ALIPAY";
    public static final String METHOD_BALANCE = "BALANCE";

    /** 第一阶段比例上限。第二阶段因此不低于 50%。 */
    public static final int STAGE1_RATIO_CAP = 50;

    private static final Set<String> ACCOUNTS = Set.of(ACCOUNT_SUBSIDY, ACCOUNT_VOUCHER, ACCOUNT_COUPON);
    private static final Set<String> METHODS = Set.of(
            METHOD_WECHAT, METHOD_ALIPAY, METHOD_BALANCE, ACCOUNT_SUBSIDY, ACCOUNT_VOUCHER,
            "RECHARGE_CREDIT", ACCOUNT_COUPON);

    private ShopProductStagePayRules() {
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setPreDeductAccounts(normalizeAccounts(product.getPreDeductAccounts()));
        if ("Y".equalsIgnoreCase(product.getIsGiftPackage())) {
            product.setAllowStagePay("N");
        } else {
            product.setAllowStagePay(ShopProductProxyPayRules.yn(product.getAllowStagePay(), "N"));
        }
        if (!"Y".equals(product.getAllowStagePay())) {
            product.setStagePayLottery("N");
            product.setStage1Ratio(null);
            product.setStage1PayMethods("");
            product.setStage2Ratio(null);
            product.setStage2PayMethods("");
            return;
        }
        product.setStagePayLottery(ShopProductProxyPayRules.yn(product.getStagePayLottery(), "N"));
        Integer stage1 = product.getStage1Ratio();
        Integer stage2 = product.getStage2Ratio();
        if (stage1 == null || stage2 == null || stage1 < 0 || stage1 > STAGE1_RATIO_CAP
                || stage2 < STAGE1_RATIO_CAP || stage2 > 100 || stage1 + stage2 != 100) {
            throw new CommonException("第一阶段不超过 50%，第二阶段不低于 50%，且合计 100");
        }
        String methods1 = normalizeMethods(product.getStage1PayMethods());
        String methods2 = normalizeMethods(product.getStage2PayMethods());
        if (StrUtil.isBlank(methods1) || StrUtil.isBlank(methods2)) {
            throw new CommonException("请选择各阶段允许的支付方式");
        }
        product.setStage1PayMethods(methods1);
        product.setStage2PayMethods(methods2);
    }

    public static boolean isAllowed(ShopProduct product) {
        return product != null && "Y".equalsIgnoreCase(product.getAllowStagePay());
    }

    /** 阶段代抽只在允许阶段付时生效。 */
    public static String clientLottery(ShopProduct product) {
        if (!isAllowed(product)) {
            return "N";
        }
        return ShopProductProxyPayRules.yn(product.getStagePayLottery(), "N");
    }

    public static Set<String> preDeductAccounts(ShopProduct product) {
        if (product == null) {
            return Set.of();
        }
        return parseAccounts(product.getPreDeductAccounts());
    }

    public static Set<String> parseAccounts(String raw) {
        return parse(raw, ACCOUNTS);
    }

    public static Set<String> parseMethods(String raw) {
        return parse(raw, METHODS);
    }

    public static String normalizeAccounts(String raw) {
        return join(parseAccounts(raw));
    }

    public static String normalizeMethods(String raw) {
        return join(parseMethods(raw));
    }

    /** 各商品都限制了支付方式时取交集；有商品未配置则不额外限制。 */
    public static StageMethods stageMethods(List<ShopProduct> products, int stage) {
        Set<String> allowed = null;
        if (products == null) {
            return StageMethods.unrestricted();
        }
        for (ShopProduct product : products) {
            if (product == null) {
                continue;
            }
            String raw = stage == 1 ? product.getStage1PayMethods() : product.getStage2PayMethods();
            Set<String> methods = parseMethods(raw);
            if (methods.isEmpty()) {
                return StageMethods.unrestricted();
            }
            if (allowed == null) {
                allowed = new LinkedHashSet<>(methods);
            } else {
                allowed.retainAll(methods);
            }
        }
        if (allowed == null) {
            return StageMethods.unrestricted();
        }
        return new StageMethods(true, Set.copyOf(allowed));
    }

    /** 已配置比例时返回第一阶段比例；未配置返回 null；商品之间不一致则拒绝。 */
    public static Integer commonStage1Ratio(List<ShopProduct> products) {
        Integer ratio = null;
        boolean seen = false;
        if (products == null) {
            return null;
        }
        for (ShopProduct product : products) {
            if (!isAllowed(product)) {
                continue;
            }
            seen = true;
            if (product.getStage1Ratio() == null) {
                return null;
            }
            if (ratio == null) {
                ratio = product.getStage1Ratio();
            } else if (!ratio.equals(product.getStage1Ratio())) {
                throw new CommonException("阶段代付比例不一致");
            }
        }
        return seen ? ratio : null;
    }

    public static BigDecimal amountForRatio(BigDecimal payAmount, int ratio) {
        BigDecimal pay = payAmount == null ? BigDecimal.ZERO : payAmount;
        return pay.multiply(BigDecimal.valueOf(ratio))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    /** 没配比例时按 50% 封顶；显式 0 就是 0，配了更低的比例时用更低的，已有超过 50% 的配置也压到 50%。 */
    public static int stage1CapRatio(Integer configured) {
        if (configured == null || configured < 0) {
            return STAGE1_RATIO_CAP;
        }
        return Math.min(configured, STAGE1_RATIO_CAP);
    }

    /** 第一阶段金额向下取整到分，保证不超过比例。 */
    public static BigDecimal maxStageAmount(BigDecimal payAmount, int ratio) {
        BigDecimal pay = payAmount == null ? BigDecimal.ZERO : payAmount;
        int capped = stage1CapRatio(ratio);
        return pay.multiply(BigDecimal.valueOf(capped))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.DOWN);
    }

    public static void assertStageAmount(BigDecimal payAmount, int ratio, BigDecimal stageAmount) {
        int capped = stage1CapRatio(ratio);
        BigDecimal cap = maxStageAmount(payAmount, capped);
        BigDecimal actual = stageAmount == null
                ? null
                : stageAmount.setScale(2, RoundingMode.HALF_UP);
        if (actual == null || actual.compareTo(cap) > 0) {
            throw new CommonException("第一阶段不能超过应付的{}%", capped);
        }
    }

    public static void assertMethodAllowed(StageMethods methods, Boolean useBalance,
                                            String payMethod, String payPlatform, String payType) {
        if (methods == null || !methods.restricted()) {
            return;
        }
        if (Boolean.TRUE.equals(useBalance) && !methods.allowed().contains(METHOD_BALANCE)) {
            throw new CommonException("当前阶段不支持该支付方式");
        }
        assertOne(methods, payMethod);
        assertOne(methods, payPlatform);
        assertOne(methods, payType);
    }

    public record StageMethods(boolean restricted, Set<String> allowed) {
        public static StageMethods unrestricted() {
            return new StageMethods(false, Set.of());
        }
    }

    private static void assertOne(StageMethods methods, String raw) {
        if (StrUtil.isBlank(raw)) {
            return;
        }
        String canonical = canonicalMethod(raw);
        if (!methods.allowed().contains(canonical)) {
            throw new CommonException("当前阶段不支持该支付方式");
        }
    }

    static String canonicalMethod(String raw) {
        String code = raw.trim().toUpperCase();
        if ("WECHAT".equals(code) || "WX".equals(code) || "WXPAY".equals(code)) {
            return METHOD_WECHAT;
        }
        if ("ALIPAY".equals(code) || "ALI".equals(code) || "ZFB".equals(code)) {
            return METHOD_ALIPAY;
        }
        return code;
    }

    private static Set<String> parse(String raw, Set<String> known) {
        Set<String> values = new LinkedHashSet<>();
        if (StrUtil.isBlank(raw)) {
            return values;
        }
        for (String part : raw.split(",")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            String code = canonicalMethod(part);
            if (known.contains(code)) {
                values.add(code);
            }
        }
        return values;
    }

    private static String join(Set<String> values) {
        return values == null || values.isEmpty() ? "" : String.join(",", values);
    }
}
