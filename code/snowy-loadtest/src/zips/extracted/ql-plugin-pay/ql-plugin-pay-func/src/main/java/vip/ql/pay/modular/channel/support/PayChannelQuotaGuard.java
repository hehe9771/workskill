/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.pay.modular.channel.support;

import vip.ql.common.exception.CommonException;

import java.math.BigDecimal;
import java.util.List;

/**
 * 支付通道额度校验
 */
public final class PayChannelQuotaGuard {

    private PayChannelQuotaGuard() {
    }

    /**
     * 只加启用且 dailyQuota&gt;0 的商户。通道 dailyQuota 空或≤0 则通过。
     */
    public static void assertMerchantSum(BigDecimal ruleDailyQuota, List<BigDecimal> enabledMerchantQuotas) {
        if (ruleDailyQuota == null || ruleDailyQuota.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        BigDecimal sum = BigDecimal.ZERO;
        if (enabledMerchantQuotas != null) {
            for (BigDecimal quota : enabledMerchantQuotas) {
                if (quota != null && quota.compareTo(BigDecimal.ZERO) > 0) {
                    sum = sum.add(quota);
                }
            }
        }
        if (sum.compareTo(ruleDailyQuota) > 0) {
            throw new CommonException("子商户日额度合计超出通道 {} 元", sum.subtract(ruleDailyQuota));
        }
    }
}
