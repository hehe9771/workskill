/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.support;

import cn.hutool.core.util.StrUtil;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeDetailResult;
import vip.ql.finance.modular.dashboard.result.FinanceFundPoolIeSummaryResult;
import vip.ql.finance.modular.dashboard.result.FinanceIncomeExpenseItemResult;
import vip.ql.finance.modular.fundpoolday.entity.FinanceFundPoolDayStat;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 财务资金资金池日统计支撑
 *
 * @author lyq
 */
public final class FinanceFundPoolDayStatSupport {

    private FinanceFundPoolDayStatSupport() {
    }

    public static List<FinanceFundPoolDayStat> toDayStatRows(LocalDate statDate,
                                                             FinanceFundPoolIeSummaryResult summary,
                                                             List<FinanceFundPoolIeDetailResult> details) {
        Map<String, Integer> counts = new HashMap<>();
        if (details != null) {
            for (FinanceFundPoolIeDetailResult d : details) {
                if (d == null || StrUtil.isBlank(d.getCategory())) {
                    continue;
                }
                String ft = "收入".equals(d.getFlowType()) ? "INCOME" : "EXPENSE";
                String key = ft + "|" + d.getCategory();
                counts.merge(key, 1, Integer::sum);
            }
        }
        List<FinanceFundPoolDayStat> rows = new ArrayList<>();
        if (summary == null) {
            return rows;
        }
        String poolType = summary.getPoolType();
        appendItems(rows, statDate, poolType, "INCOME", summary.getIncomeItems(), counts);
        appendItems(rows, statDate, poolType, "EXPENSE", summary.getExpenseItems(), counts);
        return rows;
    }

    private static void appendItems(List<FinanceFundPoolDayStat> rows, LocalDate statDate, String poolType,
                                    String flowType, List<FinanceIncomeExpenseItemResult> items,
                                    Map<String, Integer> counts) {
        if (items == null) {
            return;
        }
        for (FinanceIncomeExpenseItemResult item : items) {
            if (item == null || StrUtil.isBlank(item.getType())) {
                continue;
            }
            FinanceFundPoolDayStat row = new FinanceFundPoolDayStat();
            row.setStatDate(statDate);
            row.setPoolType(poolType);
            row.setFlowType(flowType);
            row.setCategory(item.getType());
            row.setAmount(item.getAmount() == null ? BigDecimal.ZERO : item.getAmount());
            row.setTxnCount(counts.getOrDefault(flowType + "|" + item.getType(), 0));
            rows.add(row);
        }
    }

    public static FinanceFundPoolIeSummaryResult fromDayRows(String poolType, String periodType,
                                                             String periodLabel,
                                                             List<FinanceFundPoolDayStat> rows) {
        FinanceFundPoolIeSummaryResult result = FinanceFundPoolIeSupport.emptySkeleton(poolType, periodType, periodLabel);
        Map<String, BigDecimal> map = new HashMap<>();
        if (rows != null) {
            for (FinanceFundPoolDayStat row : rows) {
                if (row == null || StrUtil.isBlank(row.getCategory())) {
                    continue;
                }
                String key = row.getFlowType() + "|" + row.getCategory();
                map.merge(key, nullToZero(row.getAmount()), BigDecimal::add);
            }
        }
        applyMap(result.getIncomeItems(), "INCOME", map);
        applyMap(result.getExpenseItems(), "EXPENSE", map);
        result.setIncomeTotal(sumItems(result.getIncomeItems()));
        result.setExpenseTotal(sumItems(result.getExpenseItems()));
        result.setBalance(result.getIncomeTotal().subtract(result.getExpenseTotal()));
        reRatio(result.getIncomeItems(), result.getIncomeTotal());
        reRatio(result.getExpenseItems(), result.getExpenseTotal());
        return result;
    }

    public static FinanceFundPoolIeSummaryResult mergeSummaries(FinanceFundPoolIeSummaryResult base,
                                                                FinanceFundPoolIeSummaryResult add) {
        if (base == null) {
            return add;
        }
        if (add == null) {
            return base;
        }
        Map<String, BigDecimal> map = new HashMap<>();
        putItems(map, "INCOME", base.getIncomeItems());
        putItems(map, "EXPENSE", base.getExpenseItems());
        putItems(map, "INCOME", add.getIncomeItems());
        putItems(map, "EXPENSE", add.getExpenseItems());
        return fromDayRows(base.getPoolType(), base.getPeriodType(), base.getPeriodLabel(), toPseudoRows(map));
    }

    private static List<FinanceFundPoolDayStat> toPseudoRows(Map<String, BigDecimal> map) {
        List<FinanceFundPoolDayStat> rows = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> e : map.entrySet()) {
            String[] parts = e.getKey().split("\\|", 2);
            FinanceFundPoolDayStat row = new FinanceFundPoolDayStat();
            row.setFlowType(parts[0]);
            row.setCategory(parts[1]);
            row.setAmount(e.getValue());
            rows.add(row);
        }
        return rows;
    }

    private static void putItems(Map<String, BigDecimal> map, String flowType, List<FinanceIncomeExpenseItemResult> items) {
        if (items == null) {
            return;
        }
        for (FinanceIncomeExpenseItemResult item : items) {
            if (item == null || StrUtil.isBlank(item.getType())) {
                continue;
            }
            map.merge(flowType + "|" + item.getType(), nullToZero(item.getAmount()), BigDecimal::add);
        }
    }

    private static void applyMap(List<FinanceIncomeExpenseItemResult> items, String flowType, Map<String, BigDecimal> map) {
        if (items == null) {
            return;
        }
        for (FinanceIncomeExpenseItemResult item : items) {
            item.setAmount(map.getOrDefault(flowType + "|" + item.getType(), BigDecimal.ZERO));
        }
    }

    private static BigDecimal sumItems(List<FinanceIncomeExpenseItemResult> items) {
        BigDecimal t = BigDecimal.ZERO;
        if (items != null) {
            for (FinanceIncomeExpenseItemResult item : items) {
                t = t.add(nullToZero(item.getAmount()));
            }
        }
        return t;
    }

    private static void reRatio(List<FinanceIncomeExpenseItemResult> items, BigDecimal total) {
        if (items == null) {
            return;
        }
        for (FinanceIncomeExpenseItemResult item : items) {
            if (total == null || total.compareTo(BigDecimal.ZERO) == 0) {
                item.setRatio(BigDecimal.ZERO);
            } else {
                item.setRatio(nullToZero(item.getAmount()).multiply(new BigDecimal("100"))
                        .divide(total, 2, RoundingMode.HALF_UP));
            }
        }
    }

    private static BigDecimal nullToZero(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
