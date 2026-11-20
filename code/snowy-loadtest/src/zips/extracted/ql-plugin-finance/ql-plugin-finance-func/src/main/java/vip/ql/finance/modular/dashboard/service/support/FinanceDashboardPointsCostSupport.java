/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.ObjectUtil;
import lombok.extern.slf4j.Slf4j;
import vip.ql.common.exception.CommonException;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.function.Function;

/**
 * 财务看板积分成本汇总（纯函数 + 看板专用降级）
 * @author lyq
 */
@Slf4j
public final class FinanceDashboardPointsCostSupport {

    private static final String POINTS = "POINTS";

    private FinanceDashboardPointsCostSupport() {
    }

    /**
     * 看板专用积分→人民币换算：POINTS 未配置/未启用时降级 rate=1 并 warn。
     * 下单路径仍走 {@link FinanceCurrencyConvertService#toRmb} 严格抛错。
     */
    public static Function<BigDecimal, BigDecimal> dashboardPointsToRmb(
            FinanceCurrencyConvertService convertService) {
        return qty -> {
            try {
                return convertService.toRmb(POINTS, qty);
            } catch (CommonException ex) {
                log.warn("财务看板 POINTS 货币配置缺失或未启用，积分成本按 1:1 降级折算: {}", ex.getMessage());
                return fallbackPointsToRmb(qty);
            }
        };
    }

    static BigDecimal fallbackPointsToRmb(BigDecimal qty) {
        return ObjectUtil.defaultIfNull(qty, BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
    }

    public static BigDecimal sumPointsCost(List<ShopOrder> paidOrders,
            Function<BigDecimal, BigDecimal> pointsToRmb) {
        if (ObjectUtil.isEmpty(paidOrders)) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalQty = paidOrders.stream()
                .map(o -> new BigDecimal(ObjectUtil.defaultIfNull(o.getPointsAmount(), 0)))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return pointsToRmb.apply(totalQty);
    }
}
