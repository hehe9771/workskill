/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.member.modular.user.enums.BeneficiaryMemberRoleMapper;
import vip.ql.shop.modular.product.entity.ShopProduct;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 商城商品代付支付Rules
 *
 * @author lyq
 */
public final class ShopProductProxyPayRules {

    public static final String ROLE_PLAIN_USER = "USER";

    private ShopProductProxyPayRules() {
    }

    public static void apply(ShopProduct product) {
        if (product == null) {
            return;
        }
        product.setAllowSelfPay(yn(product.getAllowSelfPay(), "Y"));
        product.setAllowProxyPay(yn(product.getAllowProxyPay(), "N"));
        String lottery = yn(product.getProxyPayLottery(), "N");
        if ("Y".equals(lottery) && !"Y".equals(product.getAllowProxyPay())) {
            throw new CommonException("开启代抽前必须先允许代付");
        }
        product.setProxyPayLottery("Y".equals(product.getAllowProxyPay()) ? lottery : "N");
        if (!"Y".equals(product.getAllowProxyPay())) {
            product.setProxyPayMethods("");
        } else {
            product.setProxyPayMethods(ShopProductStagePayRules.normalizeMethods(product.getProxyPayMethods()));
        }
        boolean gift = "Y".equalsIgnoreCase(StrUtil.trim(product.getIsGiftPackage()));
        boolean stage = !gift && "Y".equals(yn(product.getAllowStagePay(), "N"));
        if (!"Y".equals(product.getAllowProxyPay()) && !stage) {
            product.setProxyPayRoles("");
            return;
        }
        product.setProxyPayRoles(normalizeRoles(product.getProxyPayRoles()));
    }

    /** 入参没带允许自己支付时保留原值，避免供应商编辑或导入把已关闭的开关打开。 */
    public static void keepSelfPayWhenAbsent(ShopProduct product, String incoming, String existing) {
        if (product != null && StrUtil.isBlank(incoming)) {
            product.setAllowSelfPay(existing);
        }
    }

    /** 入参没带该字段时保留原值，避免供应商编辑或导入把已配身份清掉。 */
    public static void keepRolesWhenAbsent(ShopProduct product, String incoming, String existing) {
        if (product != null && incoming == null) {
            product.setProxyPayRoles(existing);
        }
    }

    /** 入参没带代付支付方式时保留原值，避免供应商编辑或导入把已配方式清掉。 */
    public static void keepMethodsWhenAbsent(ShopProduct product, String incoming, String existing) {
        if (product != null && incoming == null) {
            product.setProxyPayMethods(existing);
        }
    }

    /**
     * 各商品都配了代付支付方式时取交集。有商品没配则不额外限制，
     * 此时补贴券、复购券仍不可用，余额和充值金继续按商品最大抵扣比例。
     */
    public static ShopProductStagePayRules.StageMethods allowedMethods(List<ShopProduct> products) {
        Set<String> allowed = null;
        boolean seen = false;
        if (products == null) {
            return ShopProductStagePayRules.StageMethods.unrestricted();
        }
        for (ShopProduct product : products) {
            if (product == null || !"Y".equalsIgnoreCase(product.getAllowProxyPay())) {
                continue;
            }
            seen = true;
            Set<String> methods = ShopProductStagePayRules.parseMethods(product.getProxyPayMethods());
            if (methods.isEmpty()) {
                return ShopProductStagePayRules.StageMethods.unrestricted();
            }
            if (allowed == null) {
                allowed = new LinkedHashSet<>(methods);
            } else {
                allowed.retainAll(methods);
            }
        }
        if (!seen || allowed == null) {
            return ShopProductStagePayRules.StageMethods.unrestricted();
        }
        return new ShopProductStagePayRules.StageMethods(true, Set.copyOf(allowed));
    }

    /**
     * 代付支付方式白名单。没配名单时补贴券、复购券仍然拒绝；配了名单则只放行名单内的方式。
     * 余额、补贴券、充值金、复购券的金额上限由商品最大抵扣比例另行校验。
     */
    public static void assertAllowed(ShopProductStagePayRules.StageMethods methods, Boolean useBalance,
                                     String payMethod, String payPlatform, String payType) {
        if (methods == null || !methods.restricted()) {
            if (isWalletCoupon(payMethod) || isWalletCoupon(payPlatform) || isWalletCoupon(payType)) {
                throw new CommonException("代付不能使用补贴券或复购券");
            }
            return;
        }
        if (Boolean.TRUE.equals(useBalance)
                && !methods.allowed().contains(ShopProductStagePayRules.METHOD_BALANCE)) {
            throw new CommonException("代付不支持该支付方式");
        }
        assertOne(methods, payMethod);
        assertOne(methods, payPlatform);
        assertOne(methods, payType);
    }

    private static void assertOne(ShopProductStagePayRules.StageMethods methods, String raw) {
        if (StrUtil.isBlank(raw)) {
            return;
        }
        String canonical = ShopProductStagePayRules.canonicalMethod(raw);
        if (!methods.allowed().contains(canonical)) {
            throw new CommonException("代付不支持该支付方式");
        }
    }

    private static boolean isWalletCoupon(String raw) {
        if (StrUtil.isBlank(raw)) {
            return false;
        }
        String code = raw.trim().toUpperCase();
        return ShopProductStagePayRules.ACCOUNT_SUBSIDY.equals(code)
                || ShopProductStagePayRules.ACCOUNT_VOUCHER.equals(code);
    }

    public static boolean isAllowed(ShopProduct product) {
        return product != null && "Y".equalsIgnoreCase(product.getAllowProxyPay());
    }

    /** 未配置时允许自己支付。只有明确 N 才关掉。 */
    public static boolean selfPayAllowed(ShopProduct product) {
        if (product == null || StrUtil.isBlank(product.getAllowSelfPay())) {
            return product != null;
        }
        return "Y".equalsIgnoreCase(product.getAllowSelfPay().trim());
    }

    public static String clientLottery(ShopProduct product) {
        if (!isAllowed(product)) {
            return "N";
        }
        return yn(product.getProxyPayLottery(), "N");
    }

    /**
     * 代付人身份是否命中商品限制。未配置角色时不限制。
     * 普通用户没有任何业务角色；有角色的用户须命中其中任一编码（含历史别名）。
     */
    public static boolean payerRoleAllowed(String proxyPayRoles, Set<String> payerCodes) {
        Set<String> allowed = expandAllowed(proxyPayRoles);
        if (allowed.isEmpty()) {
            return true;
        }
        Set<String> held = payerCodes == null ? Collections.emptySet() : payerCodes;
        if (held.isEmpty()) {
            return allowed.contains(ROLE_PLAIN_USER);
        }
        for (String code : held) {
            if (StrUtil.isBlank(code) || ROLE_PLAIN_USER.equalsIgnoreCase(code)) {
                continue;
            }
            String canonical = BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code.trim());
            for (String alias : BeneficiaryMemberRoleMapper.expandFilterCodes(canonical)) {
                if (allowed.contains(alias)) {
                    return true;
                }
            }
        }
        return false;
    }

    public static boolean payerRoleAllowed(ShopProduct product, Set<String> payerCodes) {
        if (product == null) {
            return true;
        }
        return payerRoleAllowed(product.getProxyPayRoles(), payerCodes);
    }

    /**
     * 从会员扩展抽出代付人仍绑定的角色编码。没有业务角色时返回空集，表示普通用户。
     * 已有角色列表时以列表为准，解绑后残留在主身份、身份标签上的编码不再计入。
     * 列表缺失时才回退到主身份和身份标签，兼容尚未同步角色列表的会员。
     */
    public static Set<String> payerCodes(String roleCodesJson, String specialIdentity, String identityTag) {
        if (StrUtil.isNotBlank(roleCodesJson) && JSONUtil.isTypeJSONArray(roleCodesJson)) {
            return boundRoleCodes(roleCodesJson);
        }
        Set<String> codes = new LinkedHashSet<>();
        if (StrUtil.isNotBlank(specialIdentity)) {
            codes.add(BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(specialIdentity.trim()));
        }
        if (codes.isEmpty()) {
            String inferred = BeneficiaryMemberRoleMapper.inferBeneficiaryFromIdentity(identityTag);
            if (StrUtil.isNotBlank(inferred)) {
                codes.add(inferred);
            }
        }
        return codes;
    }

    /** status 为空视为仍绑定；明确不是 active 的条目是已解绑身份。 */
    private static Set<String> boundRoleCodes(String roleCodesJson) {
        Set<String> codes = new LinkedHashSet<>();
        JSONArray array = JSONUtil.parseArray(roleCodesJson);
        for (Object item : array) {
            if (!(item instanceof JSONObject obj)) {
                continue;
            }
            String status = obj.getStr("status");
            if (StrUtil.isNotBlank(status) && !"active".equalsIgnoreCase(status.trim())) {
                continue;
            }
            String code = obj.getStr("beneficiaryCode");
            if (StrUtil.isNotBlank(code)) {
                codes.add(BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code.trim()));
            }
        }
        return codes;
    }

    public static String normalizeRoles(String raw) {
        if (StrUtil.isBlank(raw)) {
            return "";
        }
        Set<String> codes = new LinkedHashSet<>();
        for (String part : raw.split(",")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            String code = part.trim();
            if (ROLE_PLAIN_USER.equalsIgnoreCase(code)) {
                codes.add(ROLE_PLAIN_USER);
            } else {
                codes.add(BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code));
            }
        }
        return String.join(",", codes);
    }

    public static String yn(String value, String defaultValue) {
        if (StrUtil.isBlank(value)) {
            return defaultValue;
        }
        return "Y".equalsIgnoreCase(value.trim()) ? "Y" : "N";
    }

    private static Set<String> expandAllowed(String proxyPayRoles) {
        if (StrUtil.isBlank(proxyPayRoles)) {
            return Collections.emptySet();
        }
        Set<String> allowed = new LinkedHashSet<>();
        for (String part : proxyPayRoles.split(",")) {
            if (StrUtil.isBlank(part)) {
                continue;
            }
            String code = part.trim();
            if (ROLE_PLAIN_USER.equalsIgnoreCase(code)) {
                allowed.add(ROLE_PLAIN_USER);
                continue;
            }
            String canonical = BeneficiaryMemberRoleMapper.canonicalizeBeneficiaryCode(code);
            allowed.addAll(BeneficiaryMemberRoleMapper.expandFilterCodes(canonical));
        }
        return allowed;
    }
}
