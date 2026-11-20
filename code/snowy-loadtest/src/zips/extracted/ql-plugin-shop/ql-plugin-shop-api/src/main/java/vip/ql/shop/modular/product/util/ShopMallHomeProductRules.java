/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.product.util;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * 商城首页和 C 端商品列表不展示的权益套餐。
 * 送服务商身份、拓客次数的商品从申请页和权益页购买。
 */
public final class ShopMallHomeProductRules {

    public static final String GIFT_IDENTITY = "GIFT_IDENTITY";
    public static final String CUSTOMER_ACQUISITION = "CUSTOMER_ACQUISITION";

    private ShopMallHomeProductRules() {
    }

    public static boolean hideFromMall(String benefitType, String params) {
        if (CUSTOMER_ACQUISITION.equals(benefitType)) {
            return true;
        }
        return GIFT_IDENTITY.equals(benefitType) && isServicerIdentityPackage(params);
    }

    /** 开通身份里 mode=SERVICER_DRAFT 且受益人是服务商（或未写受益人）。 */
    static boolean isServicerIdentityPackage(String params) {
        if (StrUtil.isBlank(params) || !JSONUtil.isTypeJSONObject(params)) {
            return false;
        }
        JSONObject json = JSONUtil.parseObj(params);
        if (!"SERVICER_DRAFT".equals(json.getStr("mode"))) {
            return false;
        }
        String beneficiaryCode = json.getStr("beneficiaryCode");
        return StrUtil.isBlank(beneficiaryCode) || "providerB".equalsIgnoreCase(beneficiaryCode);
    }
}
