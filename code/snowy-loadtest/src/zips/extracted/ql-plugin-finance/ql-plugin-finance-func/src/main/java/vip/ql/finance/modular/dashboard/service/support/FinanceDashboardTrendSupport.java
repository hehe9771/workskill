/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import vip.ql.finance.modular.dashboard.result.FinanceTrendResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 驾驶舱近十二个月资金趋势装配（纯函数，无 IO）
 * @author lyq
 */
public final class FinanceDashboardTrendSupport {

    public static final int MONTHS = 12;

    private FinanceDashboardTrendSupport() {
    }

    public static Date rangeStart(Date now) {
        return DateUtil.beginOfMonth(DateUtil.offsetMonth(now, -(MONTHS - 1)));
    }

    public static Date rangeEnd(Date now) {
        return DateUtil.endOfMonth(now);
    }

    public static FinanceTrendResult assemble(Date now,
                                              Map<String, BigDecimal> totalFundByYm,
                                              Map<String, BigDecimal> withdrawByYm) {
        FinanceTrendResult result = new FinanceTrendResult();
        List<String> labels = new ArrayList<>(MONTHS);
        List<BigDecimal> totalFund = new ArrayList<>(MONTHS);
        List<BigDecimal> withdraw = new ArrayList<>(MONTHS);
        for (int i = MONTHS - 1; i >= 0; i--) {
            Date month = DateUtil.offsetMonth(now, -i);
            String ym = DateUtil.format(month, "yyyy-MM");
            labels.add((DateUtil.month(month) + 1) + "月");
            totalFund.add(ObjectUtil.defaultIfNull(totalFundByYm.get(ym), BigDecimal.ZERO));
            withdraw.add(ObjectUtil.defaultIfNull(withdrawByYm.get(ym), BigDecimal.ZERO));
        }
        result.setLabels(labels);
        result.setTotalFund(totalFund);
        result.setWithdraw(withdraw);
        return result;
    }

    public static Map<String, BigDecimal> toYmMap(List<Map<String, Object>> rows) {
        Map<String, BigDecimal> result = new HashMap<>();
        if (ObjectUtil.isEmpty(rows)) {
            return result;
        }
        for (Map<String, Object> row : rows) {
            if (row == null || row.isEmpty()) {
                continue;
            }
            String ym = StrUtil.trim(String.valueOf(firstValue(row, "ym")));
            if (StrUtil.isBlank(ym) || "null".equalsIgnoreCase(ym)) {
                continue;
            }
            result.put(ym, toBigDecimal(firstValue(row, "total")));
        }
        return result;
    }

    private static Object firstValue(Map<String, Object> row, String key) {
        Object direct = row.get(key);
        if (direct != null) {
            return direct;
        }
        String upper = key.toUpperCase(Locale.ROOT);
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (entry.getKey() != null && upper.equals(entry.getKey().toUpperCase(Locale.ROOT))) {
                return entry.getValue();
            }
        }
        return null;
    }

    public static BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
