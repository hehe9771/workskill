/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dashboard.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import vip.ql.biz.modular.dashboard.param.BizDashboardQueryParam;
import vip.ql.biz.modular.dashboard.result.*;
import vip.ql.biz.modular.dashboard.service.BizDashboardService;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.finance.modular.revenue.service.FinanceRevenueService;
import vip.ql.logistics.modular.purchaseorder.result.LogisticsPurchaseOrderStatsResult;
import vip.ql.logistics.modular.purchaseorder.service.LogisticsPurchaseOrderService;
import vip.ql.member.api.MemberCheckoutApi;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.business.enums.ProductAllocRoleEnum;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.LongSupplier;
import java.util.stream.Collectors;

/**
 * 经营驾驶舱Service接口实现类
 *
 * @author lyq
 **/
@Service
public class BizDashboardServiceImpl implements BizDashboardService {

    private static final String ORDER_STATUS_WAIT_SHIP = "20";

    @Resource
    private OrderApi orderApi;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Resource
    private FinanceUserCashService financeUserCashService;
    @Resource
    private FinanceRevenueService financeRevenueService;
    @Resource
    private LogisticsPurchaseOrderService logisticsPurchaseOrderService;
    @Resource
    private MemberCheckoutApi memberCheckoutApi;
    @Resource
    private BizRoleMapper bizRoleMapper;
    /**
     * 经营驾驶舱：跨订单/会员/财务/招商聚合；下游挂了只填 0，不把整页打挂。
     */
    @Override
    public BizDashboardSummaryResult summary(BizDashboardQueryParam queryParam) {
        BizDashboardQueryParam param = ObjectUtil.defaultIfNull(queryParam, new BizDashboardQueryParam());
        Date now = new Date();
        Date todayStart = DateUtil.beginOfDay(now);
        Date todayEnd = DateUtil.endOfDay(now);
        Date yesterdayStart = DateUtil.beginOfDay(DateUtil.offsetDay(now, -1));
        Date monthStart = DateUtil.beginOfMonth(now);
        Date monthEnd = DateUtil.endOfMonth(now);
        Date queryStart = earliest(monthStart, yesterdayStart, trendWindowStart(param.getRange(), now));
        Map<String, DayStat> orderDays = indexOrderDays(cached(
                "orderStatsDay:" + DateUtil.format(queryStart, "yyyyMMdd") + ":" + DateUtil.format(todayEnd, "yyyyMMdd"),
                60_000L,
                () -> orderApi.listOrderStatsGrouped(queryStart, todayEnd, "day")));
        Map<String, Long> memberDays = indexMemberDays(queryStart, todayEnd);

        BizDashboardSummaryResult result = new BizDashboardSummaryResult();
        DayStat todayStat = orderDays.getOrDefault(dayKey(todayStart), DayStat.EMPTY);
        DayStat yesterdayStat = orderDays.getOrDefault(dayKey(yesterdayStart), DayStat.EMPTY);
        result.setTodayOrderCount(todayStat.orderCount);
        result.setTodayOrderAmount(todayStat.payAmount);
        result.setTodayAmountChangePercent(calcChangePercent(todayStat.payAmount, yesterdayStat.payAmount));

        DayStat monthStat = sumOrderDays(orderDays, monthStart, todayStart);
        result.setMonthOrderCount(monthStat.orderCount);
        result.setMonthOrderAmount(monthStat.payAmount);

        // 会员/待发货/待入账等跨服务失败只填 0，驾驶舱仍能出；重聚合走短 TTL 缓存
        try {
            result.setTotalMemberCount(cached("memberRegCount", 300_000L,
                    () -> memberProfileApi.getRegisteredUserCount()));
        } catch (Exception ignored) {
            result.setTotalMemberCount(0L);
        }
        result.setTodayNewMemberCount(memberDays.getOrDefault(dayKey(todayStart), 0L));

        try {
            result.setWaitShipCount(cached("waitShipCount", 60_000L,
                    () -> orderApi.countByOrderStatus(ORDER_STATUS_WAIT_SHIP)));
        } catch (Exception ignored) {
            result.setWaitShipCount(0L);
        }

        try {
            FinanceRevenueSummaryResult revenueSummary = financeRevenueService.pendingSnapshot();
            result.setPendingRevenueAmount(ObjectUtil.defaultIfNull(revenueSummary.getPendingAmount(), BigDecimal.ZERO));
            result.setPendingRevenueCount(ObjectUtil.defaultIfNull(revenueSummary.getPendingCount(), 0L));
        } catch (Exception ignored) {
            result.setPendingRevenueAmount(BigDecimal.ZERO);
            result.setPendingRevenueCount(0L);
        }

        try {
            result.setRepurchaseRate(cached("repurchaseRateMonth", 300_000L,
                    () -> ObjectUtil.defaultIfNull(orderApi.avgRepurchaseRate("month"), BigDecimal.ZERO)));
        } catch (Exception ignored) {
            result.setRepurchaseRate(BigDecimal.ZERO);
        }

        fillBusinessIncome(result);

        try {
            // 财务驾驶舱 summary 会扫已入账分润和余额流水，驾驶舱首页只需要待审提现笔数和金额。
            FinanceUserCashSummaryResult cashSummary = financeUserCashService.summary();
            result.setPendingCashCount(ObjectUtil.defaultIfNull(cashSummary.getPendingCount(), 0L));
            result.setPendingCashAmount(ObjectUtil.defaultIfNull(cashSummary.getPendingAmount(), BigDecimal.ZERO));
            result.setPools(Collections.emptyList());
            result.setAlerts(Collections.emptyList());
        } catch (Exception ignored) {
            result.setPendingCashCount(0L);
            result.setPendingCashAmount(BigDecimal.ZERO);
            result.setAlerts(Collections.emptyList());
        }

        result.setTrend(buildTrend(param.getRange(), now, orderDays, memberDays));
        result.setTodos(buildTodos(result));
        result.setRoleRevenues(buildRoleRevenues(monthStart, monthEnd));
        result.setRecentOrders(loadRecentOrders());
        return result;
    }

    /** 30d=30 天，month=当月天数，其余按近 7 天。 */
    private int resolveTrendDays(String range) {
        if ("30d".equalsIgnoreCase(range)) {
            return 30;
        }
        if ("month".equalsIgnoreCase(range)) {
            return DateUtil.dayOfMonth(DateUtil.endOfMonth(new Date()));
        }
        return 7;
    }

    /** today 走小时点，其它走已经查好的日统计。 */
    private BizDashboardTrendResult buildTrend(String range, Date now, Map<String, DayStat> orderDays, Map<String, Long> memberDays) {
        if ("today".equalsIgnoreCase(range)) {
            return buildHourlyTrend(now);
        }
        return buildDailyTrend(resolveTrendDays(range), now, orderDays, memberDays);
    }

    /** 当天 24 小时一次查出订单和新会员。 */
    private BizDashboardTrendResult buildHourlyTrend(Date now) {
        Date dayStart = DateUtil.beginOfDay(now);
        Date dayEnd = DateUtil.endOfDay(now);
        Map<Integer, DayStat> orderHours = indexOrderHours(orderApi.listOrderStatsGrouped(dayStart, dayEnd, "hour"));
        Map<Integer, Long> memberHours = indexMemberHours(dayStart, dayEnd);
        BizDashboardTrendResult trend = new BizDashboardTrendResult();
        List<String> labels = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();
        List<Long> memberCounts = new ArrayList<>();
        List<BigDecimal> gmvAmounts = new ArrayList<>();
        List<Long> firstOrderCounts = new ArrayList<>();
        List<Long> repurchaseCounts = new ArrayList<>();
        List<Long> activeUserCounts = new ArrayList<>();
        for (int hour = 0; hour < 24; hour++) {
            DayStat stat = orderHours.getOrDefault(hour, DayStat.EMPTY);
            labels.add(String.format("%02d:00", hour));
            orderCounts.add(stat.orderCount);
            memberCounts.add(memberHours.getOrDefault(hour, 0L));
            gmvAmounts.add(stat.payAmount);
            firstOrderCounts.add(stat.firstCount);
            repurchaseCounts.add(stat.repurchaseCount);
            activeUserCounts.add(stat.activeUserCount);
        }
        trend.setLabels(labels);
        trend.setOrderCounts(orderCounts);
        trend.setMemberCounts(memberCounts);
        trend.setGmvAmounts(gmvAmounts);
        trend.setFirstOrderCounts(firstOrderCounts);
        trend.setRepurchaseCounts(repurchaseCounts);
        trend.setActiveUserCounts(activeUserCounts);
        return trend;
    }

    /** 从 now 往前推 days 天，每天一个点，数据来自一次按日汇总。 */
    private BizDashboardTrendResult buildDailyTrend(int days, Date now, Map<String, DayStat> orderDays, Map<String, Long> memberDays) {
        BizDashboardTrendResult trend = new BizDashboardTrendResult();
        List<String> labels = new ArrayList<>();
        List<Long> orderCounts = new ArrayList<>();
        List<Long> memberCounts = new ArrayList<>();
        List<BigDecimal> gmvAmounts = new ArrayList<>();
        List<Long> firstOrderCounts = new ArrayList<>();
        List<Long> repurchaseCounts = new ArrayList<>();
        List<Long> activeUserCounts = new ArrayList<>();
        for (int i = days - 1; i >= 0; i--) {
            Date day = DateUtil.beginOfDay(DateUtil.offsetDay(now, -i));
            DayStat stat = orderDays.getOrDefault(dayKey(day), DayStat.EMPTY);
            labels.add(DateUtil.format(day, "MM-dd"));
            orderCounts.add(stat.orderCount);
            memberCounts.add(memberDays.getOrDefault(dayKey(day), 0L));
            gmvAmounts.add(stat.payAmount);
            firstOrderCounts.add(stat.firstCount);
            repurchaseCounts.add(stat.repurchaseCount);
            activeUserCounts.add(stat.activeUserCount);
        }
        trend.setLabels(labels);
        trend.setOrderCounts(orderCounts);
        trend.setMemberCounts(memberCounts);
        trend.setGmvAmounts(gmvAmounts);
        trend.setFirstOrderCounts(firstOrderCounts);
        trend.setRepurchaseCounts(repurchaseCounts);
        trend.setActiveUserCounts(activeUserCounts);
        return trend;
    }

    /** 招商角色数 + 已收款合计，挂了填 0。 */
    private void fillBusinessIncome(BizDashboardSummaryResult result) {
        try {
            result.setBusinessRoleCount(bizRoleMapper.selectCount(new QueryWrapper<BizRole>()));
            QueryWrapper<BizRole> wrapper = new QueryWrapper<BizRole>().checkSqlInjection();
            wrapper.select("IFNULL(SUM(received_amount),0) AS totalReceived");
            List<Map<String, Object>> rows = bizRoleMapper.selectMaps(wrapper);
            Map<String, Object> row = rows == null || rows.isEmpty() ? null : rows.get(0);
            result.setBusinessIncomeAmount(toBigDecimal(row != null ? row.get("totalReceived") : null));
        } catch (Exception ignored) {
            result.setBusinessRoleCount(0L);
            result.setBusinessIncomeAmount(BigDecimal.ZERO);
        }
    }

    /** 待办条固定顺序：发货/提现/分润/招商/配送/采购/退桶/风控。 */
    private List<BizDashboardTodoItemResult> buildTodos(BizDashboardSummaryResult summary) {
        List<BizDashboardTodoItemResult> todos = new ArrayList<>();
        todos.add(todo("待发货订单", summary.getWaitShipCount(), "high", "/order/manage", "quickTab=WAIT_SHIP"));
        todos.add(todo("待审核提现", summary.getPendingCashCount(), "high", "/finance/cash", null));
        todos.add(todo("待入账分润", summary.getPendingRevenueCount(), "warn", "/finance/revenue", null));

        long investmentPending = safeCount(() -> bizRoleMapper.selectCount(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getStatus, "pending")));
        todos.add(todo("招商待审核", investmentPending, "warn", "/biz/investment/role", "status=pending"));

        long deliveryAbnormal = safeCount(() -> orderApi.countAbnormalDelivery("month"));
        todos.add(todo("配送异常单", deliveryAbnormal, "warn", "/operations/orderAnalysis", null));

        long purchasePending = safeCount(() -> {
            LogisticsPurchaseOrderStatsResult purchaseStats = logisticsPurchaseOrderService.stats();
            return ObjectUtil.defaultIfNull(purchaseStats.getPendingCount(), 0L)
                    + ObjectUtil.defaultIfNull(purchaseStats.getPlantPendingCount(), 0L);
        });
        todos.add(todo("采购待入库", purchasePending, "info", "/logistics/purchaseOrder", null));

        long depositReturnPending = safeCount(() -> memberCheckoutApi.countPendingDepositReturns());
        todos.add(todo("退桶待审核", depositReturnPending, "info", "/member/depositReturn", null));

        long riskCount = summary.getAlerts() != null ? summary.getAlerts().size() : 0L;
        todos.add(todo("财务风控预警", riskCount, "high", "/finance/risk", null));
        return todos;
    }

    /** 下游计数失败当 0，不把待办整组打挂。 */
    private long safeCount(LongSupplier supplier) {
        try {
            return ObjectUtil.defaultIfNull(supplier.getAsLong(), 0L);
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private BizDashboardTodoItemResult todo(String label, Long count, String level, String path, String query) {
        BizDashboardTodoItemResult item = new BizDashboardTodoItemResult();
        item.setLabel(label);
        item.setCount(ObjectUtil.defaultIfNull(count, 0L));
        item.setLevel(level);
        item.setPath(path);
        item.setQuery(query);
        return item;
    }

    /** 本月分润按角色码归并成业务线，金额取前 6。 */
    private List<BizDashboardRoleRevenueItemResult> buildRoleRevenues(Date monthStart, Date monthEnd) {
        List<Map<String, Object>> rows = orderApi.sumAllocAmountGroupByRoleCode(monthStart, monthEnd);
        if (ObjectUtil.isEmpty(rows)) {
            return Collections.emptyList();
        }

        Map<String, BigDecimal> grouped = new LinkedHashMap<>();
        for (Map<String, Object> row : rows) {
            String roleCode = String.valueOf(row.get("roleCode"));
            BigDecimal amount = toBigDecimal(row.get("totalAmount"));
            String groupName = resolveRoleGroupName(roleCode);
            grouped.merge(groupName, amount, BigDecimal::add);
        }

        return grouped.entrySet().stream()
                .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
                .limit(6)
                .map(entry -> {
                    BizDashboardRoleRevenueItemResult item = new BizDashboardRoleRevenueItemResult();
                    item.setName(entry.getKey());
                    item.setAmount(entry.getValue());
                    return item;
                })
                .collect(Collectors.toList());
    }

    /** 细角色码归并成驾驶舱展示名，对不上的走枚举原文。 */
    private String resolveRoleGroupName(String roleCode) {
        if (StrUtil.isBlank(roleCode)) {
            return "其他";
        }
        return switch (roleCode) {
            case "PROVINCE_AGENT" -> "省代理";
            case "CITY_AGENT" -> "市代理";
            case "DISTRICT_AGENT" -> "区县代理";
            case "DIRECT_REFERRER", "DIRECT_ALLIANCE", "REFERRER_FIXED" -> "盟主";
            case "DIRECT_SERVICE_PROVIDER", "BIND_SERVICE_PROVIDER", "PARENT_SERVICE_PROVIDER" -> "服务商";
            case "INVESTMENT_CENTER" -> "股东/联创";
            default -> ProductAllocRoleEnum.getLabel(roleCode);
        };
    }

    /** 最近 5 单，状态文案按支付状态优先。 */
    private List<BizDashboardRecentOrderItemResult> loadRecentOrders() {
        List<ShopOrder> orders = orderApi.listRecentOrders(5);
        if (ObjectUtil.isEmpty(orders)) {
            return Collections.emptyList();
        }
        return orders.stream().map(order -> {
            BizDashboardRecentOrderItemResult item = BeanUtil.copyProperties(order, BizDashboardRecentOrderItemResult.class);
            item.setOrderStatusLabel(resolveOrderStatusLabel(order.getOrderStatus(), order.getPayStatus()));
            return item;
        }).collect(Collectors.toList());
    }

    /** 待付款/已退款看 payStatus，其余看 orderStatus。 */
    private String resolveOrderStatusLabel(String orderStatus, String payStatus) {
        if ("10".equals(payStatus)) {
            return "待付款";
        }
        if ("30".equals(payStatus)) {
            return "已退款";
        }
        return switch (ObjectUtil.defaultIfNull(orderStatus, "")) {
            case "10" -> "待付款";
            case "20" -> "待发货";
            case "30" -> "待收货";
            case "40" -> "已完成";
            case "50" -> "已取消";
            default -> orderStatus;
        };
    }

    private Date trendWindowStart(String range, Date now) {
        if ("today".equalsIgnoreCase(range)) {
            return DateUtil.beginOfDay(now);
        }
        return DateUtil.beginOfDay(DateUtil.offsetDay(now, -(resolveTrendDays(range) - 1)));
    }

    private Date earliest(Date first, Date second, Date third) {
        Date earliest = first;
        if (second.before(earliest)) {
            earliest = second;
        }
        if (third.before(earliest)) {
            earliest = third;
        }
        return earliest;
    }

    private String dayKey(Date date) {
        return DateUtil.format(date, "yyyy-MM-dd");
    }

    private Map<String, DayStat> indexOrderDays(List<Map<String, Object>> rows) {
        Map<String, DayStat> indexed = new HashMap<>();
        if (rows == null) {
            return indexed;
        }
        for (Map<String, Object> row : rows) {
            String key = dayKeyFromDb(rowValue(row, "statKey"));
            if (key != null) {
                indexed.put(key, toDayStat(row));
            }
        }
        return indexed;
    }

    private Map<Integer, DayStat> indexOrderHours(List<Map<String, Object>> rows) {
        Map<Integer, DayStat> indexed = new HashMap<>();
        if (rows == null) {
            return indexed;
        }
        for (Map<String, Object> row : rows) {
            indexed.put(hourKeyFromDb(rowValue(row, "statKey")), toDayStat(row));
        }
        return indexed;
    }

    private DayStat toDayStat(Map<String, Object> row) {
        DayStat stat = new DayStat();
        stat.orderCount = toLong(rowValue(row, "orderCount"));
        stat.payAmount = toBigDecimal(rowValue(row, "payAmount"));
        stat.firstCount = toLong(rowValue(row, "firstCount"));
        stat.repurchaseCount = toLong(rowValue(row, "repurchaseCount"));
        stat.activeUserCount = toLong(rowValue(row, "activeUserCount"));
        return stat;
    }

    private DayStat sumOrderDays(Map<String, DayStat> orderDays, Date start, Date end) {
        DayStat total = new DayStat();
        for (Date cursor = DateUtil.beginOfDay(start); !cursor.after(end); cursor = DateUtil.offsetDay(cursor, 1)) {
            DayStat stat = orderDays.getOrDefault(dayKey(cursor), DayStat.EMPTY);
            total.orderCount += stat.orderCount;
            total.payAmount = total.payAmount.add(stat.payAmount);
        }
        return total;
    }

    /** 驾驶舱轻量 TTL 缓存：key -> [过期时间戳, value]。只缓存可短陈旧化的统计/聚合数据，避免每次进驾驶舱串行打满跨服务聚合。 */
    private static final java.util.concurrent.ConcurrentHashMap<String, Object[]> DASH_CACHE =
            new java.util.concurrent.ConcurrentHashMap<>();

    @SuppressWarnings("unchecked")
    private <T> T cached(String key, long ttlMillis, java.util.function.Supplier<T> loader) {
        long now = System.currentTimeMillis();
        Object[] hit = DASH_CACHE.get(key);
        if (hit != null && (long) hit[0] > now) {
            return (T) hit[1];
        }
        T value = loader.get();
        if (value != null) {
            DASH_CACHE.put(key, new Object[]{now + ttlMillis, value});
        }
        return value;
    }

    private Map<String, Long> indexMemberDays(Date start, Date end) {
        try {
            QueryWrapper<MemberClientUser> wrapper = new QueryWrapper<>();
            wrapper.select("DATE(CREATE_TIME) AS statKey", "COUNT(*) AS memberCount");
            wrapper.ge("CREATE_TIME", start).le("CREATE_TIME", end);
            wrapper.groupBy("DATE(CREATE_TIME)");
            return indexMemberCounts(memberClientUserMapper.selectMaps(wrapper));
        } catch (Exception ignored) {
            return Collections.emptyMap();
        }
    }

    private Map<Integer, Long> indexMemberHours(Date start, Date end) {
        try {
            QueryWrapper<MemberClientUser> wrapper = new QueryWrapper<>();
            wrapper.select("HOUR(CREATE_TIME) AS statKey", "COUNT(*) AS memberCount");
            wrapper.ge("CREATE_TIME", start).le("CREATE_TIME", end);
            wrapper.groupBy("HOUR(CREATE_TIME)");
            Map<Integer, Long> indexed = new HashMap<>();
            List<Map<String, Object>> rows = memberClientUserMapper.selectMaps(wrapper);
            if (rows == null) {
                return indexed;
            }
            for (Map<String, Object> row : rows) {
                indexed.put(hourKeyFromDb(rowValue(row, "statKey")), toLong(rowValue(row, "memberCount")));
            }
            return indexed;
        } catch (Exception ignored) {
            return Collections.emptyMap();
        }
    }

    private Map<String, Long> indexMemberCounts(List<Map<String, Object>> rows) {
        Map<String, Long> indexed = new HashMap<>();
        if (rows == null) {
            return indexed;
        }
        for (Map<String, Object> row : rows) {
            String key = dayKeyFromDb(rowValue(row, "statKey"));
            if (key != null) {
                indexed.put(key, toLong(rowValue(row, "memberCount")));
            }
        }
        return indexed;
    }

    private Object rowValue(Map<String, Object> row, String key) {
        if (row == null || key == null) {
            return null;
        }
        if (row.containsKey(key)) {
            return row.get(key);
        }
        for (Map.Entry<String, Object> entry : row.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(key)) {
                return entry.getValue();
            }
        }
        return null;
    }

    private String dayKeyFromDb(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Date date) {
            return DateUtil.format(date, "yyyy-MM-dd");
        }
        String text = String.valueOf(value);
        return text.length() >= 10 ? text.substring(0, 10) : text;
    }

    private int hourKeyFromDb(Object value) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        return Integer.parseInt(String.valueOf(value));
    }

    private long toLong(Object value) {
        if (value == null) {
            return 0L;
        }
        if (value instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(value));
    }

    private static final class DayStat {
        private static final DayStat EMPTY = new DayStat();
        private long orderCount;
        private BigDecimal payAmount = BigDecimal.ZERO;
        private long firstCount;
        private long repurchaseCount;
        private long activeUserCount;
    }

    /** 昨日为 0 时涨跌幅按 0，避免除零。 */
    private BigDecimal calcChangePercent(BigDecimal current, BigDecimal previous) {
        BigDecimal cur = ObjectUtil.defaultIfNull(current, BigDecimal.ZERO);
        BigDecimal prev = ObjectUtil.defaultIfNull(previous, BigDecimal.ZERO);
        if (prev.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return cur.subtract(prev).multiply(new BigDecimal("100")).divide(prev, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal bigDecimal) {
            return bigDecimal;
        }
        return new BigDecimal(String.valueOf(value));
    }
}
