package vip.ql.signin.api.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;

/**
 * 历史签到包。奖池已经发完但次数还在时，只补 0.01，不作用到新订单。
 *
 * 历史包用字段识别：rule_source 以 LEGACY 开头，或 order_id 为空 / 0。
 * 不用创建时间，避免把早期正常订单当成历史包。
 */
public final class LegacySignPackageSupport {

    public static final String RULE_SOURCE = "LEGACY";

    private LegacySignPackageSupport() {}

    public static boolean isHistorical(MemberFirstOrderSign sign) {
        if (sign == null) {
            return false;
        }
        String ruleSource = StrUtil.trim(sign.getRuleSource());
        if (StrUtil.startWithIgnoreCase(ruleSource, RULE_SOURCE)) {
            return true;
        }
        Long orderId = sign.getOrderId();
        return orderId == null || orderId == 0L;
    }
}
