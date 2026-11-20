package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.date.DateUtil;
import org.junit.jupiter.api.Test;
import vip.ql.finance.modular.dashboard.result.FinanceTrendResult;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FinanceDashboardTrendSupportTest {

    @Test
    void assembleFillsTwelveMonthsAndZerosMissing() {
        Date now = DateUtil.parse("2026-08-13 12:00:00");
        Map<String, BigDecimal> fund = Map.of("2026-06", new BigDecimal("100.50"));
        Map<String, BigDecimal> withdraw = Map.of("2026-08", new BigDecimal("20"));

        FinanceTrendResult result = FinanceDashboardTrendSupport.assemble(now, fund, withdraw);

        assertEquals(12, result.getLabels().size());
        assertEquals("9月", result.getLabels().get(0));
        assertEquals("8月", result.getLabels().get(11));
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getTotalFund().get(0)));
        assertEquals(0, new BigDecimal("100.50").compareTo(result.getTotalFund().get(9)));
        assertEquals(0, new BigDecimal("20").compareTo(result.getWithdraw().get(11)));
        assertTrue(result.getWithdraw().stream().limit(11).allMatch(v -> v.compareTo(BigDecimal.ZERO) == 0));
    }

    @Test
    void toYmMapReadsAliasFromSqlRows() {
        List<Map<String, Object>> rows = List.of(
                Map.of("ym", "2026-06", "total", new BigDecimal("10")),
                Map.of("YM", "2026-07", "TOTAL", 20)
        );
        Map<String, BigDecimal> map = FinanceDashboardTrendSupport.toYmMap(rows);
        assertEquals(0, new BigDecimal("10").compareTo(map.get("2026-06")));
        assertEquals(0, new BigDecimal("20").compareTo(map.get("2026-07")));
    }
}
