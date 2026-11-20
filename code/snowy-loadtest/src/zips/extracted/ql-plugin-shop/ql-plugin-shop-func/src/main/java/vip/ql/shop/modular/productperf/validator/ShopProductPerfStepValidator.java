/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.productperf.validator;

import vip.ql.common.exception.CommonException;
import vip.ql.shop.modular.productperf.param.ShopProductPerfStepParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商城商品业绩Step校验
 *
 * @author lyq
 */
public class ShopProductPerfStepValidator {

    public void validate(String enabled, String timeMode, Integer perfWindowDays,
                         List<ShopProductPerfStepParam> steps) {
        if (!"Y".equalsIgnoreCase(enabled)) {
            return;
        }
        if ("DAYS".equalsIgnoreCase(timeMode)
                && (perfWindowDays == null || perfWindowDays < 1)) {
            throw new CommonException("按天统计时业绩窗口天数不能小于1");
        }
        if (steps == null || steps.isEmpty()) {
            throw new CommonException("启用购买业绩规则时至少配置一个档位");
        }

        BigDecimal previousThreshold = null;
        for (int i = 0; i < steps.size(); i++) {
            ShopProductPerfStepParam step = steps.get(i);
            if (step == null || step.getRequiredDirectPerf() == null) {
                throw new CommonException("第{}档门槛金额不能为空", i + 1);
            }
            if (step.getQuotaQty() == null || step.getQuotaQty() < 1) {
                throw new CommonException("第{}档可买件数不能小于1", i + 1);
            }
            BigDecimal threshold = step.getRequiredDirectPerf();
            if (i == 0 && threshold.compareTo(BigDecimal.ZERO) != 0) {
                throw new CommonException("起始档门槛金额必须为0");
            }
            if (previousThreshold != null && threshold.compareTo(previousThreshold) <= 0) {
                throw new CommonException("后续档位门槛金额必须严格递增");
            }
            previousThreshold = threshold;
        }
    }
}
