/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.finance.modular.dashboard.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import vip.ql.finance.modular.cash.entity.FinanceUserCash;
import vip.ql.finance.modular.cash.enums.FinanceCashApplyStatusEnum;
import vip.ql.finance.modular.cash.enums.FinanceCashPayStatusEnum;
import vip.ql.finance.modular.cash.result.FinanceUserCashSummaryResult;
import vip.ql.finance.modular.cash.service.FinanceUserCashService;
import vip.ql.finance.modular.commissionadjust.mapper.FinanceCommissionAdjustMapper;
import vip.ql.finance.modular.currency.entity.FinanceUserCurrencyAccount;
import vip.ql.finance.modular.currency.service.FinanceCurrencyAccountService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConfigService;
import vip.ql.finance.modular.currency.service.FinanceCurrencyConvertService;
import vip.ql.finance.modular.dashboard.param.FinanceFundDrillQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceFundPoolIeQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseDetailParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpensePayMethodQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceIncomeExpenseQueryParam;
import vip.ql.finance.modular.dashboard.param.FinanceRedPacketOrderPageParam;
import vip.ql.finance.modular.dashboard.result.*;
import vip.ql.finance.modular.dashboard.service.FinanceDashboardService;
import vip.ql.finance.modular.dashboard.service.support.FinanceDashboardPointsCostSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceDashboardTrendSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceFundPoolDayStatSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceFundPoolIeSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceRedPacketAccountSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceOrderIncomeSplitSupport;
import vip.ql.finance.modular.dashboard.service.support.FinancePayMethodCashSupport;
import vip.ql.finance.modular.dashboard.service.support.FinanceWalletIeSupport;
import vip.ql.finance.modular.fundpoolday.entity.FinanceFundPoolDayStat;
import vip.ql.finance.modular.fundpoolday.service.FinanceFundPoolDayStatService;
import vip.ql.common.degrade.QlDegradeProperties;
import vip.ql.finance.modular.dashboard.support.FinanceDashboardSnapshotSupport;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleFlow;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleFlowService;
import vip.ql.finance.modular.stats.service.FinanceStatsService;
import vip.ql.finance.modular.debt.entity.FinanceDebt;
import vip.ql.finance.modular.debt.enums.FinanceDebtStatusEnum;
import vip.ql.finance.modular.debt.service.FinanceDebtService;
import vip.ql.finance.modular.risk.entity.FinanceRiskAlert;
import vip.ql.finance.modular.risk.enums.FinanceRiskAlertStatusEnum;
import vip.ql.finance.modular.risk.service.FinanceRiskAlertService;
import vip.ql.finance.modular.recharge.entity.FinanceRechargeOrder;
import vip.ql.finance.modular.recharge.service.FinanceRechargeOrderService;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDay;
import vip.ql.finance.modular.recon.entity.FinanceReconciliationDiff;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDayService;
import vip.ql.finance.modular.recon.service.FinanceReconciliationDiffService;
import vip.ql.finance.modular.revenue.result.FinanceRevenueSummaryResult;
import vip.ql.finance.modular.revenue.service.FinanceRevenueService;
import vip.ql.finance.modular.roleaccount.entity.FinanceRoleAccount;
import vip.ql.finance.modular.roleaccount.service.FinanceRoleAccountService;
import vip.ql.member.api.MemberProfileApi;
import vip.ql.member.api.MemberWalletApi;
import vip.ql.member.api.param.MemberBalanceLogQueryParam;
import vip.ql.member.api.param.MemberWalletFlowQueryParam;
import vip.ql.member.api.result.MemberAmountCountResult;
import vip.ql.member.api.result.MemberBalanceLogView;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.api.result.MemberLogTableStats;
import vip.ql.member.api.result.MemberMonthAmountResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.balance.mapper.MemberBalanceTransferMapper;
import vip.ql.member.modular.blacklist.entity.MemberUserBlacklist;
import vip.ql.member.modular.blacklist.mapper.MemberUserBlacklistMapper;
import vip.ql.member.modular.subsidy.enums.MemberSubsidySceneEnum;
import vip.ql.member.modular.user.entity.MemberClientUser;
import vip.ql.member.modular.user.entity.MemberUserExt;
import vip.ql.member.modular.user.enums.MemberBalanceSceneEnum;
import vip.ql.member.modular.user.enums.MemberIdentityTagEnum;
import vip.ql.member.modular.user.mapper.MemberClientUserMapper;
import vip.ql.member.modular.user.mapper.MemberUserExtMapper;
import vip.ql.signin.api.SignInApi;
import vip.ql.signin.api.param.SignInPackageQueryParam;
import vip.ql.signin.api.result.SignInPoolAggResult;
import vip.ql.signin.api.result.SignInReceivedAccountStat;
import vip.ql.signin.api.result.SignInReceivedUserStat;
import vip.ql.signin.modular.packagesign.entity.MemberFirstOrderSign;
import vip.ql.biz.modular.investment.entity.BizEarningRecord;
import vip.ql.biz.modular.investment.entity.BizRole;
import vip.ql.biz.modular.investment.mapper.BizEarningRecordMapper;
import vip.ql.biz.modular.investment.mapper.BizRoleMapper;
import vip.ql.finance.modular.roleaccount.enums.FinanceRoleFlowSceneEnum;
import vip.ql.finance.modular.settled.entity.FinanceOrderSettled;
import vip.ql.finance.modular.settled.service.FinanceOrderSettledService;
import vip.ql.order.api.OrderApi;
import vip.ql.order.modular.refund.entity.ShopOrderRefund;
import vip.ql.order.modular.refund.mapper.ShopOrderRefundMapper;
import vip.ql.order.modular.business.entity.ShopOrderAllocDetail;
import vip.ql.order.modular.business.enums.ProductAllocRoleEnum;
import vip.ql.order.modular.manage.entity.ShopOrder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * 财务驾驶舱服务实现
 *
 * @author lyq
 */
@Slf4j
@Service
public class FinanceDashboardServiceImpl implements FinanceDashboardService {

    private static final String PAY_STATUS_PAID = "20";
    private static final String STATS_SUMMARY = "DASHBOARD_SUMMARY";
    private static final String STATS_TREND = "DASHBOARD_TREND";
    private static final String STATS_RECONCILIATION = "RECONCILIATION_SUMMARY";
    private static final String STATS_REPORT_LIST = "REPORT_LIST";
    private static final String STATS_RED_PACKET = "RED_PACKET_SUMMARY";
    private static final String STATS_RISK = "RISK_SUMMARY";

    @Resource
    private MemberUserExtMapper memberUserExtMapper;
    @Resource
    private OrderApi orderApi;
    @Resource
    private FinanceCurrencyAccountService financeCurrencyAccountService;
    @Resource
    private FinanceUserCashService financeUserCashService;
    @Resource
    private FinanceRevenueService financeRevenueService;
    @Resource
    private FinanceRechargeOrderService financeRechargeOrderService;
    @Resource
    private MemberWalletApi memberWalletApi;
    @Resource
    private MemberBalanceTransferMapper memberBalanceTransferMapper;
    @Resource
    private MemberUserBlacklistMapper memberUserBlacklistMapper;
    @Resource
    private MemberClientUserMapper memberClientUserMapper;
    @Resource
    private MemberProfileApi memberProfileApi;
    @Resource
    private FinanceDebtService financeDebtService;
    @Resource
    private SignInApi signInApi;
    @Resource
    private FinanceRoleAccountService financeRoleAccountService;
    @Resource
    private FinanceRoleFlowService financeRoleFlowService;
    @Resource
    private FinanceCommissionAdjustMapper financeCommissionAdjustMapper;
    @Resource
    private FinanceRiskAlertService financeRiskAlertService;
    @Resource
    private FinanceReconciliationDayService financeReconciliationDayService;
    @Resource
    private FinanceReconciliationDiffService financeReconciliationDiffService;
    @Resource
    private QlDegradeProperties degradeProperties;
    @Resource
    private FinanceDashboardSnapshotSupport financeDashboardSnapshotSupport;
    @Resource
    private FinanceStatsService financeStatsService;
    @Resource
    private BizRoleMapper bizRoleMapper;
    @Resource
    private BizEarningRecordMapper bizEarningRecordMapper;
    @Resource
    private ShopOrderRefundMapper shopOrderRefundMapper;
    @Resource
    private FinanceOrderSettledService financeOrderSettledService;
    @Resource
    private FinanceCurrencyConvertService financeCurrencyConvertService;
    @Resource
    private FinanceCurrencyConfigService financeCurrencyConfigService;
    @Lazy
    @Resource
    private FinanceFundPoolDayStatService financeFundPoolDayStatService;

    @Override
    public FinanceDashboardSummaryResult summary() {
        if (degradeProperties.isDashboardPreferSnapshot()) {
            FinanceDashboardSummaryResult cached = financeDashboardSnapshotSupport.readSummaryCacheOrStale();
            if (cached != null) {
                return cached;
            }
        }
        try {
            FinanceDashboardSummaryResult live = cachedResult(STATS_SUMMARY, 300, FinanceDashboardSummaryResult.class,
                    this::summaryLive, "财务驾驶舱汇总");
            financeDashboardSnapshotSupport.writeSummarySnapshot(live);
            return live;
        } catch (Exception ex) {
            FinanceDashboardSummaryResult cached = financeDashboardSnapshotSupport.readSummaryCacheOrStale();
            if (cached != null) {
                return cached;
            }
            throw ex;
        }
    }

    @Override
    public FinanceDashboardSummaryResult summaryLive() {
        FinanceUserCashSummaryResult cashSummary = safeValue("提现汇总", FinanceUserCashSummaryResult::new,
                () -> financeUserCashService.summary());
        // 驾驶舱只要待入账金额，走聚合快照，避免完整收益汇总拉 30 万+ PENDING 明细。
        FinanceRevenueSummaryResult revenueSummary = safeValue("待入账汇总", FinanceRevenueSummaryResult::new,
                () -> financeRevenueService.pendingSnapshot());

        BigDecimal balancePool = safeDecimal("余额池", () -> sumField(MemberUserExt.class, "balance"));
        BigDecimal pendingPool = safeDecimal("待入账池", () -> sumAlloc("PENDING"));
        BigDecimal commissionPool = safeDecimal("佣金池", () -> sumRoleAccountField("balance"));
        BigDecimal frozenPool = safeDecimal("冻结池", () -> sumRoleAccountField("frozen_balance"));
        BigDecimal redPacketPool = sumActiveRedPacketRemain();
        BigDecimal debtPool = safeDecimal("欠款池", () -> financeDebtService.sumUnpaid());
        BigDecimal rechargePaid = safeDecimal("充值收入", this::sumRechargePaid);
        BigDecimal serviceFeeIncome = safeDecimal("提现手续费", this::sumCashServiceFee);
        // 全表 SUM 约 700 万行，易拖垮连接；失败时平台留存该项降级为 0。
        BigDecimal transferFeeIncome = safeDecimal("转账手续费",
                () -> ObjectUtil.defaultIfNull(memberBalanceTransferMapper.sumSuccessServiceFee(), BigDecimal.ZERO));
        BigDecimal commissionBalanceClawback = safeDecimal("扣佣余额",
                () -> ObjectUtil.defaultIfNull(financeCommissionAdjustMapper.sumBalanceAmount(), BigDecimal.ZERO));
        BigDecimal platformPool = rechargePaid.add(serviceFeeIncome).add(transferFeeIncome).add(commissionBalanceClawback);
        BigDecimal redPacketMonth = safeDecimal("本月红包", () -> sumRewardAmount(monthStart(), monthEnd()));
        long redPacketMonthCount = safeLong("本月红包笔数", () -> countReward(monthStart(), monthEnd()));

        List<FinancePoolItemResult> pools = new ArrayList<>();
        pools.add(pool("balance", "余额池", balancePool, "#34d399", "/finance/fundDrill?poolType=balance"));
        pools.add(pool("pending", "待入账池", pendingPool, "#60a5fa", "/finance/fundDrill?poolType=pending"));
        pools.add(pool("commission", "佣金池", commissionPool, "#fbbf24", "/finance/fundDrill?poolType=commission"));
        pools.add(pool("frozen", "冻结池", frozenPool, "#fb923c", "/finance/fundDrill?poolType=frozen"));
        pools.add(pool("redpacket", "红包池", redPacketPool, "#fb7185", "/finance/fundDrill?poolType=redpacket"));
        pools.add(pool("debt", "欠款池", debtPool, "#f87171", "/finance/fundDrill?poolType=debt"));

        FinancePoolItemResult platform = pool("platform", "平台留存池", platformPool, "#a78bfa", "/finance/fundDrill?poolType=platform");
        List<FinancePlatformPoolChildResult> children = new ArrayList<>();
        if (platformPool.compareTo(BigDecimal.ZERO) > 0) {
            children.add(child("平台收入",
                    serviceFeeIncome.add(transferFeeIncome).add(commissionBalanceClawback), platformPool));
            children.add(child("待分配资金", rechargePaid, platformPool));
        }
        platform.setChildren(children);
        pools.add(platform);

        BigDecimal totalFund = pools.stream()
                .map(FinancePoolItemResult::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        FinanceDashboardSummaryResult result = new FinanceDashboardSummaryResult();
        result.setPools(pools);
        result.setTotalFund(totalFund);
        result.setPendingCashCount(ObjectUtil.defaultIfNull(cashSummary.getPendingCount(), 0L));
        result.setPendingCashAmount(ObjectUtil.defaultIfNull(cashSummary.getPendingAmount(), BigDecimal.ZERO));
        result.setMonthWithdrawAmount(ObjectUtil.defaultIfNull(cashSummary.getMonthAmount(), BigDecimal.ZERO));
        result.setRedPacketMonthAmount(redPacketMonth);
        result.setRedPacketMonthCount(redPacketMonthCount);
        result.setPendingRevenueAmount(ObjectUtil.defaultIfNull(revenueSummary.getPendingAmount(), BigDecimal.ZERO));
        result.setWithdrawRate(calcWithdrawRate(cashSummary.getMonthAmount(), balancePool));
        result.setMonthGrowthRate(safeDecimal("月增长率", this::calcMonthGrowthRate));
        result.setAlerts(safeValue("告警", List::of, () -> buildAlerts(cashSummary)));
        return result;
    }

    @Override
    public FinanceFundDrillResult fundDrill(String poolType) {
        String key = StrUtil.blankToDefault(poolType, "").trim().toLowerCase(Locale.ROOT);
        FinanceFundDrillResult result = new FinanceFundDrillResult();
        result.setPoolKey(key);
        switch (key) {
            case "commission" -> {
                result.setPoolName("佣金池");
                result.setColor("#fbbf24");
                result.setRoles(groupRoleAccount("balance", "/finance/roleAccount"));
            }
            case "frozen" -> {
                result.setPoolName("冻结池");
                result.setColor("#fb923c");
                result.setRoles(groupRoleAccount("frozenBalance", "/finance/roleAccount"));
            }
            case "pending" -> {
                result.setPoolName("待入账池");
                result.setColor("#60a5fa");
                result.setRoles(groupPendingByRole());
            }
            case "balance" -> {
                result.setPoolName("余额池");
                result.setColor("#34d399");
                result.setRoles(groupBalanceByIdentity());
            }
            case "debt" -> {
                result.setPoolName("欠款池");
                result.setColor("#f87171");
                result.setRoles(groupDebtByIdentity());
            }
            case "platform" -> {
                result.setPoolName("平台留存池");
                result.setColor("#a78bfa");
                result.setRoles(groupPlatformChildren());
            }
            case "redpacket" -> {
                result.setPoolName("红包池");
                result.setColor("#fb7185");
                result.setRoles(groupRedPacket());
            }
            default -> throw new CommonException("不支持的资金池类型：{}", poolType);
        }
        BigDecimal total = result.getRoles().stream()
                .map(FinanceFundDrillRoleResult::getAmount)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setTotal(total);
        return result;
    }

    @Override
    public List<FinanceFundDrillUserResult> fundDrillUsers(FinanceFundDrillQueryParam param) {
        if (param == null || StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        // 欠款池可以不带角色，直接列出全部欠款用户
        if (!"debt".equals(pool) && StrUtil.isBlank(param.getRoleCode())) {
            throw new CommonException("poolType与roleCode不能为空");
        }
        String roleCode = StrUtil.blankToDefault(param.getRoleCode(), "").trim();
        String keyword = StrUtil.trim(param.getKeyword());
        if (StrUtil.isNotBlank(keyword)) {
            String resolved = memberProfileApi.resolveForFilter(keyword);
            keyword = StrUtil.isBlank(resolved) ? "__NO_MATCH__" : resolved;
        }
        Date start = StrUtil.isNotBlank(param.getDateStart()) ? DateUtil.beginOfDay(DateUtil.parseDate(param.getDateStart())) : null;
        Date end = StrUtil.isNotBlank(param.getDateEnd()) ? DateUtil.endOfDay(DateUtil.parseDate(param.getDateEnd())) : null;
        List<FinanceFundDrillUserResult> users = switch (pool) {
            case "commission" -> usersFromRoleAccount(roleCode, false, keyword, start, end);
            case "frozen" -> usersFromRoleAccount(roleCode, true, keyword, start, end);
            case "pending" -> usersFromPending(roleCode, keyword, start, end);
            case "balance" -> usersFromBalance(roleCode, keyword, start, end);
            case "debt" -> usersFromDebt(roleCode, keyword, start, end);
            case "redpacket" -> usersFromRedPacket(roleCode, keyword, start, end);
            case "platform" -> usersFromPlatform(roleCode, keyword);
            default -> throw new CommonException("不支持的资金池类型：{}", param.getPoolType());
        };
        fillUserNickNames(users);
        fillWithdrawn(users, start, end);
        users.sort((a, b) -> ObjectUtil.defaultIfNull(b.getAmount(), BigDecimal.ZERO)
                .compareTo(ObjectUtil.defaultIfNull(a.getAmount(), BigDecimal.ZERO)));
        return users;
    }

    @Override
    public List<FinanceFundDrillOrderResult> fundDrillOrders(FinanceFundDrillQueryParam param) {
        if (param == null || StrUtil.isBlank(param.getPoolType()) || param.getUserId() == null) {
            throw new CommonException("poolType与userId不能为空");
        }
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        Long userId = memberProfileApi.resolveForFilterLong(param.getUserId());
        if (userId == null) {
            return Collections.emptyList();
        }
        Date start = StrUtil.isNotBlank(param.getDateStart()) ? DateUtil.beginOfDay(DateUtil.parseDate(param.getDateStart())) : null;
        Date end = StrUtil.isNotBlank(param.getDateEnd()) ? DateUtil.endOfDay(DateUtil.parseDate(param.getDateEnd())) : null;
        String bizType = StrUtil.trim(param.getBizType());
        List<FinanceFundDrillOrderResult> orders = switch (pool) {
            case "commission", "frozen" -> ordersFromRoleFlow(userId, start, end);
            case "pending" -> ordersFromPending(userId, param.getRoleCode(), start, end);
            case "balance" -> ordersFromBalanceLog(userId, start, end, pool);
            case "redpacket" -> ordersFromRedPacket(userId, param.getRoleCode(), start, end);
            case "debt" -> ordersFromDebt(userId, start, end);
            case "platform" -> ordersFromPlatform(userId, param.getRoleCode(), start, end);
            default -> throw new CommonException("不支持的资金池类型：{}", param.getPoolType());
        };
        if (StrUtil.isNotBlank(bizType)) {
            orders = orders.stream().filter(o -> bizType.equals(o.getType())).collect(Collectors.toList());
        }
        orders.sort((a, b) -> {
            Date ta = a.getBizTime();
            Date tb = b.getBizTime();
            if (ta == null && tb == null) return 0;
            if (ta == null) return 1;
            if (tb == null) return -1;
            return tb.compareTo(ta);
        });
        return orders;
    }

    @Override
    public FinanceTrendResult trend() {
        // 趋势聚合很重：优先读 Redis / 统计表，避免请求路径扫库
        FinanceTrendResult cached = financeDashboardSnapshotSupport.readTrendCacheOrStale();
        if (cached != null) {
            return cached;
        }
        try {
            FinanceTrendResult live = cachedResult(STATS_TREND, 900, FinanceTrendResult.class,
                    this::trendLive, "近十二个月资金趋势");
            financeDashboardSnapshotSupport.writeTrendSnapshot(live);
            return live;
        } catch (Exception ex) {
            cached = financeDashboardSnapshotSupport.readTrendCacheOrStale();
            if (cached != null) {
                return cached;
            }
            throw ex;
        }
    }

    @Override
    public FinanceTrendResult trendLive() {
        Date now = new Date();
        Date start = FinanceDashboardTrendSupport.rangeStart(now);
        Date end = FinanceDashboardTrendSupport.rangeEnd(now);
        Map<String, BigDecimal> fundByYm = new HashMap<>();
        for (MemberMonthAmountResult row : memberWalletApi.sumPositiveBalanceLogByMonth(start.getTime(), end.getTime())) {
            if (row != null && StrUtil.isNotBlank(row.getYm())) {
                fundByYm.put(row.getYm(), ObjectUtil.defaultIfNull(row.getTotal(), BigDecimal.ZERO));
            }
        }
        Map<String, BigDecimal> withdrawByYm = FinanceDashboardTrendSupport.toYmMap(
                sumCashApprovedByMonth(start, end));
        for (int i = FinanceDashboardTrendSupport.MONTHS - 1; i >= 0; i--) {
            Date month = DateUtil.offsetMonth(now, -i);
            String ym = DateUtil.format(month, "yyyy-MM");
            fundByYm.merge(ym, sumAllocBetween(DateUtil.beginOfMonth(month), DateUtil.endOfMonth(month)),
                    BigDecimal::add);
        }
        return FinanceDashboardTrendSupport.assemble(now, fundByYm, withdrawByYm);
    }

    @Override
    public FinanceIncomeExpenseSummaryResult incomeExpenseSummary(FinanceIncomeExpenseQueryParam queryParam) {
        Date[] range = resolveRange(queryParam);
        String statKey = "INCOME_EXPENSE:V3:" + DateUtil.format(range[0], "yyyyMMdd")
                + ":" + DateUtil.format(range[1], "yyyyMMdd");
        return cachedResult(statKey, 300, FinanceIncomeExpenseSummaryResult.class,
                () -> incomeExpenseSummaryLive(range), "财务收支汇总");
    }

    private MemberWalletFlowQueryParam walletFlowQuery(Date[] range) {
        MemberWalletFlowQueryParam param = new MemberWalletFlowQueryParam();
        param.setStart(range[0]);
        param.setEnd(range[1]);
        return param;
    }

    private List<MemberWalletFlowAggregateView> aggregateWallet(Date[] range) {
        List<MemberWalletFlowAggregateView> rows = memberWalletApi.aggregateWalletFlows(walletFlowQuery(range));
        return rows == null ? List.of() : rows;
    }

    private List<MemberWalletFlowView> listWallet(Date[] range) {
        List<MemberWalletFlowView> rows = memberWalletApi.listWalletFlows(walletFlowQuery(range));
        return rows == null ? List.of() : rows;
    }

    @Override
    public Page<FinanceIncomeExpenseDetailResult> incomeExpenseDetail(FinanceIncomeExpenseDetailParam param) {
        String direction = StrUtil.blankToDefault(param != null ? param.getDirection() : null, "income")
                .trim().toLowerCase(Locale.ROOT);
        long current = param != null && param.getCurrent() != null && param.getCurrent() > 0 ? param.getCurrent() : 1L;
        long size = param != null && param.getSize() != null && param.getSize() > 0
                ? Math.min(param.getSize(), 5000L) : 20L;
        Date[] range = resolveRange(param);
        List<FinanceIncomeExpenseDetailResult> all = "expense".equals(direction)
                ? expenseDetails(range) : incomeDetails(range);
        String typeFilter = StrUtil.trim(param != null ? param.getType() : null);
        if (StrUtil.isNotBlank(typeFilter)) {
            all = all.stream().filter(row -> typeFilter.equals(row.getType())).collect(Collectors.toList());
        }
        if (param != null && param.getUserId() != null) {
            Long resolvedUserId = memberProfileApi.resolveForFilterLong(param.getUserId());
            all = all.stream().filter(row -> resolvedUserId.equals(row.getUserId())).collect(Collectors.toList());
        }
        if (param != null && StrUtil.isNotBlank(param.getAccountName())) {
            String accountName = param.getAccountName().trim();
            all = all.stream()
                    .filter(row -> StrUtil.contains(StrUtil.blankToDefault(row.getAccountName(), ""), accountName))
                    .collect(Collectors.toList());
        }
        // 用户编号（CID）反查
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(all.stream()
                .map(FinanceIncomeExpenseDetailResult::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        all.forEach(row -> row.setCid(cidMap.get(row.getUserId())));
        // 时间倒序 + 内存分页
        all.sort((a, b) -> {
            if (a.getBizTime() == null && b.getBizTime() == null) {
                return 0;
            }
            if (a.getBizTime() == null) {
                return 1;
            }
            if (b.getBizTime() == null) {
                return -1;
            }
            return b.getBizTime().compareTo(a.getBizTime());
        });
        Page<FinanceIncomeExpenseDetailResult> page = new Page<>(current, size, all.size());
        int from = (int) ((current - 1) * size);
        if (from >= all.size()) {
            page.setRecords(List.of());
        } else {
            int to = (int) Math.min(from + size, all.size());
            page.setRecords(all.subList(from, to));
        }
        return page;
    }

    @Override
    public FinanceIncomeExpensePayMethodSummaryResult incomeExpensePayMethodSummary(FinanceIncomeExpensePayMethodQueryParam param) {
        if (param == null || (StrUtil.isBlank(param.getDate()) && StrUtil.isBlank(param.getStartDate()))) {
            throw new CommonException("统计日期或查询区间不能为空");
        }
        Date[] range = resolvePayMethodRange(param);
        List<FinanceIncomeExpensePayMethodItemResult> items = buildIncomePayMethodItems(range, null);

        FinanceIncomeExpensePayMethodSummaryResult result = new FinanceIncomeExpensePayMethodSummaryResult();
        result.setDate(StrUtil.isNotBlank(param.getDate()) ? param.getDate().trim()
                : DateUtil.formatDate(range[0]) + "~" + DateUtil.formatDate(range[1]));
        long totalCount = 0L;
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (FinanceIncomeExpensePayMethodItemResult item : items) {
            totalCount += item.getCount();
            totalAmount = totalAmount.add(item.getAmount());
        }
        result.setItems(items);
        result.setTotalCount(totalCount);
        result.setTotalAmount(totalAmount);
        result.setCashAmount(sumCashIncome(items));
        return result;
    }

    /** date 单日优先（对账抽屉），否则按 periodType/startDate/endDate 解析区间 */
    private Date[] resolvePayMethodRange(FinanceIncomeExpensePayMethodQueryParam param) {
        if (StrUtil.isNotBlank(param.getDate())) {
            Date day = DateUtil.parseDate(param.getDate().trim());
            return new Date[]{DateUtil.beginOfDay(day), DateUtil.endOfDay(day)};
        }
        return resolveRange(param);
    }

    /** 收款方式汇总（全口径，合计=平台收入）：订单/充值/招商业务/区域订金按各自支付方式归类，无法识别归「未归类」 */
    private List<FinanceIncomeExpensePayMethodItemResult> buildIncomePayMethodItems(Date[] range, List<ShopOrder> paidOrders) {
        return buildIncomePayMethodItems(range, paidOrders, aggregateWallet(range));
    }

    private List<FinanceIncomeExpensePayMethodItemResult> buildIncomePayMethodItems(Date[] range, List<ShopOrder> paidOrders,
                                                                                    List<MemberWalletFlowAggregateView> walletFlows) {
        if (paidOrders == null) {
            paidOrders = orderApi.listPaidOrdersByPayTimeRange(range[0], range[1]);
        }
        Set<String> cashCodes = cashCurrencyCodes();
        Map<String, IncomePayMethodBucket> buckets = new LinkedHashMap<>();

        // 1. 订单收入（已支付，按支付时间）。标成现金的货币抵扣另计一笔人民币。
        for (ShopOrder order : paidOrders) {
            for (FinanceOrderIncomeSplitSupport.Leg leg : FinanceOrderIncomeSplitSupport.split(order, cashCodes)) {
                mergePayMethod(buckets, leg.method(), leg.amount());
            }
        }

        // 2. 用户充值（已支付，代充录入支付方式）
        for (FinanceRechargeOrder recharge : financeRechargeOrderService.list(new LambdaQueryWrapper<FinanceRechargeOrder>()
                .eq(FinanceRechargeOrder::getPayStatus, PAY_STATUS_PAID)
                .ge(FinanceRechargeOrder::getCreateTime, range[0])
                .le(FinanceRechargeOrder::getCreateTime, range[1]))) {
            if (!FinanceWalletIeSupport.includeInUserRecharge(recharge.getAssetType())) {
                continue;
            }
            mergePayMethod(buckets, FinancePayMethodCashSupport.normalize(recharge.getPayMethod()), recharge.getAmount());
        }

        // 3. 招商业务收入（已入账，按来源业务单的支付方式归类）
        List<BizEarningRecord> earningRecords = bizEarningRecordMapper.selectList(new LambdaQueryWrapper<BizEarningRecord>()
                .eq(BizEarningRecord::getEarnType, "biz_order")
                .in(BizEarningRecord::getStatus, "received", "settled")
                .ge(BizEarningRecord::getCreateTime, range[0])
                .le(BizEarningRecord::getCreateTime, range[1]));
        Map<String, String> payMethodBySource = resolveBizOrderPayMethods(earningRecords);
        for (BizEarningRecord record : earningRecords) {
            mergePayMethod(buckets, payMethodBySource.get(record.getSourceOrderNo()), record.getEarnAmount());
        }

        // 4. 区域订金收入（财务已确认到账）
        for (BizRole role : bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getFinanceConfirmStatus, "confirmed")
                .in(BizRole::getBeneficiaryCode, "agentProvince", "agentCity", "agentDistrict")
                .ge(BizRole::getCreateTime, range[0])
                .le(BizRole::getCreateTime, range[1]))) {
            mergePayMethod(buckets, FinancePayMethodCashSupport.normalize(role.getPaymentMethod()), role.getDepositAmount());
        }

        for (FinanceWalletIeSupport.PayLeg leg : FinanceWalletIeSupport.incomePayLegs(walletFlows, cashCodes)) {
            putPayMethod(buckets, leg.method(), leg.amount(), leg.count());
        }

        return toPayMethodItems(buckets, cashCodes);
    }

    /**
     * 付款方式汇总（分类近似口径）：退款反查订单原路渠道；
     * 角色佣金/红包归平台内部，供应商结算归线下结算，优惠券/积分归营销成本。
     */
    private List<FinanceIncomeExpensePayMethodItemResult> buildExpensePayMethodItems(Date[] range, List<ShopOrder> paidOrders) {
        return buildExpensePayMethodItems(range, paidOrders, aggregateWallet(range));
    }

    private List<FinanceIncomeExpensePayMethodItemResult> buildExpensePayMethodItems(Date[] range, List<ShopOrder> paidOrders,
                                                                                     List<MemberWalletFlowAggregateView> walletFlows) {
        if (paidOrders == null) {
            paidOrders = orderApi.listPaidOrdersByPayTimeRange(range[0], range[1]);
        }
        Set<String> cashCodes = cashCurrencyCodes();
        Map<String, IncomePayMethodBucket> buckets = new LinkedHashMap<>();

        // 1. 退款（已完成）：反查订单支付方式，按原路渠道归类
        List<ShopOrderRefund> refunds = shopOrderRefundMapper.selectList(new LambdaQueryWrapper<ShopOrderRefund>()
                .eq(ShopOrderRefund::getRefundStatus, "20")
                .ge(ShopOrderRefund::getCreateTime, range[0])
                .le(ShopOrderRefund::getCreateTime, range[1]));
        if (!refunds.isEmpty()) {
            Set<Long> orderIds = refunds.stream()
                    .map(ShopOrderRefund::getOrderId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            Map<Long, String> payTypeByOrderId = new HashMap<>();
            if (!orderIds.isEmpty()) {
                for (ShopOrder order : orderApi.listByIds(orderIds)) {
                    payTypeByOrderId.put(order.getId(), FinancePayMethodCashSupport.normalize(order.getPayType()));
                }
            }
            for (ShopOrderRefund refund : refunds) {
                mergePayMethod(buckets, payTypeByOrderId.get(refund.getOrderId()), refund.getRefundAmount());
            }
        }

        // 2. 角色佣金结算：平台内部记账（入角色账户余额）
        mergeAggregateBucket(buckets, FinancePayMethodCashSupport.INTERNAL, financeRoleFlowService.listMaps(
                new QueryWrapper<FinanceRoleFlow>()
                        .select("IFNULL(SUM(amount), 0) AS total", "COUNT(*) AS cnt")
                        .in("scene",
                                FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                                FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue())
                        .ge("create_time", range[0])
                        .le("create_time", range[1])));

        // 3. 供应商结算：线下结算（货款线下打款）
        mergeAggregateBucket(buckets, FinancePayMethodCashSupport.OFFLINE, financeOrderSettledService.listMaps(
                new QueryWrapper<FinanceOrderSettled>()
                        .select("IFNULL(SUM(supplier_money), 0) AS total", "COUNT(*) AS cnt")
                        .ge("create_time", range[0])
                        .le("create_time", range[1])));

        // 4. 红包支出（签到红包发放）：平台内部（余额发放）
        MemberBalanceLogQueryParam rewardQuery = rangeLogQuery(range[0], range[1]);
        rewardQuery.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        rewardQuery.setAmountGtZero(true);
        MemberAmountCountResult rewardAgg = memberWalletApi.aggregateBalanceLogs(rewardQuery);
        mergeAggregateBucket(buckets, FinancePayMethodCashSupport.INTERNAL, List.of(Map.of(
                "total", ObjectUtil.defaultIfNull(rewardAgg.getTotal(), BigDecimal.ZERO),
                "cnt", rewardAgg.getCount())));

        // 5/6. 优惠券 + 积分支出：营销成本（订单维度抵扣，非真实资金流出）
        Function<BigDecimal, BigDecimal> pointsToRmb = FinanceDashboardPointsCostSupport
                .dashboardPointsToRmb(financeCurrencyConvertService);
        long couponCount = 0L;
        BigDecimal couponSum = BigDecimal.ZERO;
        long pointsCount = 0L;
        BigDecimal pointsSum = BigDecimal.ZERO;
        long randomCount = 0L;
        BigDecimal randomSum = BigDecimal.ZERO;
        for (ShopOrder order : paidOrders) {
            BigDecimal coupon = FinanceWalletIeSupport.marketingCouponCost(order.getCouponAmount(), order.getVoucherAmount());
            if (coupon.compareTo(BigDecimal.ZERO) > 0) {
                couponCount += 1;
                couponSum = couponSum.add(coupon);
            }
            if (ObjectUtil.defaultIfNull(order.getPointsAmount(), 0) > 0) {
                pointsCount += 1;
                pointsSum = pointsSum.add(pointsToRmb.apply(new BigDecimal(order.getPointsAmount())));
            }
            BigDecimal random = ObjectUtil.defaultIfNull(order.getRandomMoney(), BigDecimal.ZERO);
            if (random.compareTo(BigDecimal.ZERO) > 0) {
                randomCount += 1;
                randomSum = randomSum.add(random);
            }
        }
        for (FinanceWalletIeSupport.PayLeg leg : FinanceWalletIeSupport.expensePayLegs(walletFlows, cashCodes)) {
            putPayMethod(buckets, leg.method(), leg.amount(), leg.count());
        }
        putPayMethod(buckets, FinancePayMethodCashSupport.MARKETING,
                couponSum.add(pointsSum).add(randomSum), couponCount + pointsCount + randomCount);

        return toPayMethodItems(buckets, cashCodes);
    }

    /** 聚合行（SUM total + COUNT cnt）入桶 */
    private void mergeAggregateBucket(Map<String, IncomePayMethodBucket> buckets, String code,
                                      List<Map<String, Object>> rows) {
        if (ObjectUtil.isEmpty(rows) || rows.get(0) == null) {
            return;
        }
        putPayMethod(buckets, code, toBigDecimal(rows.get(0).get("total")),
                Long.parseLong(String.valueOf(ObjectUtil.defaultIfNull(rows.get(0).get("cnt"), 0))));
    }

    private void mergePayMethod(Map<String, IncomePayMethodBucket> buckets, String normalized, BigDecimal amount) {
        putPayMethod(buckets,
                StrUtil.isBlank(normalized) ? FinancePayMethodCashSupport.UNCLASSIFIED : normalized, amount, 1L);
    }

    private void putPayMethod(Map<String, IncomePayMethodBucket> buckets, String code, BigDecimal amount, long count) {
        if (StrUtil.isBlank(code) || amount == null || count <= 0 || amount.compareTo(BigDecimal.ZERO) == 0) {
            return;
        }
        IncomePayMethodBucket bucket = buckets.computeIfAbsent(code, IncomePayMethodBucket::new);
        bucket.amount = bucket.amount.add(amount);
        bucket.count += count;
    }

    private Set<String> cashCurrencyCodes() {
        Set<String> codes = financeCurrencyConfigService.listCashCodes();
        return codes == null ? Set.of() : codes;
    }

    private BigDecimal sumCashIncome(List<FinanceIncomeExpensePayMethodItemResult> items) {
        BigDecimal sum = BigDecimal.ZERO;
        if (items == null) {
            return sum;
        }
        for (FinanceIncomeExpensePayMethodItemResult item : items) {
            if (Boolean.TRUE.equals(item.getCash()) && item.getAmount() != null) {
                sum = sum.add(item.getAmount());
            }
        }
        return sum;
    }

    /** 桶输出：现金类按固定顺序在前，非现金/特殊归类按金额降序在后 */
    private List<FinanceIncomeExpensePayMethodItemResult> toPayMethodItems(Map<String, IncomePayMethodBucket> buckets,
                                                                           Set<String> cashCodes) {
        List<FinanceIncomeExpensePayMethodItemResult> items = new ArrayList<>();
        for (IncomePayMethodBucket bucket : buckets.values()) {
            if (bucket.count <= 0) {
                continue;
            }
            FinanceIncomeExpensePayMethodItemResult item = new FinanceIncomeExpensePayMethodItemResult();
            item.setPayMethod(bucket.code);
            item.setLabel(FinancePayMethodCashSupport.label(bucket.code));
            item.setCount(bucket.count);
            item.setAmount(bucket.amount);
            item.setCash(FinancePayMethodCashSupport.isCash(bucket.code, cashCodes));
            items.add(item);
        }
        items.sort(Comparator
                .comparingInt((FinanceIncomeExpensePayMethodItemResult i) -> FinancePayMethodCashSupport.order(i.getPayMethod()))
                .thenComparing(FinanceIncomeExpensePayMethodItemResult::getAmount, Comparator.reverseOrder()));
        return items;
    }

    /** 招商业务收益来源单号 -> 业务角色支付方式（历史 BIZ-ALLOC-{id} 兼容按角色ID反查） */
    private Map<String, String> resolveBizOrderPayMethods(List<BizEarningRecord> earningRecords) {
        Map<String, String> result = new HashMap<>();
        if (ObjectUtil.isEmpty(earningRecords)) {
            return result;
        }
        Set<String> orderNos = new HashSet<>();
        Set<String> roleIds = new HashSet<>();
        for (BizEarningRecord record : earningRecords) {
            String sourceOrderNo = record.getSourceOrderNo();
            if (StrUtil.isBlank(sourceOrderNo)) {
                continue;
            }
            if (sourceOrderNo.startsWith("BIZ-ALLOC-")) {
                roleIds.add(sourceOrderNo.substring("BIZ-ALLOC-".length()));
            } else {
                orderNos.add(sourceOrderNo);
            }
        }
        Map<String, String> payMethodByKey = new HashMap<>();
        if (!orderNos.isEmpty()) {
            for (BizRole role : bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                    .in(BizRole::getOrderNo, orderNos))) {
                payMethodByKey.put(role.getOrderNo(), FinancePayMethodCashSupport.normalize(role.getPaymentMethod()));
            }
        }
        if (!roleIds.isEmpty()) {
            for (BizRole role : bizRoleMapper.selectBatchIds(roleIds)) {
                payMethodByKey.put("BIZ-ALLOC-" + role.getId(), FinancePayMethodCashSupport.normalize(role.getPaymentMethod()));
            }
        }
        for (BizEarningRecord record : earningRecords) {
            result.put(record.getSourceOrderNo(), payMethodByKey.get(record.getSourceOrderNo()));
        }
        return result;
    }

    private static final class IncomePayMethodBucket {
        private final String code;
        private BigDecimal amount = BigDecimal.ZERO;
        private long count;

        private IncomePayMethodBucket(String code) {
            this.code = code;
        }
    }

    private List<FinanceIncomeExpenseDetailResult> incomeDetails(Date[] range) {
        List<FinanceIncomeExpenseDetailResult> rows = new ArrayList<>();

        // 1. 订单收入（实付金额）
        for (ShopOrder order : orderApi.listPaidOrdersByPayTimeRange(range[0], range[1])) {
            rows.add(detailRow(order.getPayTime(), "订单收入", order.getOrderNo(),
                    order.getUserId(), order.getPayAmount()));
        }

        // 2. 招商业务收入（已入账）
        for (BizEarningRecord record : bizEarningRecordMapper.selectList(new LambdaQueryWrapper<BizEarningRecord>()
                .eq(BizEarningRecord::getEarnType, "biz_order")
                .in(BizEarningRecord::getStatus, "received", "settled")
                .ge(BizEarningRecord::getCreateTime, range[0])
                .le(BizEarningRecord::getCreateTime, range[1]))) {
            rows.add(detailRow(record.getCreateTime(), "招商业务收入", record.getSourceOrderNo(),
                    record.getUserId() == null ? null : record.getUserId(), record.getEarnAmount()));
        }

        // 3. 用户充值（已支付）
        for (FinanceRechargeOrder recharge : financeRechargeOrderService.list(new LambdaQueryWrapper<FinanceRechargeOrder>()
                .eq(FinanceRechargeOrder::getPayStatus, PAY_STATUS_PAID)
                .ge(FinanceRechargeOrder::getCreateTime, range[0])
                .le(FinanceRechargeOrder::getCreateTime, range[1]))) {
            if (!FinanceWalletIeSupport.includeInUserRecharge(recharge.getAssetType())) {
                continue;
            }
            rows.add(detailRow(recharge.getCreateTime(), "用户充值", recharge.getOrderNo(), recharge.getUserId(), recharge.getAmount()));
        }

        // 4. 区域订金收入（财务已确认到账）
        for (BizRole role : bizRoleMapper.selectList(new LambdaQueryWrapper<BizRole>()
                .eq(BizRole::getFinanceConfirmStatus, "confirmed")
                .in(BizRole::getBeneficiaryCode, "agentProvince", "agentCity", "agentDistrict")
                .ge(BizRole::getCreateTime, range[0])
                .le(BizRole::getCreateTime, range[1]))) {
            rows.add(detailRow(role.getCreateTime(), "区域订金收入", role.getBeneficiaryCode(), null, role.getDepositAmount()));
        }
        for (FinanceWalletIeSupport.Detail detail : FinanceWalletIeSupport.incomeDetails(listWallet(range))) {
            rows.add(detailRow(detail.bizTime(), detail.type(), detail.orderNo(), detail.userId(), detail.amount()));
        }
        return rows;
    }

    private List<FinanceIncomeExpenseDetailResult> expenseDetails(Date[] range) {
        List<FinanceIncomeExpenseDetailResult> rows = new ArrayList<>();

        // 1. 退款（已完成）
        for (ShopOrderRefund refund : shopOrderRefundMapper.selectList(new LambdaQueryWrapper<ShopOrderRefund>()
                .eq(ShopOrderRefund::getRefundStatus, "20")
                .ge(ShopOrderRefund::getCreateTime, range[0])
                .le(ShopOrderRefund::getCreateTime, range[1]))) {
            rows.add(detailRow(refund.getCreateTime(), "退款", refund.getOrderNo(),
                    refund.getUserId(), refund.getRefundAmount()));
        }

        // 2. 角色佣金结算（订单入账 + 招商分配入账）
        for (FinanceRoleFlow flow : financeRoleFlowService.list(new LambdaQueryWrapper<FinanceRoleFlow>()
                .in(FinanceRoleFlow::getScene,
                        FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                        FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue())
                .ge(FinanceRoleFlow::getCreateTime, range[0])
                .le(FinanceRoleFlow::getCreateTime, range[1]))) {
            rows.add(detailRow(flow.getCreateTime(), "角色佣金结算", flow.getBizId(), flow.getUserId(), flow.getAmount()));
        }

        List<FinanceRoleFlow> withdrawFlows = financeRoleFlowService.list(new LambdaQueryWrapper<FinanceRoleFlow>()
                .eq(FinanceRoleFlow::getScene, FinanceRoleFlowSceneEnum.WITHDRAW.getValue())
                .ge(FinanceRoleFlow::getCreateTime, range[0])
                .le(FinanceRoleFlow::getCreateTime, range[1]));
        attachWithdrawAccountNames(withdrawFlows);
        for (FinanceRoleFlow flow : withdrawFlows) {
            if (flow == null || flow.getAmount() == null || flow.getAmount().compareTo(BigDecimal.ZERO) >= 0) {
                continue;
            }
            rows.add(detailRow(flow.getCreateTime(), "佣金提现", flow.getBizId(), flow.getUserId(),
                    flow.getAmount().abs(), StrUtil.blankToDefault(flow.getPayeeAccountName(), "")));
        }

        // 3. 供应商结算
        for (FinanceOrderSettled settled : financeOrderSettledService.list(new LambdaQueryWrapper<FinanceOrderSettled>()
                .ge(FinanceOrderSettled::getCreateTime, range[0])
                .le(FinanceOrderSettled::getCreateTime, range[1]))) {
            rows.add(detailRow(settled.getCreateTime(), "供应商结算", settled.getOrderNo(), null, settled.getSupplierMoney()));
        }

        // 4. 红包支出（签到红包发放）
        MemberBalanceLogQueryParam rewardQuery = rangeLogQuery(range[0], range[1]);
        rewardQuery.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        rewardQuery.setAmountGtZero(true);
        for (MemberBalanceLogView balanceLog : memberWalletApi.listBalanceLogs(rewardQuery)) {
            rows.add(detailRow(balanceLog.getCreateTime(), "红包支出", balanceLog.getOrderNo(), balanceLog.getUserId(), balanceLog.getAmount()));
        }

        // 5/6. 优惠券支出 + 积分支出（订单维度营销成本）
        Function<BigDecimal, BigDecimal> pointsToRmb = FinanceDashboardPointsCostSupport
                .dashboardPointsToRmb(financeCurrencyConvertService);
        for (ShopOrder order : orderApi.listPaidOrdersByPayTimeRange(range[0], range[1])) {
            BigDecimal couponCost = FinanceWalletIeSupport.marketingCouponCost(
                    order.getCouponAmount(), order.getVoucherAmount());
            if (couponCost.compareTo(BigDecimal.ZERO) > 0) {
                rows.add(detailRow(order.getPayTime(), "优惠券支出", order.getOrderNo(),
                        order.getUserId(), couponCost));
            }
            if (ObjectUtil.defaultIfNull(order.getPointsAmount(), 0) > 0) {
                rows.add(detailRow(order.getPayTime(), "积分支出", order.getOrderNo(),
                        order.getUserId(),
                        pointsToRmb.apply(new BigDecimal(order.getPointsAmount()))));
            }
            BigDecimal randomMoney = ObjectUtil.defaultIfNull(order.getRandomMoney(), BigDecimal.ZERO);
            if (randomMoney.compareTo(BigDecimal.ZERO) > 0) {
                rows.add(detailRow(order.getPayTime(), "随机立减", order.getOrderNo(),
                        order.getUserId(), randomMoney));
            }
        }
        for (FinanceWalletIeSupport.Detail detail : FinanceWalletIeSupport.expenseDetails(listWallet(range))) {
            rows.add(detailRow(detail.bizTime(), detail.type(), detail.orderNo(), detail.userId(), detail.amount()));
        }
        return rows;
    }

    private void attachWithdrawAccountNames(List<FinanceRoleFlow> flows) {
        if (flows == null || flows.isEmpty()) {
            return;
        }
        List<FinanceRoleFlow> withdraws = flows.stream()
                .filter(flow -> flow != null && FinanceRoleFlowSceneEnum.WITHDRAW.getValue().equals(flow.getScene()))
                .collect(Collectors.toList());
        if (withdraws.isEmpty()) {
            return;
        }
        List<Long> userIds = withdraws.stream().map(FinanceRoleFlow::getUserId).filter(Objects::nonNull).distinct()
                .collect(Collectors.toList());
        List<FinanceUserCash> cashes = userIds.isEmpty() ? List.of() : financeUserCashService.list(
                new LambdaQueryWrapper<FinanceUserCash>().in(FinanceUserCash::getUserId, userIds)
                        .isNotNull(FinanceUserCash::getRoleId));
        for (FinanceRoleFlow flow : withdraws) {
            FinanceUserCash matched = null;
            if (StrUtil.isNotBlank(flow.getBizId())) {
                for (FinanceUserCash cash : cashes) {
                    if (cash != null && flow.getBizId().equals(String.valueOf(cash.getId()))) {
                        matched = cash;
                        break;
                    }
                }
            }
            if (matched == null && flow.getAmount() != null && flow.getCreateTime() != null) {
                BigDecimal amount = flow.getAmount().abs();
                long closest = Long.MAX_VALUE;
                for (FinanceUserCash cash : cashes) {
                    if (cash == null || cash.getMoney() == null || cash.getCreateTime() == null
                            || !Objects.equals(flow.getUserId(), cash.getUserId())
                            || amount.compareTo(cash.getMoney()) != 0) {
                        continue;
                    }
                    long gap = Math.abs(flow.getCreateTime().getTime() - cash.getCreateTime().getTime());
                    if (gap <= 120_000L && gap < closest) {
                        matched = cash;
                        closest = gap;
                    }
                }
            }
            if (matched != null && StrUtil.isNotBlank(matched.getPayeeAccountName())) {
                flow.setPayeeAccountName(matched.getPayeeAccountName());
            } else if (StrUtil.startWith(flow.getRemark(), "佣金提现")) {
                flow.setPayeeAccountName(StrUtil.trim(StrUtil.removePrefix(flow.getRemark(), "佣金提现")));
            }
        }
    }

    private FinanceIncomeExpenseDetailResult detailRow(Date bizTime, String type, String orderNo, Long userId, BigDecimal amount) {
        return detailRow(bizTime, type, orderNo, userId, amount, null);
    }

    private FinanceIncomeExpenseDetailResult detailRow(Date bizTime, String type, String orderNo, Long userId,
                                                       BigDecimal amount, String accountName) {
        FinanceIncomeExpenseDetailResult row = new FinanceIncomeExpenseDetailResult();
        row.setBizTime(bizTime != null ? DateUtil.formatDateTime(bizTime) : null);
        row.setType(type);
        row.setOrderNo(orderNo);
        row.setUserId(userId);
        row.setAmount(ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO));
        row.setAccountName(accountName);
        return row;
    }

    @Override
    public FinanceFundPoolIeSummaryResult fundPoolIeSummary(FinanceFundPoolIeQueryParam param) {
        if (StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        Date[] range = resolveFundPoolIeRange(param);
        String periodType = StrUtil.blankToDefault(param.getPeriodType(), "daily");
        String label = FinanceFundPoolIeSupport.periodLabel(periodType, range[0], range[1]);
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);

        LocalDate start = toLocalDate(range[0]);
        LocalDate end = toLocalDate(range[1]);
        LocalDate today = LocalDate.now();
        LocalDate histEnd = end.isBefore(today) ? end : today.minusDays(1);

        FinanceFundPoolIeSummaryResult merged = FinanceFundPoolIeSupport.emptySkeleton(pool, periodType, label);

        if (!start.isAfter(histEnd)) {
            List<FinanceFundPoolDayStat> stored = financeFundPoolDayStatService.listByPoolAndDateRange(pool, start, histEnd);
            Set<LocalDate> present = stored.stream().map(FinanceFundPoolDayStat::getStatDate).collect(Collectors.toSet());
            merged = FinanceFundPoolDayStatSupport.mergeSummaries(merged,
                    FinanceFundPoolDayStatSupport.fromDayRows(pool, periodType, label, stored));
            for (LocalDate d = start; !d.isAfter(histEnd); d = d.plusDays(1)) {
                if (!present.contains(d)) {
                    log.warn("资金池日汇总缺失，live 降级 pool={} date={}", pool, d);
                    FinanceFundPoolIeQueryParam p = new FinanceFundPoolIeQueryParam();
                    p.setPoolType(pool);
                    p.setPeriodType("daily");
                    p.setStartDate(d.toString());
                    merged = FinanceFundPoolDayStatSupport.mergeSummaries(merged, fundPoolIeSummaryLive(p));
                }
            }
        }

        if (!end.isBefore(today) && !start.isAfter(today)) {
            FinanceFundPoolIeQueryParam p = new FinanceFundPoolIeQueryParam();
            p.setPoolType(pool);
            p.setPeriodType("daily");
            p.setStartDate(today.toString());
            merged = FinanceFundPoolDayStatSupport.mergeSummaries(merged, fundPoolIeSummaryLive(p));
        }

        merged.setPeriodType(periodType);
        merged.setPeriodLabel(label);
        return merged;
    }

    @Override
    public List<FinanceFundPoolIeDailyResult> fundPoolIeDaily(FinanceFundPoolIeQueryParam param) {
        if (StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        Date[] range = resolveFundPoolIeRange(param);
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        LocalDate start = toLocalDate(range[0]);
        LocalDate end = toLocalDate(range[1]);
        LocalDate today = LocalDate.now();
        LocalDate histEnd = end.isBefore(today) ? end : today.minusDays(1);

        Map<LocalDate, List<FinanceFundPoolDayStat>> byDate = new HashMap<>();
        if (!start.isAfter(histEnd)) {
            List<FinanceFundPoolDayStat> stored = financeFundPoolDayStatService.listByPoolAndDateRange(pool, start, histEnd);
            for (FinanceFundPoolDayStat row : stored) {
                if (row == null || row.getStatDate() == null) {
                    continue;
                }
                byDate.computeIfAbsent(row.getStatDate(), k -> new ArrayList<>()).add(row);
            }
        }

        List<FinanceFundPoolIeDailyResult> results = new ArrayList<>();
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            FinanceFundPoolIeSummaryResult summary;
            if (d.isBefore(today)) {
                List<FinanceFundPoolDayStat> dayRows = byDate.getOrDefault(d, List.of());
                if (dayRows.isEmpty()) {
                    log.warn("资金池日汇总缺失，live 降级 pool={} date={}", pool, d);
                    summary = fundPoolIeSummaryLive(dailyParam(pool, d));
                } else {
                    String label = FinanceFundPoolIeSupport.periodLabel("daily", DateUtil.parseDate(d.toString()),
                            DateUtil.endOfDay(DateUtil.parseDate(d.toString())));
                    summary = FinanceFundPoolDayStatSupport.fromDayRows(pool, "daily", label, dayRows);
                }
            } else if (!d.isAfter(today)) {
                summary = fundPoolIeSummaryLive(dailyParam(pool, d));
            } else {
                summary = FinanceFundPoolIeSupport.emptySkeleton(pool, "daily", d.toString());
            }
            FinanceFundPoolIeDailyResult daily = new FinanceFundPoolIeDailyResult();
            daily.setStatDate(d.toString());
            daily.setIncomeTotal(summary.getIncomeTotal());
            daily.setExpenseTotal(summary.getExpenseTotal());
            daily.setBalance(summary.getBalance());
            results.add(daily);
        }
        return results;
    }

    private static FinanceFundPoolIeQueryParam dailyParam(String pool, LocalDate day) {
        FinanceFundPoolIeQueryParam p = new FinanceFundPoolIeQueryParam();
        p.setPoolType(pool);
        p.setPeriodType("daily");
        p.setStartDate(day.toString());
        return p;
    }

    @Override
    public FinanceFundPoolIeSummaryResult fundPoolIeSummaryLive(FinanceFundPoolIeQueryParam param) {
        if (StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        Date[] range = resolveFundPoolIeRange(param);
        String periodType = StrUtil.blankToDefault(param.getPeriodType(), "daily");
        String label = FinanceFundPoolIeSupport.periodLabel(periodType, range[0], range[1]);
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        return switch (pool) {
            case "redpacket" -> FinanceFundPoolIeSupport.buildRedPacketSummary(
                    listFundPoolIeSigns(range), listFundPoolIeLogs(range), periodType, label);
            case "commission" -> FinanceFundPoolIeSupport.buildCommissionSummary(
                    listFundPoolIeRoleFlows(range), periodType, label);
            case "balance" -> FinanceFundPoolIeSupport.buildBalanceSummary(
                    listFundPoolIeBalanceLogsAllScenes(range), periodType, label);
            case "pending" -> FinanceFundPoolIeSupport.buildPendingSummary(
                    listFundPoolIePending(range), periodType, label);
            case "frozen" -> FinanceFundPoolIeSupport.buildFrozenSummary(periodType, label);
            case "debt" -> FinanceFundPoolIeSupport.buildDebtSummary(
                    listFundPoolIeDebtsCreated(range), listFundPoolIeDebtsPaid(range), periodType, label);
            case "platform" -> FinanceFundPoolIeSupport.buildPlatformSummary(
                    sumCashServiceFeeBetween(range), sumTransferServiceFeeBetween(range),
                    listFundPoolIeRechargesPaid(range), periodType, label);
            default -> FinanceFundPoolIeSupport.emptySkeleton(pool, periodType, label);
        };
    }

    @Override
    public List<FinanceFundPoolIeDetailResult> fundPoolIeDetailsForDayStat(FinanceFundPoolIeQueryParam param) {
        if (StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        if ("frozen".equals(pool)) {
            return List.of();
        }
        Date[] range = resolveFundPoolIeRange(param);
        Map<String, String> empty = Map.of();
        return switch (pool) {
            case "redpacket" -> FinanceFundPoolIeSupport.buildRedPacketDetails(
                    listFundPoolIeSigns(range), listFundPoolIeLogs(range), empty, empty);
            case "commission" -> {
                List<FinanceRoleFlow> flows = listFundPoolIeRoleFlows(range);
                attachWithdrawAccountNames(flows);
                yield FinanceFundPoolIeSupport.buildCommissionDetails(flows, empty, empty);
            }
            case "balance" -> FinanceFundPoolIeSupport.buildBalanceDetails(
                    listFundPoolIeBalanceLogsAllScenes(range), empty, empty);
            case "pending" -> FinanceFundPoolIeSupport.buildPendingDetails(
                    listFundPoolIePending(range), empty, empty);
            case "debt" -> FinanceFundPoolIeSupport.buildDebtDetails(
                    listFundPoolIeDebtsCreated(range), listFundPoolIeDebtsPaid(range), empty, empty);
            case "platform" -> FinanceFundPoolIeSupport.buildPlatformDetails(
                    listFundPoolIeRechargesPaid(range), empty, empty);
            default -> List.of();
        };
    }

    @Override
    public Page<FinanceFundPoolIeDetailResult> fundPoolIeDetail(FinanceFundPoolIeQueryParam param) {
        if (StrUtil.isBlank(param.getPoolType())) {
            throw new CommonException("poolType不能为空");
        }
        long current = param.getCurrent() == null || param.getCurrent() < 1 ? 1L : param.getCurrent();
        long size = param.getSize() == null || param.getSize() < 1 ? 20L : Math.min(param.getSize(), 5000L);
        String pool = param.getPoolType().trim().toLowerCase(Locale.ROOT);
        if ("frozen".equals(pool)) {
            return new Page<>(current, size, 0);
        }
        Date[] range = resolveFundPoolIeRange(param);
        Map<String, String> userNameMap = new HashMap<>();
        Map<String, String> identityMap = new HashMap<>();
        List<FinanceFundPoolIeDetailResult> all;
        switch (pool) {
            case "redpacket" -> {
                List<MemberFirstOrderSign> signs = listFundPoolIeSigns(range);
                List<MemberBalanceLogView> logs = listFundPoolIeLogs(range);
                fillFundPoolIeUserMaps(signs, logs, userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildRedPacketDetails(signs, logs, userNameMap, identityMap);
            }
            case "commission" -> {
                List<FinanceRoleFlow> flows = listFundPoolIeRoleFlows(range);
                attachWithdrawAccountNames(flows);
                fillFundPoolIeUserIds(flows.stream().map(FinanceRoleFlow::getUserId).collect(Collectors.toList()),
                        userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildCommissionDetails(flows, userNameMap, identityMap);
            }
            case "balance" -> {
                List<MemberBalanceLogView> logs = listFundPoolIeBalanceLogsAllScenes(range);
                fillFundPoolIeUserMaps(null, logs, userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildBalanceDetails(logs, userNameMap, identityMap);
            }
            case "pending" -> {
                List<ShopOrderAllocDetail> details = listFundPoolIePending(range);
                fillFundPoolIeUserIds(details.stream()
                        .map(ShopOrderAllocDetail::getBeneficiaryUserId)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()), userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildPendingDetails(details, userNameMap, identityMap);
            }
            case "debt" -> {
                List<FinanceDebt> created = listFundPoolIeDebtsCreated(range);
                List<FinanceDebt> paid = listFundPoolIeDebtsPaid(range);
                List<Long> ids = new ArrayList<>();
                created.forEach(d -> ids.add(d.getUserId()));
                paid.forEach(d -> ids.add(d.getUserId()));
                fillFundPoolIeUserIds(ids, userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildDebtDetails(created, paid, userNameMap, identityMap);
            }
            case "platform" -> {
                List<FinanceRechargeOrder> recharges = listFundPoolIeRechargesPaid(range);
                fillFundPoolIeUserIds(recharges.stream().map(FinanceRechargeOrder::getUserId)
                        .collect(Collectors.toList()), userNameMap, identityMap);
                all = FinanceFundPoolIeSupport.buildPlatformDetails(recharges, userNameMap, identityMap);
            }
            default -> {
                return new Page<>(current, size, 0);
            }
        }
        String flowType = StrUtil.trim(param.getFlowType());
        String category = StrUtil.trim(param.getCategory());
        String accountName = StrUtil.trim(param.getAccountName());
        if (StrUtil.isNotBlank(flowType) || StrUtil.isNotBlank(category) || StrUtil.isNotBlank(accountName)) {
            all = all.stream()
                    .filter(row -> (StrUtil.isBlank(flowType) || flowType.equals(row.getFlowType()))
                            && (StrUtil.isBlank(category) || category.equals(row.getCategory()))
                            && (StrUtil.isBlank(accountName)
                            || StrUtil.contains(StrUtil.blankToDefault(row.getAccountName(), ""), accountName)))
                    .collect(Collectors.toList());
        }
        Map<Long, Integer> cidMap = memberProfileApi.mapCidByLongIds(all.stream()
                .map(FinanceFundPoolIeDetailResult::getUserId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList()));
        all.forEach(row -> row.setCid(cidMap.get(row.getUserId())));
        all.sort((a, b) -> {
            if (a.getBizTime() == null && b.getBizTime() == null) {
                return 0;
            }
            if (a.getBizTime() == null) {
                return 1;
            }
            if (b.getBizTime() == null) {
                return -1;
            }
            return b.getBizTime().compareTo(a.getBizTime());
        });
        Page<FinanceFundPoolIeDetailResult> page = new Page<>(current, size, all.size());
        int from = (int) ((current - 1) * size);
        if (from >= all.size()) {
            page.setRecords(List.of());        } else {
            int to = (int) Math.min(from + size, all.size());
            page.setRecords(all.subList(from, to));
        }
        return page;
    }

    private FinanceIncomeExpenseSummaryResult incomeExpenseSummaryLive(Date[] range) {
        // ===== 平台收入 =====
        Map<String, BigDecimal> incomeMap = new LinkedHashMap<>();

        // 1. 订单收入（实付金额），同时提取营销成本（优惠券/积分），共用一次订单查询
        List<ShopOrder> paidOrders = orderApi.listPaidOrdersByPayTimeRange(range[0], range[1]);
        Set<String> cashCodes = cashCurrencyCodes();
        BigDecimal orderIncome = paidOrders.stream()
                .map(o -> ObjectUtil.defaultIfNull(o.getPayAmount(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(FinanceOrderIncomeSplitSupport.cashCurrencyIncome(paidOrders, cashCodes));
        incomeMap.put("订单收入", orderIncome);

        // 优惠券成本只含营销优惠券。复购券走钱包流水，不再并进这一行。
        BigDecimal couponCost = paidOrders.stream()
                .map(o -> FinanceWalletIeSupport.marketingCouponCost(o.getCouponAmount(), o.getVoucherAmount()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        // 积分成本：按 POINTS 兑人民币比例折算；看板缺配置时降级 1:1（见 FinanceDashboardPointsCostSupport）
        BigDecimal pointsCost = FinanceDashboardPointsCostSupport.sumPointsCost(paidOrders,
                FinanceDashboardPointsCostSupport.dashboardPointsToRmb(financeCurrencyConvertService));
        BigDecimal randomCost = paidOrders.stream()
                .map(o -> ObjectUtil.defaultIfNull(o.getRandomMoney(), BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // 2. 招商业务收入（已入账）
        List<Map<String, Object>> bizEarningRows = bizEarningRecordMapper.selectMaps(
                new QueryWrapper<BizEarningRecord>()
                        .select("IFNULL(SUM(earn_amount), 0) AS total")
                        .eq("earn_type", "biz_order")
                        .in("status", "received", "settled")
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        BigDecimal bizEarningTotal = (bizEarningRows != null && !bizEarningRows.isEmpty())
                ? toBigDecimal(bizEarningRows.get(0).get("total")) : BigDecimal.ZERO;
        incomeMap.put("招商业务收入", bizEarningTotal);

        // 3. 用户充值（已支付）
        Map<String, Object> rechargeRow = financeRechargeOrderService.getMap(
                new QueryWrapper<FinanceRechargeOrder>()
                        .select("IFNULL(SUM(amount), 0) AS total")
                        .eq("pay_status", PAY_STATUS_PAID)
                        .and(w -> w.isNull("asset_type").or().eq("asset_type", "").or().eq("asset_type", "BALANCE"))
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        incomeMap.put("用户充值", toBigDecimal(rechargeRow != null ? rechargeRow.get("total") : 0));

        // 4. 区域订金收入（财务已确认到账）
        Map<String, Object> depositRow = firstMap(bizRoleMapper.selectMaps(
                new QueryWrapper<BizRole>()
                        .select("IFNULL(SUM(deposit_amount), 0) AS total")
                        .eq("finance_confirm_status", "confirmed")
                        .in("beneficiary_code", "agentProvince", "agentCity", "agentDistrict")
                        .ge("create_time", range[0])
                        .le("create_time", range[1])));
        incomeMap.put("区域订金收入", toBigDecimal(depositRow != null ? depositRow.get("total") : 0));

        // ===== 平台支出 =====
        Map<String, BigDecimal> expenseMap = new LinkedHashMap<>();

        // 1. 退款（已完成）— 用 Mapper，避免 biz-app 依赖 order-func 的 Service 实现
        List<Map<String, Object>> refundRows = shopOrderRefundMapper.selectMaps(
                new QueryWrapper<ShopOrderRefund>()
                        .select("IFNULL(SUM(refund_amount), 0) AS total")
                        .eq("refund_status", "20")
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        expenseMap.put("退款", toBigDecimal(
                (refundRows != null && !refundRows.isEmpty()) ? refundRows.get(0).get("total") : 0));

        // 2. 各角色佣金结算（订单入账 + 招商分配入账；排提现/转出/调整）
        Map<String, Object> commissionRow = financeRoleFlowService.getMap(
                new QueryWrapper<FinanceRoleFlow>()
                        .select("IFNULL(SUM(amount), 0) AS total")
                        .in("scene",
                                FinanceRoleFlowSceneEnum.SETTLE.getValue(),
                                FinanceRoleFlowSceneEnum.BIZ_ALLOC.getValue())
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        expenseMap.put("角色佣金结算", toBigDecimal(commissionRow != null ? commissionRow.get("total") : 0));
        Map<String, Object> commissionWithdrawRow = financeRoleFlowService.getMap(
                new QueryWrapper<FinanceRoleFlow>()
                        .select("IFNULL(SUM(ABS(amount)), 0) AS total")
                        .eq("scene", FinanceRoleFlowSceneEnum.WITHDRAW.getValue())
                        .lt("amount", 0)
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        expenseMap.put("佣金提现", toBigDecimal(commissionWithdrawRow != null ? commissionWithdrawRow.get("total") : 0));

        // 3. 供应商结算
        Map<String, Object> supplierRow = financeOrderSettledService.getMap(
                new QueryWrapper<FinanceOrderSettled>()
                        .select("IFNULL(SUM(supplier_money), 0) AS total")
                        .ge("create_time", range[0])
                        .le("create_time", range[1]));
        expenseMap.put("供应商结算", toBigDecimal(supplierRow != null ? supplierRow.get("total") : 0));

        // 4. 红包支出（签到红包发放，营销费用）
        expenseMap.put("红包支出", sumRewardAmount(range[0], range[1]));

        // 5. 优惠券支出（营销费用）
        expenseMap.put("优惠券支出", couponCost);

        // 6. 积分支出（营销费用，按 POINTS 比例折算）
        expenseMap.put("积分支出", pointsCost);
        expenseMap.put("随机立减", randomCost);

        List<MemberWalletFlowAggregateView> walletFlows = aggregateWallet(range);
        for (FinanceWalletIeSupport.Item item : FinanceWalletIeSupport.incomeItems(walletFlows)) {
            incomeMap.put(item.type(), item.amount());
        }
        for (FinanceWalletIeSupport.Item item : FinanceWalletIeSupport.expenseItems(walletFlows)) {
            expenseMap.put(item.type(), item.amount());
        }

        // ===== 汇总 =====
        BigDecimal incomeTotal = incomeMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal expenseTotal = expenseMap.values().stream().reduce(BigDecimal.ZERO, BigDecimal::add);

        FinanceIncomeExpenseSummaryResult result = new FinanceIncomeExpenseSummaryResult();
        result.setIncomeTotal(incomeTotal);
        result.setExpenseTotal(expenseTotal);
        result.setBalance(incomeTotal.subtract(expenseTotal));
        result.setIncomeItems(toItems(incomeMap, incomeTotal));
        result.setExpenseItems(toItems(expenseMap, expenseTotal));
        result.setIncomePayItems(buildIncomePayMethodItems(range, paidOrders, walletFlows));
        result.setExpensePayItems(buildExpensePayMethodItems(range, paidOrders, walletFlows));
        result.setCashIncome(sumCashIncome(result.getIncomePayItems()));
        result.setLatestDataDate(resolveLatestBalanceLogDate());
        return result;
    }

    private String resolveLatestBalanceLogDate() {
        Long millis = memberWalletApi.lastBalanceLogTime(new MemberBalanceLogQueryParam());
        return millis == null ? null : DateUtil.formatDate(new Date(millis));
    }

    @Override
    public FinanceReconciliationSummaryResult reconciliationSummary() {
        return cachedResult(STATS_RECONCILIATION, 300, FinanceReconciliationSummaryResult.class,
                this::reconciliationSummaryLive, "近七日财务对账汇总");
    }

    private FinanceReconciliationSummaryResult reconciliationSummaryLive() {
        FinanceReconciliationSummaryResult result = new FinanceReconciliationSummaryResult();
        List<FinanceReconciliationDayResult> days = new ArrayList<>();
        LocalDate today = LocalDate.now();
        List<FinanceReconciliationDay> rows = financeReconciliationDayService.list(
                new LambdaQueryWrapper<FinanceReconciliationDay>()
                        .ge(FinanceReconciliationDay::getReconDate, today.minusDays(6))
                        .le(FinanceReconciliationDay::getReconDate, today)
                        .orderByAsc(FinanceReconciliationDay::getReconDate));
        for (FinanceReconciliationDay row : rows) {
            FinanceReconciliationDayResult dayResult = new FinanceReconciliationDayResult();
            dayResult.setDate(String.valueOf(row.getReconDate()));
            dayResult.setNetFlow(ObjectUtil.defaultIfNull(row.getAccountBalance(), BigDecimal.ZERO));
            dayResult.setSysBalance(ObjectUtil.defaultIfNull(row.getSysBalance(), BigDecimal.ZERO));
            dayResult.setDiff(ObjectUtil.defaultIfNull(row.getDiffAmount(), BigDecimal.ZERO));
            dayResult.setStatus("BALANCED".equals(row.getStatus()) ? "balanced" : "unbalanced");
            dayResult.setTime(row.getUpdateTime() == null ? null : DateUtil.formatDateTime(row.getUpdateTime()));
            days.add(dayResult);
        }
        long diffCount = rows.stream().filter(row -> !"BALANCED".equals(row.getStatus())).count();
        long pendingDiffCount = financeReconciliationDiffService.count(
                new LambdaQueryWrapper<FinanceReconciliationDiff>().eq(FinanceReconciliationDiff::getStatus, "PENDING"));
        result.setDays(days);
        FinanceReconciliationDay todayRow = rows.stream()
                .filter(row -> today.equals(row.getReconDate())).findFirst().orElse(null);
        result.setTodayBalanced(todayRow != null && "BALANCED".equals(todayRow.getStatus()));
		result.setTodayDiffAmount(todayRow == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(todayRow.getDiffAmount(), BigDecimal.ZERO));
		FinanceReconciliationDay yesterdayRow = financeReconciliationDayService.getOne(
				new LambdaQueryWrapper<FinanceReconciliationDay>().eq(FinanceReconciliationDay::getReconDate, today.minusDays(1)), false);
		result.setYesterdayBalanced(yesterdayRow != null && "BALANCED".equals(yesterdayRow.getStatus()));
		result.setYesterdayDiffAmount(yesterdayRow == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(yesterdayRow.getDiffAmount(), BigDecimal.ZERO));
		List<FinanceReconciliationDay> monthRows = financeReconciliationDayService.list(
				new LambdaQueryWrapper<FinanceReconciliationDay>().ge(FinanceReconciliationDay::getReconDate, today.withDayOfMonth(1)).le(FinanceReconciliationDay::getReconDate, today));
		result.setMonthAbnormalCount(monthRows.stream().filter(row -> !"BALANCED".equals(row.getStatus())).count());
		result.setMonthHandledCount(financeReconciliationDiffService.count(new LambdaQueryWrapper<FinanceReconciliationDiff>()
				.eq(FinanceReconciliationDiff::getStatus, "HANDLED").ge(FinanceReconciliationDiff::getUpdateTime, DateUtil.beginOfMonth(new Date()))));
        result.setRecentDiffCount(diffCount);
        result.setPendingDiffCount(pendingDiffCount);
        return result;
    }

    @Override
    public List<FinanceReportItemResult> reportList() {
        String payload = financeStatsService.getFreshPayload(STATS_REPORT_LIST);
        if (StrUtil.isNotBlank(payload)) {
            try {
                return JSONUtil.toList(payload, FinanceReportItemResult.class);
            } catch (Exception ignored) {
                // 历史统计格式不兼容时自动重建。
            }
        }
        List<FinanceReportItemResult> list = new ArrayList<>();
        list.add(report("cash", "提现汇总报表", FinanceUserCash.class));
        list.add(report("revenue", "入账汇总报表", ShopOrderAllocDetail.class));
        list.add(report("balance", "余额流水报表", MemberBalanceLog.class));
        list.add(report("recharge", "充值汇总报表", FinanceRechargeOrder.class));
        financeStatsService.savePayload(STATS_REPORT_LIST, JSONUtil.toJsonStr(list), 900, "财务报表目录");
        return list;
    }

    @Override
    public FinanceRedPacketSummaryResult redPacketSummary() {
        return cachedResult(STATS_RED_PACKET, 300, FinanceRedPacketSummaryResult.class,
                this::redPacketSummaryLive, "红包财务汇总");
    }

    private FinanceRedPacketSummaryResult redPacketSummaryLive() {
        FinanceRedPacketSummaryResult result = new FinanceRedPacketSummaryResult();
        SignInPoolAggResult agg = signInApi.poolAggregate();
        BigDecimal poolTotal = ObjectUtil.defaultIfNull(agg == null ? null : agg.getPoolTotal(), BigDecimal.ZERO);
        BigDecimal drawn = ObjectUtil.defaultIfNull(agg == null ? null : agg.getDrawn(), BigDecimal.ZERO);
        long totalTimes = ObjectUtil.defaultIfNull(agg == null ? null : agg.getTotalTimes(), 0L);
        long drawnTimes = ObjectUtil.defaultIfNull(agg == null ? null : agg.getDrawnTimes(), 0L);
        result.setPoolTotal(poolTotal);
        result.setTotalDrawTimes(totalTimes);
        result.setTotalDrawn(drawn);
        result.setTotalCount(drawnTimes);
        result.setRemainAmount(poolTotal.subtract(drawn));
        result.setRemainDrawTimes(Math.max(0L, totalTimes - drawnTimes));
        result.setMonthDrawn(sumRewardAmount(monthStart(), monthEnd()));
        result.setMonthCount(countReward(monthStart(), monthEnd()));
        result.setTodayDrawn(sumRewardAmount(dayStart(), dayEnd()));
        result.setTodayCount(countReward(dayStart(), dayEnd()));
        return result;
    }

    @Override
    public FinanceRiskSummaryResult riskSummary() {
        return cachedResult(STATS_RISK, 120, FinanceRiskSummaryResult.class,
                this::riskSummaryLive, "财务风控汇总");
    }

    private FinanceRiskSummaryResult riskSummaryLive() {
        long pending = financeRiskAlertService.count(new LambdaQueryWrapper<FinanceRiskAlert>()
                .eq(FinanceRiskAlert::getStatus, FinanceRiskAlertStatusEnum.PENDING.getValue()));
        long high = financeRiskAlertService.count(new LambdaQueryWrapper<FinanceRiskAlert>()
                .eq(FinanceRiskAlert::getStatus, FinanceRiskAlertStatusEnum.PENDING.getValue())
                .eq(FinanceRiskAlert::getLevel, "high"));
        long blacklistCount = memberUserBlacklistMapper.selectCount(null);
        long todayBlacklist = memberUserBlacklistMapper.selectCount(new LambdaQueryWrapper<MemberUserBlacklist>()
                .ge(MemberUserBlacklist::getCreateTime, dayStart())
                .le(MemberUserBlacklist::getCreateTime, dayEnd()));

        FinanceRiskSummaryResult result = new FinanceRiskSummaryResult();
		result.setTotalCount(financeRiskAlertService.count());
		result.setProcessingCount(0L);
		result.setHandledCount(financeRiskAlertService.count(new LambdaQueryWrapper<FinanceRiskAlert>()
				.eq(FinanceRiskAlert::getStatus, FinanceRiskAlertStatusEnum.HANDLED.getValue())));
        result.setPendingCount(pending);
        result.setHighCount(high);
        result.setBlacklistCount(blacklistCount);
        result.setTodayBlacklistCount(todayBlacklist);
        result.setAlerts(buildPersistedRiskAlerts());
        return result;
    }

    private <T> T cachedResult(String statKey, long ttlSeconds, Class<T> resultType,
                               Supplier<T> loader, String remark) {
        String payload = financeStatsService.getFreshPayload(statKey);
        if (StrUtil.isNotBlank(payload)) {
            try {
                return JSONUtil.toBean(payload, resultType);
            } catch (Exception ignored) {
                // 历史统计格式不兼容时自动重建。
            }
        }
        T result = loader.get();
        financeStatsService.savePayload(statKey, JSONUtil.toJsonStr(result), ttlSeconds, remark);
        return result;
    }

    @Override
    public Page<FinanceRedPacketOrderView> redPacketOrderPage(FinanceRedPacketOrderPageParam pageParam) {
        SignInPackageQueryParam query = new SignInPackageQueryParam();
        if (pageParam.getUserId() != null) {
            Long resolvedUid = memberProfileApi.resolveForFilterLong(pageParam.getUserId());
            query.setUserId(resolvedUid);
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStatus())) {
            query.setStatus(pageParam.getStatus());
        }
        if (ObjectUtil.isNotEmpty(pageParam.getStartDate())) {
            query.setCreateTimeFrom(DateUtil.beginOfDay(DateUtil.parseDate(pageParam.getStartDate())));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getEndDate())) {
            query.setCreateTimeTo(DateUtil.endOfDay(DateUtil.parseDate(pageParam.getEndDate())));
        }
        if (ObjectUtil.isNotEmpty(pageParam.getRoleCode())) {
            LambdaQueryWrapper<MemberUserExt> roleWrapper = new LambdaQueryWrapper<>();
            if ("USER".equals(pageParam.getRoleCode())) {
                roleWrapper.and(wrapper -> wrapper.isNull(MemberUserExt::getIdentityTag)
                        .or().eq(MemberUserExt::getIdentityTag, ""));
            } else {
                roleWrapper.eq(MemberUserExt::getIdentityTag, pageParam.getRoleCode());
            }
            List<Long> roleUserIds = memberUserExtMapper.selectList(roleWrapper).stream()
                    .map(MemberUserExt::getId).collect(Collectors.toList());
            query.setUserIds(roleUserIds.isEmpty() ? List.of(-1L) : roleUserIds);
        }
        Page<?> defaultPage = CommonPageRequest.defaultPage();
        query.setCurrent(defaultPage.getCurrent());
        query.setSize(defaultPage.getSize());
        Page<MemberFirstOrderSign> signPage = signInApi.pagePackages(query);
        List<Long> userIds = signPage.getRecords().stream()
                .map(MemberFirstOrderSign::getUserId)
                .filter(ObjectUtil::isNotEmpty)
                .distinct()
                .collect(Collectors.toList());
        Map<Long, MemberClientUser> userMap = loadUserMap(userIds);
        Map<String, MemberUserExt> userExtMap = memberUserExtMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(e -> String.valueOf(e.getId()), Function.identity(), (a, b) -> a));
        List<Long> orderIds = signPage.getRecords().stream()
                .map(MemberFirstOrderSign::getOrderId)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, ShopOrder> orderMap = CollUtil.isEmpty(orderIds)
                ? Collections.emptyMap()
                : CollUtil.emptyIfNull(orderApi.listByIds(orderIds)).stream()
                .filter(order -> order != null && order.getId() != null)
                .collect(Collectors.toMap(order -> String.valueOf(order.getId()), Function.identity(), (a, b) -> a));
        Page<FinanceRedPacketOrderView> result = new Page<>(signPage.getCurrent(), signPage.getSize(), signPage.getTotal());
        result.setRecords(signPage.getRecords().stream().map(sign -> {
            FinanceRedPacketOrderView view = new FinanceRedPacketOrderView();
            view.setId(sign.getId());
            view.setUserId(sign.getUserId());
            view.setOrderId(sign.getOrderId());
            ShopOrder order = sign.getOrderId() == null ? null : orderMap.get(String.valueOf(sign.getOrderId()));
            view.setOrderNo(order == null ? (sign.getOrderId() == null ? null : String.valueOf(sign.getOrderId())) : order.getOrderNo());
            view.setOrderAmount(order == null ? BigDecimal.ZERO
                    : ObjectUtil.defaultIfNull(order.getTotalAmount(), BigDecimal.ZERO));
            view.setProductId(sign.getProductId());
            view.setTotalSignTimes(sign.getTotalSignTimes());
            view.setSignedTimes(sign.getSignedTimes());
            BigDecimal totalBalance = ObjectUtil.defaultIfNull(sign.getTotalBalanceAmount(), BigDecimal.ZERO);
            BigDecimal grantedBalance = ObjectUtil.defaultIfNull(sign.getGrantedBalance(), BigDecimal.ZERO);
            view.setTotalBalanceAmount(totalBalance);
            view.setGrantedBalance(grantedBalance);
            view.setGrantedAmount(vip.ql.signin.api.support.LotteryCreditSupport.grantedTotal(
                    sign.getGrantedBalance(), sign.getGrantedSubsidy(), sign.getGrantedCommission()));
            view.setRemainBalance(vip.ql.signin.api.support.LotteryCreditSupport.remainPool(sign));
            view.setStatus(sign.getStatus());
            view.setCreateTime(sign.getCreateTime());
            MemberUserExt userExt = userExtMap.get(sign.getUserId() == null ? null : String.valueOf(sign.getUserId()));
            view.setIdentityTagName(userExt == null ? "-" : identityLabel(userExt.getIdentityTag()));
            MemberBalanceLogQueryParam lastDrawQuery = new MemberBalanceLogQueryParam();
            lastDrawQuery.setUserId(sign.getUserId());
            lastDrawQuery.setScene(MemberBalanceSceneEnum.REWARD.getValue());
            if (sign.getId() != null) {
                lastDrawQuery.setSignPackageId(sign.getId());
            } else if (sign.getOrderId() != null) {
                lastDrawQuery.setOrderId(sign.getOrderId());
            }
            Date lastDrawTime = toDate(memberWalletApi.lastBalanceLogTime(lastDrawQuery));
            if (sign.getId() != null) {
                MemberBalanceLogQueryParam subsidyQuery = new MemberBalanceLogQueryParam();
                subsidyQuery.setUserId(sign.getUserId());
                subsidyQuery.setScene(MemberSubsidySceneEnum.LOTTERY_GRANT.getValue());
                subsidyQuery.setSignPackageId(sign.getId());
                lastDrawTime = laterDate(lastDrawTime, toDate(memberWalletApi.lastSubsidyLogTime(subsidyQuery)));
                List<ShopOrderAllocDetail> lotteryDraws = CollUtil.emptyIfNull(
                        orderApi.listFirstOrderLotteryAllocs(
                                sign.getUserId(),
                                sign.getId() == null ? List.of() : List.of(sign.getId()),
                                null, null));
                for (ShopOrderAllocDetail lotteryDraw : lotteryDraws) {
                    lastDrawTime = laterDate(lastDrawTime, lotteryDraw.getCreateTime());
                }
            }
            view.setLastDrawTime(lastDrawTime);
            view.setExperienceSeq(sign.getExperienceSeq());
            view.setLotteryAccount(sign.getLotteryAccount());
            view.setActualAccount(sign.getActualAccount());
            view.setSubsidyRatioSnapshot(sign.getSubsidyRatioSnapshot());
            view.setUnitPayAmount(sign.getUnitPayAmount());
            MemberClientUser user = userMap.get(sign.getUserId() == null ? null : Long.valueOf(sign.getUserId()));
            if (user != null) {
                view.setCid(user.getCid());
                view.setUserName(StrUtil.blankToDefault(user.getName(), user.getNickname()));
            }
            return view;
        }).collect(Collectors.toList()));
        return result;
    }

    private static Date laterDate(Date left, Date right) {
        if (left == null) {
            return right;
        }
        if (right == null) {
            return left;
        }
        return left.after(right) ? left : right;
    }

    private List<FinanceRiskAlertView> buildPersistedRiskAlerts() {
        List<FinanceRiskAlert> rows = financeRiskAlertService.list(new LambdaQueryWrapper<FinanceRiskAlert>()
                .eq(FinanceRiskAlert::getStatus, FinanceRiskAlertStatusEnum.PENDING.getValue())
                .orderByDesc(FinanceRiskAlert::getCreateTime)
                .last("LIMIT 20"));
        Map<Long, MemberClientUser> userMap = loadUserMap(rows.stream().map(FinanceRiskAlert::getUserId).collect(Collectors.toList()));
        List<FinanceRiskAlertView> alerts = new ArrayList<>();
        for (FinanceRiskAlert row : rows) {
            FinanceRiskAlertView alert = new FinanceRiskAlertView();
            alert.setId(row.getId());
            MemberClientUser user = userMap.get(row.getUserId());
            alert.setUser(user != null ? StrUtil.blankToDefault(user.getNickname(), user.getName()) : (row.getUserId() == null ? null : String.valueOf(row.getUserId())));
            alert.setType(StrUtil.blankToDefault(row.getTitle(), row.getSourceType()));
            alert.setTime(DateUtil.formatDateTime(row.getCreateTime()));
            alert.setLevel(row.getLevel());
            alert.setStatus("pending");
            alerts.add(alert);
        }
        return alerts;
    }

    private List<FinanceRiskAlertView> buildAlerts(FinanceUserCashSummaryResult cashSummary) {
        return buildPersistedRiskAlerts();
    }

    private FinanceReportItemResult report(String id, String name, Class<?> entityClass) {
        FinanceReportItemResult item = new FinanceReportItemResult();
        item.setId(id);
        item.setName(name);
        Map<String, Object> map;
        if (entityClass == FinanceUserCash.class) {
            map = financeUserCashService.getMap(new QueryWrapper<FinanceUserCash>().select("MAX(create_time) AS lastTime", "COUNT(1) AS cnt"));
        } else if (entityClass == ShopOrderAllocDetail.class) {
            map = orderApi.allocDetailTableStats();
        } else if (entityClass == MemberBalanceLog.class) {
            MemberLogTableStats stats = memberWalletApi.balanceLogTableStats();
            map = new HashMap<>();
            map.put("lastTime", stats == null || stats.getLastTimeMillis() == null ? null : new Date(stats.getLastTimeMillis()));
            map.put("cnt", stats == null ? 0L : stats.getCount());
        } else {
            map = financeRechargeOrderService.getMap(new QueryWrapper<FinanceRechargeOrder>().select("MAX(create_time) AS lastTime", "COUNT(1) AS cnt"));
        }
        Object lastTime = map != null ? map.get("lastTime") : null;
        item.setLastRun(formatLastRun(lastTime));
        Object cnt = map != null ? map.get("cnt") : 0;
        item.setRecordCount(cnt instanceof Number ? ((Number) cnt).longValue() : 0L);
        return item;
    }

    private List<FinanceFundDrillUserResult> usersFromRoleAccount(String roleCode, boolean frozen, String keyword,
                                                                  Date start, Date end) {
        LambdaQueryWrapper<FinanceRoleAccount> qw = new LambdaQueryWrapper<FinanceRoleAccount>()
                .eq(FinanceRoleAccount::getBeneficiaryCode, roleCode);
        if (StrUtil.isNotBlank(keyword)) {
            qw.eq(FinanceRoleAccount::getUserId, keyword);
        }
        Set<String> activeUserIds = null;
        if (start != null || end != null) {
            activeUserIds = roleFlowUserIds(roleCode, start, end);
            if (activeUserIds.isEmpty()) {
                return Collections.emptyList();
            }
            qw.in(FinanceRoleAccount::getUserId, activeUserIds);
        }
        List<FinanceFundDrillUserResult> list = new ArrayList<>();
        for (FinanceRoleAccount a : financeRoleAccountService.list(qw)) {
            BigDecimal amount = frozen
                    ? ObjectUtil.defaultIfNull(a.getFrozenBalance(), BigDecimal.ZERO)
                    : ObjectUtil.defaultIfNull(a.getBalance(), BigDecimal.ZERO);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            FinanceFundDrillUserResult u = new FinanceFundDrillUserResult();
            u.setUserId(a.getUserId());
            u.setRoleName(beneficiaryLabel(roleCode));
            u.setAmount(amount);
            list.add(u);
        }
        return list;
    }

    private Set<String> roleFlowUserIds(String roleCode, Date start, Date end) {
        List<Long> accountIds = financeRoleAccountService.list(new LambdaQueryWrapper<FinanceRoleAccount>()
                        .select(FinanceRoleAccount::getId)
                        .eq(FinanceRoleAccount::getBeneficiaryCode, roleCode))
                .stream().map(FinanceRoleAccount::getId).filter(java.util.Objects::nonNull).distinct().toList();
        if (accountIds.isEmpty()) {
            return Collections.emptySet();
        }
        LambdaQueryWrapper<FinanceRoleFlow> qw = new LambdaQueryWrapper<FinanceRoleFlow>()
                .select(FinanceRoleFlow::getUserId)
                .in(FinanceRoleFlow::getAccountId, accountIds);
        if (start != null) {
            qw.ge(FinanceRoleFlow::getCreateTime, start);
        }
        if (end != null) {
            qw.le(FinanceRoleFlow::getCreateTime, end);
        }
        return financeRoleFlowService.list(qw).stream()
                .map(FinanceRoleFlow::getUserId)
                .filter(java.util.Objects::nonNull)
                .map(String::valueOf)
                .collect(Collectors.toSet());
    }

    private List<FinanceFundDrillUserResult> usersFromPending(String roleCode, String keyword, Date start, Date end) {
        List<ShopOrderAllocDetail> details = orderApi.listPendingAllocDetailsByRoleCode(roleCode);
        Map<Long, BigDecimal> amountMap = details.stream()
                .filter(d -> d.getBeneficiaryUserId() != null)
                .filter(d -> StrUtil.isBlank(keyword) || keyword.equals(String.valueOf(d.getBeneficiaryUserId())))
                .filter(d -> inDateRange(d.getCreateTime(), start, end))
                .collect(Collectors.groupingBy(ShopOrderAllocDetail::getBeneficiaryUserId,
                        Collectors.reducing(BigDecimal.ZERO,
                                d -> ObjectUtil.defaultIfNull(d.getAllocAmount(), BigDecimal.ZERO), BigDecimal::add)));
        List<FinanceFundDrillUserResult> list = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> e : amountMap.entrySet()) {
            if (e.getValue().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            FinanceFundDrillUserResult u = new FinanceFundDrillUserResult();
            u.setUserId(e.getKey());
            u.setRoleName(beneficiaryLabel(roleCode));
            u.setAmount(e.getValue());
            list.add(u);
        }
        return list;
    }

    private List<FinanceFundDrillUserResult> usersFromBalance(String roleCode, String keyword, Date start, Date end) {
        LambdaQueryWrapper<MemberUserExt> qw = new LambdaQueryWrapper<MemberUserExt>()
                .gt(MemberUserExt::getBalance, BigDecimal.ZERO)
                .select(MemberUserExt::getId, MemberUserExt::getBalance, MemberUserExt::getIdentityTag);
        if ("UNKNOWN".equals(roleCode)) {
            qw.and(w -> w.isNull(MemberUserExt::getIdentityTag).or().eq(MemberUserExt::getIdentityTag, ""));
        } else {
            qw.eq(MemberUserExt::getIdentityTag, roleCode);
        }
        if (StrUtil.isNotBlank(keyword)) {
            qw.eq(MemberUserExt::getId, keyword);
        }
        if (start != null || end != null) {
            Set<String> activeIds = balanceLogUserIds(start, end);
            if (activeIds.isEmpty()) {
                return Collections.emptyList();
            }
            qw.in(MemberUserExt::getId, activeIds);
        }
        return memberUserExtMapper.selectList(qw).stream().map(ext -> {
            FinanceFundDrillUserResult u = new FinanceFundDrillUserResult();
            u.setUserId(ext.getId());
            u.setRoleName(identityLabel(roleCode));
            u.setAmount(ObjectUtil.defaultIfNull(ext.getBalance(), BigDecimal.ZERO));
            return u;
        }).collect(Collectors.toList());
    }

    private Set<String> balanceLogUserIds(Date start, Date end) {
        return new HashSet<>(memberWalletApi.listBalanceLogUserIds(
                start == null ? null : start.getTime(), end == null ? null : end.getTime()));
    }

    private List<FinanceFundDrillUserResult> usersFromDebt(String roleCode, String keyword, Date start, Date end) {
        LambdaQueryWrapper<FinanceDebt> debtQw = new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.UNPAID.getValue());
        if (StrUtil.isNotBlank(keyword)) {
            debtQw.eq(FinanceDebt::getUserId, keyword);
        }
        if (start != null) {
            debtQw.ge(FinanceDebt::getCreateTime, start);
        }
        if (end != null) {
            debtQw.le(FinanceDebt::getCreateTime, end);
        }
        List<FinanceDebt> debts = financeDebtService.list(debtQw);
        if (ObjectUtil.isEmpty(debts)) {
            return Collections.emptyList();
        }
        Map<Long, BigDecimal> debtByUser = debts.stream().collect(Collectors.groupingBy(FinanceDebt::getUserId,
                Collectors.reducing(BigDecimal.ZERO,
                        d -> ObjectUtil.defaultIfNull(d.getDebtAmount(), BigDecimal.ZERO), BigDecimal::add)));
        Map<String, MemberUserExt> extMap = memberUserExtMapper.selectBatchIds(new ArrayList<>(debtByUser.keySet())).stream()
                .collect(Collectors.toMap(e -> String.valueOf(e.getId()), Function.identity(), (a, b) -> a));
        List<FinanceFundDrillUserResult> list = new ArrayList<>();
        for (Map.Entry<Long, BigDecimal> e : debtByUser.entrySet()) {
            MemberUserExt ext = extMap.get(String.valueOf(e.getKey()));
            String tag = ext != null && StrUtil.isNotBlank(ext.getIdentityTag()) ? ext.getIdentityTag() : "UNKNOWN";
            if (StrUtil.isNotBlank(roleCode) && !roleCode.equals(tag)) {
                continue;
            }
            FinanceFundDrillUserResult u = new FinanceFundDrillUserResult();
            u.setUserId(e.getKey());
            u.setRoleName(identityLabel(StrUtil.blankToDefault(roleCode, tag)));
            u.setAmount(e.getValue());
            list.add(u);
        }
        return list;
    }

    private List<FinanceFundDrillUserResult> usersFromRedPacket(String roleCode, String keyword, Date start, Date end) {
        if ("__NO_MATCH__".equals(keyword)) {
            return List.of();
        }
        String account = redPacketRoleAccount(roleCode);
        SignInPackageQueryParam query = new SignInPackageQueryParam();
        query.setAccount(account);
        query.setReceiptTimeFrom(start);
        query.setReceiptTimeTo(end);
        if (StrUtil.isNotBlank(keyword)) {
            query.setUserId(Long.valueOf(keyword));
        }
        List<FinanceFundDrillUserResult> list = new ArrayList<>();
        for (SignInReceivedUserStat stat : CollUtil.emptyIfNull(signInApi.sumReceivedByUser(query))) {
            if (stat.getUserId() == null || stat.getAmount() == null
                    || stat.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            FinanceFundDrillUserResult u = new FinanceFundDrillUserResult();
            u.setUserId(stat.getUserId());
            u.setRoleName(FinanceRedPacketAccountSupport.labelOf(account));
            u.setAmount(stat.getAmount());
            list.add(u);
        }
        return list;
    }

    private List<FinanceFundDrillOrderResult> ordersFromRedPacket(Long userId, String roleCode, Date start, Date end) {
        String account = redPacketRoleAccount(roleCode);
        SignInPackageQueryParam query = new SignInPackageQueryParam();
        query.setUserId(userId);
        List<FinanceFundDrillOrderResult> orders = new ArrayList<>();
        for (MemberFirstOrderSign sign : filterReceivedSigns(
                nonCancelledSigns(signInApi.listPackages(query)), start, end)) {
            if (sign.getUserId() == null || !account.equals(FinanceRedPacketAccountSupport.accountOf(sign))) {
                continue;
            }
            FinanceFundDrillOrderResult order = new FinanceFundDrillOrderResult();
            order.setOrderNo(sign.getOrderId() == null ? "" : String.valueOf(sign.getOrderId()));
            order.setBizTime(sign.getCreateTime());
            order.setType(FinanceRedPacketAccountSupport.labelOf(account));
            order.setOrderCategory("体验订单");
            order.setAmount(ObjectUtil.defaultIfNull(sign.getTotalBalanceAmount(), BigDecimal.ZERO));
            order.setAllocAmount(order.getAmount());
            orders.add(order);
        }
        return orders;
    }

    /** 下钻角色：balance / subsidy / commission。旧的整池角色仍落到余额。 */
    private static String redPacketRoleAccount(String roleCode) {
        String code = StrUtil.blankToDefault(roleCode, "").trim().toLowerCase(Locale.ROOT);
        return switch (code) {
            case "subsidy" -> "SUBSIDY";
            case "commission" -> "COMMISSION";
            default -> "BALANCE";
        };
    }

    private List<FinanceFundDrillUserResult> usersFromPlatform(String roleCode, String keyword) {
        Map<Long, BigDecimal> amountMap;
        String roleName;
        if ("recharge".equals(roleCode)) {
            roleName = "充值收入";
            LambdaQueryWrapper<FinanceRechargeOrder> qw = new LambdaQueryWrapper<FinanceRechargeOrder>()
                    .eq(FinanceRechargeOrder::getPayStatus, PAY_STATUS_PAID);
            if (StrUtil.isNotBlank(keyword)) {
                qw.eq(FinanceRechargeOrder::getUserId, Long.valueOf(keyword));
            }
            amountMap = financeRechargeOrderService.list(qw).stream()
                    .filter(item -> item.getUserId() != null)
                    .collect(Collectors.groupingBy(FinanceRechargeOrder::getUserId,
                            Collectors.reducing(BigDecimal.ZERO,
                                    item -> ObjectUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO), BigDecimal::add)));
        } else if ("serviceFee".equals(roleCode)) {
            roleName = "提现手续费";
            LambdaQueryWrapper<FinanceUserCash> qw = new LambdaQueryWrapper<FinanceUserCash>()
                    .eq(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.APPROVED.getValue())
                    .eq(FinanceUserCash::getPayStatus, FinanceCashPayStatusEnum.COMPLETED.getValue());
            if (StrUtil.isNotBlank(keyword)) {
                qw.eq(FinanceUserCash::getUserId, Long.valueOf(keyword));
            }
            amountMap = financeUserCashService.list(qw).stream()
                    .filter(item -> item.getUserId() != null)
                    .collect(Collectors.groupingBy(FinanceUserCash::getUserId,
                            Collectors.reducing(BigDecimal.ZERO,
                                    item -> ObjectUtil.defaultIfNull(item.getServiceFee(), BigDecimal.ZERO), BigDecimal::add)));
        } else {
            throw new CommonException("不支持的平台留存类型：{}", roleCode);
        }
        return amountMap.entrySet().stream().map(entry -> {
            FinanceFundDrillUserResult user = new FinanceFundDrillUserResult();
            user.setUserId(entry.getKey());
            user.setRoleName(roleName);
            user.setAmount(entry.getValue());
            return user;
        }).collect(Collectors.toList());
    }

    private boolean inDateRange(Date time, Date start, Date end) {
        if (start == null && end == null) {
            return true;
        }
        if (time == null) {
            return false;
        }
        if (start != null && time.before(start)) {
            return false;
        }
        if (end != null && time.after(end)) {
            return false;
        }
        return true;
    }

    private void fillUserNickNames(List<FinanceFundDrillUserResult> users) {
        List<Long> ids = users.stream().map(FinanceFundDrillUserResult::getUserId)
                .filter(java.util.Objects::nonNull).distinct().collect(Collectors.toList());
        Map<Long, MemberClientUser> map = loadUserMap(ids);
        for (FinanceFundDrillUserResult u : users) {
            MemberClientUser user = map.get(u.getUserId());
            if (user != null) {
                u.setNickName(StrUtil.blankToDefault(user.getNickname(), user.getName()));
                u.setCid(user.getCid());
            }
        }
    }

    private void fillWithdrawn(List<FinanceFundDrillUserResult> users, Date start, Date end) {
        List<Long> ids = users.stream().map(FinanceFundDrillUserResult::getUserId)
                .filter(java.util.Objects::nonNull).distinct().collect(Collectors.toList());
        if (ObjectUtil.isEmpty(ids)) {
            return;
        }
        Map<Long, BigDecimal> withdrawnMap = new HashMap<>();
        // 分批聚合，避免超大 IN + 全量实体加载
        int batchSize = 500;
        for (int i = 0; i < ids.size(); i += batchSize) {
            List<Long> batch = ids.subList(i, Math.min(i + batchSize, ids.size()));
            QueryWrapper<FinanceUserCash> qw = new QueryWrapper<FinanceUserCash>()
                    .select("user_id AS userId", "IFNULL(SUM(money), 0) AS total")
                    .in("user_id", batch)
                    .eq("apply_status", FinanceCashApplyStatusEnum.APPROVED.getValue())
                    .groupBy("user_id");
            if (start != null) {
                qw.ge("create_time", start);
            }
            if (end != null) {
                qw.le("create_time", end);
            }
            for (Map<String, Object> row : financeUserCashService.listMaps(qw)) {
                Object rawUid = row.get("userId") != null ? row.get("userId") : row.get("user_id");
                if (rawUid == null) {
                    continue;
                }
                Long userId = Long.valueOf(String.valueOf(rawUid));
                withdrawnMap.put(userId, toBigDecimal(row.get("total")));
            }
        }
        for (FinanceFundDrillUserResult u : users) {
            u.setWithdrawn(withdrawnMap.getOrDefault(u.getUserId(), BigDecimal.ZERO));
        }
    }

    private List<FinanceFundDrillOrderResult> ordersFromRoleFlow(Long userId, Date start, Date end) {
        LambdaQueryWrapper<FinanceRoleFlow> qw = new LambdaQueryWrapper<FinanceRoleFlow>()
                .eq(FinanceRoleFlow::getUserId, userId);
        if (start != null) {
            qw.ge(FinanceRoleFlow::getCreateTime, start);
        }
        if (end != null) {
            qw.le(FinanceRoleFlow::getCreateTime, end);
        }
        return financeRoleFlowService.list(qw).stream().map(f -> {
            FinanceFundDrillOrderResult o = new FinanceFundDrillOrderResult();
            o.setOrderNo(StrUtil.blankToDefault(f.getBizId(), f.getId() == null ? null : String.valueOf(f.getId())));
            o.setBizTime(f.getCreateTime());
            o.setType(StrUtil.blankToDefault(f.getScene(), f.getBizType()));
            o.setOrderCategory(orderCategoryOf(o.getType()));
            o.setAmount(ObjectUtil.defaultIfNull(f.getAmount(), BigDecimal.ZERO).abs());
            o.setAllocAmount(ObjectUtil.defaultIfNull(f.getAmount(), BigDecimal.ZERO));
            return o;
        }).collect(Collectors.toList());
    }

    private List<FinanceFundDrillOrderResult> ordersFromPending(Long userId, String roleCode, Date start, Date end) {
        Long userIdLong = userId == null ? null : userId;
        return orderApi.listPendingAllocDetailsForUser(userIdLong, roleCode, start, end).stream().map(d -> {
            FinanceFundDrillOrderResult o = new FinanceFundDrillOrderResult();
            o.setOrderNo(StrUtil.blankToDefault(d.getOrderNo(),
                    d.getOrderId() == null ? null : String.valueOf(d.getOrderId())));
            o.setBizTime(d.getCreateTime());
            o.setType(StrUtil.blankToDefault(d.getRoleCode(), "待入账分佣"));
            o.setOrderCategory("商城订单");
            o.setAmount(ObjectUtil.defaultIfNull(d.getAllocAmount(), BigDecimal.ZERO));
            o.setAllocAmount(ObjectUtil.defaultIfNull(d.getAllocAmount(), BigDecimal.ZERO));
            return o;
        }).collect(Collectors.toList());
    }

    private List<FinanceFundDrillOrderResult> ordersFromBalanceLog(Long userId, Date start, Date end, String pool) {
        MemberBalanceLogQueryParam query = rangeLogQuery(start, end);
        query.setUserId(userId);
        if ("redpacket".equals(pool)) {
            query.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        }
        return memberWalletApi.listBalanceLogs(query).stream()
                .filter(l -> !MemberBalanceSceneEnum.WITHDRAW_CONFIRM.getValue().equals(l.getScene()))
                .map(l -> {
            FinanceFundDrillOrderResult o = new FinanceFundDrillOrderResult();
            o.setOrderNo(StrUtil.blankToDefault(l.getOrderNo(), StrUtil.blankToDefault(l.getOrderId() == null ? null : String.valueOf(l.getOrderId()), l.getId() == null ? null : String.valueOf(l.getId()))));
            o.setBizTime(l.getCreateTime());
            o.setType(sceneLabel(l.getScene()));
            o.setOrderCategory(orderCategoryOf(o.getType()));
            BigDecimal amt = ObjectUtil.defaultIfNull(l.getAmount(), BigDecimal.ZERO);
            o.setAmount(amt.abs());
            o.setAllocAmount(amt);
            return o;
        }).collect(Collectors.toList());
    }

    private List<FinanceFundDrillOrderResult> ordersFromDebt(Long userId, Date start, Date end) {
        LambdaQueryWrapper<FinanceDebt> qw = new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getUserId, userId);
        if (start != null) {
            qw.ge(FinanceDebt::getCreateTime, start);
        }
        if (end != null) {
            qw.le(FinanceDebt::getCreateTime, end);
        }
        return financeDebtService.list(qw).stream().map(d -> {
            FinanceFundDrillOrderResult o = new FinanceFundDrillOrderResult();
            o.setOrderNo(StrUtil.blankToDefault(
                    d.getSourceId() == null ? null : String.valueOf(d.getSourceId()),
                    d.getId() == null ? null : String.valueOf(d.getId())));
            o.setBizTime(d.getCreateTime());
            o.setType(StrUtil.blankToDefault(d.getSourceType(), "欠款"));
            o.setOrderCategory("业务订单");
            o.setAmount(ObjectUtil.defaultIfNull(d.getDebtAmount(), BigDecimal.ZERO));
            o.setAllocAmount(ObjectUtil.defaultIfNull(d.getDebtAmount(), BigDecimal.ZERO));
            return o;
        }).collect(Collectors.toList());
    }

    private List<FinanceFundDrillOrderResult> ordersFromPlatform(Long userId, String roleCode, Date start, Date end) {
        if ("recharge".equals(roleCode)) {
            LambdaQueryWrapper<FinanceRechargeOrder> wrapper = new LambdaQueryWrapper<FinanceRechargeOrder>()
                    .eq(FinanceRechargeOrder::getUserId, userId)
                    .eq(FinanceRechargeOrder::getPayStatus, PAY_STATUS_PAID);
            if (start != null) wrapper.ge(FinanceRechargeOrder::getCreateTime, start);
            if (end != null) wrapper.le(FinanceRechargeOrder::getCreateTime, end);
            return financeRechargeOrderService.list(wrapper).stream().map(item -> {
                FinanceFundDrillOrderResult result = new FinanceFundDrillOrderResult();
                result.setOrderNo(StrUtil.blankToDefault(item.getOrderNo(), item.getId() == null ? null : String.valueOf(item.getId())));
                result.setBizTime(item.getCreateTime());
                result.setType("充值收入");
                result.setOrderCategory("业务订单");
                result.setAmount(ObjectUtil.defaultIfNull(item.getAmount(), BigDecimal.ZERO));
                result.setAllocAmount(result.getAmount());
                return result;
            }).collect(Collectors.toList());
        }
        if ("serviceFee".equals(roleCode)) {
            LambdaQueryWrapper<FinanceUserCash> wrapper = new LambdaQueryWrapper<FinanceUserCash>()
                    .eq(FinanceUserCash::getUserId, userId)
                    .eq(FinanceUserCash::getApplyStatus, FinanceCashApplyStatusEnum.APPROVED.getValue())
                    .eq(FinanceUserCash::getPayStatus, FinanceCashPayStatusEnum.COMPLETED.getValue());
            if (start != null) wrapper.ge(FinanceUserCash::getCreateTime, start);
            if (end != null) wrapper.le(FinanceUserCash::getCreateTime, end);
            return financeUserCashService.list(wrapper).stream().map(item -> {
                FinanceFundDrillOrderResult result = new FinanceFundDrillOrderResult();
                result.setOrderNo(StrUtil.blankToDefault(item.getCashNo(), item.getId() == null ? null : String.valueOf(item.getId())));
                result.setBizTime(item.getCreateTime());
                result.setType("提现手续费");
                result.setOrderCategory("业务订单");
                result.setAmount(ObjectUtil.defaultIfNull(item.getMoney(), BigDecimal.ZERO));
                result.setAllocAmount(ObjectUtil.defaultIfNull(item.getServiceFee(), BigDecimal.ZERO));
                return result;
            }).collect(Collectors.toList());
        }
        throw new CommonException("不支持的平台留存类型：{}", roleCode);
    }

    private String orderCategoryOf(String type) {
        String t = StrUtil.blankToDefault(type, "");
        if (t.contains("订单") || t.contains("配送") || t.contains("仓储") || t.contains("推广") || t.contains("ALLOC") || t.contains("分佣")) {
            return "商城订单";
        }
        return "业务订单";
    }

    private List<FinanceFundDrillRoleResult> groupRoleAccount(String amountField, String basePath) {
        List<FinanceRoleAccount> accounts = financeRoleAccountService.list();
        Map<String, List<FinanceRoleAccount>> grouped = accounts.stream()
                .filter(a -> StrUtil.isNotBlank(a.getBeneficiaryCode()))
                .collect(Collectors.groupingBy(FinanceRoleAccount::getBeneficiaryCode));
        List<FinanceFundDrillRoleResult> roles = new ArrayList<>();
        for (Map.Entry<String, List<FinanceRoleAccount>> e : grouped.entrySet()) {
            BigDecimal amount = e.getValue().stream()
                    .map(a -> "frozenBalance".equals(amountField)
                            ? ObjectUtil.defaultIfNull(a.getFrozenBalance(), BigDecimal.ZERO)
                            : ObjectUtil.defaultIfNull(a.getBalance(), BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            long userCount = e.getValue().stream().map(FinanceRoleAccount::getUserId).filter(java.util.Objects::nonNull).distinct().count();
            roles.add(drillRole(e.getKey(), beneficiaryLabel(e.getKey()), amount, userCount,
                    basePath + "?beneficiaryCode=" + e.getKey()));
        }
        roles.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));
        return roles;
    }

    private List<FinanceFundDrillRoleResult> groupPendingByRole() {
        List<ShopOrderAllocDetail> list = orderApi.listPendingAllocDetails();
        Map<String, List<ShopOrderAllocDetail>> grouped = list.stream()
                .collect(Collectors.groupingBy(d -> StrUtil.blankToDefault(d.getRoleCode(), "UNKNOWN")));
        List<FinanceFundDrillRoleResult> roles = new ArrayList<>();
        for (Map.Entry<String, List<ShopOrderAllocDetail>> e : grouped.entrySet()) {
            BigDecimal amount = e.getValue().stream()
                    .map(d -> ObjectUtil.defaultIfNull(d.getAllocAmount(), BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            long userCount = e.getValue().stream()
                    .map(ShopOrderAllocDetail::getBeneficiaryUserId)
                    .filter(Objects::nonNull)
                    .distinct().count();
            String code = e.getKey();
            roles.add(drillRole(code, beneficiaryLabel(code), amount, userCount, "/finance/revenue"));
        }
        roles.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));
        return roles;
    }

    private List<FinanceFundDrillRoleResult> groupBalanceByIdentity() {
        // 余额池覆盖全部会员，必须在数据库侧聚合；加载完整实体后在 JVM 分组会随会员数线性放大。
        List<Map<String, Object>> rows = memberUserExtMapper.selectMaps(new QueryWrapper<MemberUserExt>()
                .select("COALESCE(NULLIF(identity_tag, ''), 'UNKNOWN') AS role_code",
                        "IFNULL(SUM(balance), 0) AS amount",
                        "COUNT(*) AS user_count")
                .gt("balance", BigDecimal.ZERO)
                .groupBy("COALESCE(NULLIF(identity_tag, ''), 'UNKNOWN')")
                .orderByDesc("amount"));
        return rows.stream().map(row -> {
            String roleCode = StrUtil.blankToDefault(Objects.toString(row.get("role_code"), null), "UNKNOWN");
            Object count = row.get("user_count");
            long userCount = count instanceof Number ? ((Number) count).longValue() : 0L;
            String path = "UNKNOWN".equals(roleCode)
                    ? "/finance/account"
                    : "/finance/account?identityTag=" + roleCode;
            return drillRole(roleCode, identityLabel(roleCode), toBigDecimal(row.get("amount")), userCount, path);
        }).collect(Collectors.toList());
    }

    private List<FinanceFundDrillRoleResult> groupDebtByIdentity() {
        List<FinanceDebt> debts = financeDebtService.list(new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.UNPAID.getValue()));
        if (ObjectUtil.isEmpty(debts)) {
            return Collections.emptyList();
        }
        Map<Long, BigDecimal> debtByUser = debts.stream().collect(Collectors.groupingBy(FinanceDebt::getUserId,
                Collectors.reducing(BigDecimal.ZERO,
                        d -> ObjectUtil.defaultIfNull(d.getDebtAmount(), BigDecimal.ZERO),
                        BigDecimal::add)));
        List<Long> userIds = new ArrayList<>(debtByUser.keySet());
        Map<String, MemberUserExt> extMap = memberUserExtMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(e -> String.valueOf(e.getId()), Function.identity(), (a, b) -> a));
        Map<String, List<Long>> byTag = new HashMap<>();
        Map<String, BigDecimal> amountByTag = new HashMap<>();
        for (Map.Entry<Long, BigDecimal> e : debtByUser.entrySet()) {
            MemberUserExt ext = extMap.get(String.valueOf(e.getKey()));
            String tag = ext != null && StrUtil.isNotBlank(ext.getIdentityTag()) ? ext.getIdentityTag() : "UNKNOWN";
            byTag.computeIfAbsent(tag, k -> new ArrayList<>()).add(e.getKey());
            amountByTag.merge(tag, e.getValue(), BigDecimal::add);
        }
        List<FinanceFundDrillRoleResult> roles = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> e : amountByTag.entrySet()) {
            if (e.getValue().compareTo(BigDecimal.ZERO) <= 0) {
                continue;
            }
            String path = "UNKNOWN".equals(e.getKey())
                    ? "/finance/account"
                    : "/finance/account?identityTag=" + e.getKey();
            roles.add(drillRole(e.getKey(), identityLabel(e.getKey()), e.getValue(),
                    (long) byTag.get(e.getKey()).size(), path));
        }
        roles.sort((a, b) -> b.getAmount().compareTo(a.getAmount()));
        return roles;
    }

    private List<FinanceFundDrillRoleResult> groupPlatformChildren() {
        BigDecimal rechargePaid = safeDecimal("充值收入", this::sumRechargePaid);
        BigDecimal serviceFeeIncome = safeDecimal("提现手续费", this::sumCashServiceFee);
        BigDecimal transferFeeIncome = safeDecimal("转账手续费",
                () -> ObjectUtil.defaultIfNull(memberBalanceTransferMapper.sumSuccessServiceFee(), BigDecimal.ZERO));
        BigDecimal commissionBalanceClawback = safeDecimal("扣佣余额",
                () -> ObjectUtil.defaultIfNull(financeCommissionAdjustMapper.sumBalanceAmount(), BigDecimal.ZERO));
        List<FinanceFundDrillRoleResult> roles = new ArrayList<>();
        if (rechargePaid.compareTo(BigDecimal.ZERO) > 0) {
            roles.add(drillRole("recharge", "充值收入", rechargePaid, 0L, "/finance/incomeExpense"));
        }
        if (serviceFeeIncome.compareTo(BigDecimal.ZERO) > 0) {
            roles.add(drillRole("serviceFee", "提现手续费", serviceFeeIncome, 0L, "/finance/incomeExpense"));
        }
        if (transferFeeIncome.compareTo(BigDecimal.ZERO) > 0) {
            roles.add(drillRole("transferFee", "转账手续费", transferFeeIncome, 0L, "/finance/incomeExpense"));
        }
        if (commissionBalanceClawback.compareTo(BigDecimal.ZERO) > 0) {
            roles.add(drillRole("commissionBalanceClawback", "扣佣余额", commissionBalanceClawback, 0L,
                    "/finance/incomeExpense"));
        }
        return roles;
    }

    private List<FinanceFundDrillRoleResult> groupRedPacket() {
        Map<String, SignInReceivedAccountStat> byAccount = new HashMap<>();
        try {
            for (SignInReceivedAccountStat stat : CollUtil.emptyIfNull(signInApi.sumReceivedByAccount(new SignInPackageQueryParam()))) {
                if (stat != null && StrUtil.isNotBlank(stat.getAccount())) {
                    byAccount.put(stat.getAccount(), stat);
                }
            }
        } catch (Exception ex) {
            log.warn("红包池下钻汇总失败，返回空角色: {}", ex.getMessage());
            return List.of();
        }
        List<FinanceFundDrillRoleResult> roles = new ArrayList<>();
        addRedPacketRole(roles, byAccount, "balance", "BALANCE", "进入余额");
        addRedPacketRole(roles, byAccount, "subsidy", "SUBSIDY", "进入补贴券");
        addRedPacketRole(roles, byAccount, "commission", "COMMISSION", "进入佣金");
        return roles;
    }

    private void addRedPacketRole(List<FinanceFundDrillRoleResult> roles, Map<String, SignInReceivedAccountStat> byAccount,
                                  String roleCode, String account, String name) {
        SignInReceivedAccountStat stat = byAccount.get(account);
        BigDecimal amount = stat == null ? BigDecimal.ZERO : ObjectUtil.defaultIfNull(stat.getAmount(), BigDecimal.ZERO);
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }
        long count = stat.getUserCount() == null ? 0L : stat.getUserCount();
        roles.add(drillRole(roleCode, name, amount, count, "/finance/redPacket"));
    }

    private FinanceFundDrillRoleResult drillRole(String code, String name, BigDecimal amount, Long userCount, String nextPath) {
        FinanceFundDrillRoleResult role = new FinanceFundDrillRoleResult();
        role.setRoleCode(code);
        role.setRoleName(name);
        role.setAmount(ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO));
        role.setUserCount(ObjectUtil.defaultIfNull(userCount, 0L));
        role.setNextPath(nextPath);
        return role;
    }

    private String beneficiaryLabel(String code) {
        if (StrUtil.isBlank(code) || "UNKNOWN".equals(code)) {
            return "全部";
        }
        String allocLabel = ProductAllocRoleEnum.getLabel(code);
        if (StrUtil.isNotBlank(allocLabel) && !allocLabel.equals(code)) {
            return allocLabel;
        }
        String identityLabel = MemberIdentityTagEnum.getLabel(code);
        if (StrUtil.isNotBlank(identityLabel) && !identityLabel.equals(code)) {
            return identityLabel;
        }
        return switch (code) {
            case "providerA" -> "推广商";
            case "providerB" -> "服务商";
            case "deliveryStation" -> "配送站";
            case "deliveryWarehouse" -> "仓储中心";
            case "agentDistrict" -> "区县代理";
            case "agentCity" -> "市级代理";
            case "agentProvince" -> "省级代理";
            case "shareholder" -> "股东";
            case "cofounder" -> "联创";
            case "branch", "branchNation", "citycompany" -> "分公司";
            case "investment" -> "招商服务中心";
            case "custom_stationmaster", "custom_meng" -> "盟主";
            case "custom_waterfactory", "curstom_waterfactory" -> "水厂";
            case "curtom_carrier", "custom_car" -> "承运商";
            default -> code;
        };
    }

    private String identityLabel(String tag) {
        if (StrUtil.isBlank(tag) || "UNKNOWN".equals(tag)) {
            return "全部";
        }
        return StrUtil.blankToDefault(MemberIdentityTagEnum.getLabel(tag), tag);
    }

    private FinancePoolItemResult pool(String key, String name, BigDecimal amount, String color, String path) {
        FinancePoolItemResult item = new FinancePoolItemResult();
        item.setKey(key);
        item.setName(name);
        item.setAmount(ObjectUtil.defaultIfNull(amount, BigDecimal.ZERO));
        item.setColor(color);
        item.setPath(path);
        return item;
    }

    private FinancePlatformPoolChildResult child(String name, BigDecimal amount, BigDecimal total) {
        FinancePlatformPoolChildResult child = new FinancePlatformPoolChildResult();
        child.setName(name);
        child.setAmount(amount);
        child.setPercent(ratio(amount, total));
        return child;
    }

    private BigDecimal ratio(BigDecimal part, BigDecimal total) {
        if (total == null || total.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return part.multiply(new BigDecimal("100")).divide(total, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal sumField(Class<?> entityClass, String column) {
        Map<String, Object> map;
        if (entityClass == MemberUserExt.class) {
            List<Map<String, Object>> maps = memberUserExtMapper.selectMaps(
                    new QueryWrapper<MemberUserExt>().select("IFNULL(SUM(" + column + "), 0) AS total"));
            map = maps == null || maps.isEmpty() ? null : maps.get(0);
        } else {
            map = financeCurrencyAccountService.getMap(new QueryWrapper<FinanceUserCurrencyAccount>().select("IFNULL(SUM(" + column + "), 0) AS total"));
        }
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private BigDecimal sumRoleAccountField(String column) {
        Map<String, Object> map = financeRoleAccountService.getMap(
                new QueryWrapper<FinanceRoleAccount>().select("IFNULL(SUM(" + column + "), 0) AS total"));
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private BigDecimal sumActiveRedPacketRemain() {
        return safeDecimal("红包池",
                () -> ObjectUtil.defaultIfNull(signInApi.sumReceivedTotal(new SignInPackageQueryParam()), BigDecimal.ZERO));
    }

    private BigDecimal safeDecimal(String label, Supplier<BigDecimal> loader) {
        try {
            return ObjectUtil.defaultIfNull(loader.get(), BigDecimal.ZERO);
        } catch (Exception ex) {
            log.warn("驾驶舱{}失败，降级为 0: {}", label, ex.getMessage());
            return BigDecimal.ZERO;
        }
    }

    private long safeLong(String label, Supplier<Long> loader) {
        try {
            Long value = loader.get();
            return value == null ? 0L : value;
        } catch (Exception ex) {
            log.warn("驾驶舱{}失败，降级为 0: {}", label, ex.getMessage());
            return 0L;
        }
    }

    private <T> T safeValue(String label, Supplier<T> fallback, Supplier<T> loader) {
        try {
            T value = loader.get();
            return value != null ? value : fallback.get();
        } catch (Exception ex) {
            log.warn("驾驶舱{}失败，使用降级值: {}", label, ex.getMessage());
            return fallback.get();
        }
    }

    /**
     * 已确认收货的体验签到包。必须带收货时间，避免无条件把签到包表载入内存。
     */
    private List<MemberFirstOrderSign> receivedRedPacketSigns(Date start, Date end) {
        if (start == null || end == null) {
            throw new CommonException("未指定收货时间时不能加载签到包明细");
        }
        List<Long> orderIds = CollUtil.emptyIfNull(orderApi.listCompletedOrdersByReceiptTimeRange(start, end))
                .stream()
                .map(ShopOrder::getId)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        if (orderIds.isEmpty()) {
            return List.of();
        }
        SignInPackageQueryParam query = new SignInPackageQueryParam();
        query.setOrderIds(orderIds);
        return nonCancelledSigns(signInApi.listPackages(query));
    }

    private List<MemberFirstOrderSign> filterReceivedSigns(List<MemberFirstOrderSign> signs, Date start, Date end) {
        List<Long> orderIds = signs.stream()
                .map(MemberFirstOrderSign::getOrderId)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        if (orderIds.isEmpty()) {
            return List.of();
        }
        Map<Long, ShopOrder> orders = CollUtil.emptyIfNull(orderApi.listByIds(orderIds)).stream()
                .filter(order -> order.getId() != null)
                .collect(Collectors.toMap(ShopOrder::getId, order -> order, (a, b) -> a));
        List<MemberFirstOrderSign> received = new ArrayList<>();
        for (MemberFirstOrderSign sign : signs) {
            ShopOrder order = orders.get(sign.getOrderId());
            if (order == null || order.getReceiptTime() == null || !"40".equals(order.getOrderStatus())) {
                continue;
            }
            if (start != null && order.getReceiptTime().before(start)) {
                continue;
            }
            if (end != null && order.getReceiptTime().after(end)) {
                continue;
            }
            received.add(sign);
        }
        return received;
    }

    private static List<MemberFirstOrderSign> nonCancelledSigns(List<MemberFirstOrderSign> signs) {
        return CollUtil.emptyIfNull(signs).stream()
                .filter(sign -> sign != null && !"CANCELLED".equals(sign.getStatus()))
                .collect(Collectors.toList());
    }

    private BigDecimal sumCashServiceFee() {
        QueryWrapper<FinanceUserCash> qw = new QueryWrapper<FinanceUserCash>()
                .select("IFNULL(SUM(service_fee), 0) AS total")
                .eq("apply_status", FinanceCashApplyStatusEnum.APPROVED.getValue())
                .eq("pay_status", FinanceCashPayStatusEnum.COMPLETED.getValue());
        Map<String, Object> map = financeUserCashService.getMap(qw);
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private BigDecimal sumAlloc(String status) {
        return orderApi.sumAllocAmountBySettleStatus(status);
    }

    private BigDecimal sumAllocBetween(Date start, Date end) {
        return orderApi.sumAllocAmountByCreateTimeRange(start, end);
    }

    private BigDecimal sumRechargePaid() {
        QueryWrapper<FinanceRechargeOrder> qw = new QueryWrapper<FinanceRechargeOrder>()
                .select("IFNULL(SUM(amount), 0) AS total")
                .eq("pay_status", PAY_STATUS_PAID);
        Map<String, Object> map = financeRechargeOrderService.getMap(qw);
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private BigDecimal sumRewardAmount(Date start, Date end) {
        MemberBalanceLogQueryParam query = rangeLogQuery(start, end);
        query.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        query.setPositiveAmountOnly(true);
        return ObjectUtil.defaultIfNull(memberWalletApi.sumBalanceLog(query), BigDecimal.ZERO);
    }

    private long countReward(Date start, Date end) {
        MemberBalanceLogQueryParam query = rangeLogQuery(start, end);
        query.setScene(MemberBalanceSceneEnum.REWARD.getValue());
        return memberWalletApi.countBalanceLogs(query);
    }

    private BigDecimal sumBalanceLogPositive(Date start, Date end) {
        MemberBalanceLogQueryParam query = rangeLogQuery(start, end);
        query.setPositiveAmountOnly(true);
        return ObjectUtil.defaultIfNull(memberWalletApi.sumBalanceLog(query), BigDecimal.ZERO);
    }

    private BigDecimal sumBalanceLogAmount(Date start, Date end) {
        return ObjectUtil.defaultIfNull(memberWalletApi.sumBalanceLog(rangeLogQuery(start, end)), BigDecimal.ZERO);
    }

    private BigDecimal sumCashApprovedBetween(Date start, Date end) {
        QueryWrapper<FinanceUserCash> qw = new QueryWrapper<FinanceUserCash>()
                .select("IFNULL(SUM(money), 0) AS total")
                .eq("apply_status", FinanceCashApplyStatusEnum.APPROVED.getValue())
                .ge("create_time", start)
                .le("create_time", end);
        Map<String, Object> map = financeUserCashService.getMap(qw);
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private List<Map<String, Object>> sumCashApprovedByMonth(Date start, Date end) {
        QueryWrapper<FinanceUserCash> qw = new QueryWrapper<FinanceUserCash>()
                .select("DATE_FORMAT(create_time,'%Y-%m') AS ym", "IFNULL(SUM(money), 0) AS total")
                .eq("apply_status", FinanceCashApplyStatusEnum.APPROVED.getValue())
                .ge("create_time", start)
                .le("create_time", end)
                .last("GROUP BY DATE_FORMAT(create_time,'%Y-%m')");
        return financeUserCashService.listMaps(qw);
    }

    private BigDecimal calcWithdrawRate(BigDecimal monthWithdraw, BigDecimal balancePool) {
        if (balancePool == null || balancePool.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        BigDecimal withdraw = ObjectUtil.defaultIfNull(monthWithdraw, BigDecimal.ZERO);
        return withdraw.multiply(new BigDecimal("100")).divide(balancePool, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal calcMonthGrowthRate() {
        Date now = new Date();
        BigDecimal thisMonth = sumBalanceLogPositive(monthStart(), monthEnd());
        Date lastMonth = DateUtil.offsetMonth(now, -1);
        BigDecimal lastMonthAmount = sumBalanceLogPositive(DateUtil.beginOfMonth(lastMonth), DateUtil.endOfMonth(lastMonth));
        if (lastMonthAmount.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return thisMonth.subtract(lastMonthAmount)
                .multiply(new BigDecimal("100"))
                .divide(lastMonthAmount, 1, RoundingMode.HALF_UP);
    }

    private List<FinanceIncomeExpenseItemResult> toItems(Map<String, BigDecimal> map, BigDecimal total) {
        return map.entrySet().stream().map(e -> {
            FinanceIncomeExpenseItemResult item = new FinanceIncomeExpenseItemResult();
            item.setType(e.getKey());
            item.setAmount(e.getValue());
            item.setRatio(ratio(e.getValue(), total));
            return item;
        }).collect(Collectors.toList());
    }

    private String sceneLabel(String scene) {
        for (MemberBalanceSceneEnum item : MemberBalanceSceneEnum.values()) {
            if (item.getValue().equals(scene)) {
                return item.getLabel();
            }
        }
        return StrUtil.blankToDefault(scene, "其他");
    }

    private Date[] resolveRange(FinanceIncomeExpenseQueryParam queryParam) {
        String type = queryParam != null ? queryParam.getPeriodType() : "daily";
        Date now = new Date();
        if ("weekly".equals(type)) {
            Date weekAnchor = queryParam != null && StrUtil.isNotBlank(queryParam.getStartDate())
                    ? DateUtil.parseDate(queryParam.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfWeek(weekAnchor), DateUtil.endOfWeek(weekAnchor)};
        }
        if ("monthly".equals(type)) {
            Date month = queryParam != null && StrUtil.isNotBlank(queryParam.getStartDate())
                    ? DateUtil.parseDate(queryParam.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfMonth(month), DateUtil.endOfMonth(month)};
        }
        if ("range".equals(type) && StrUtil.isNotBlank(queryParam.getStartDate()) && StrUtil.isNotBlank(queryParam.getEndDate())) {
            return new Date[]{DateUtil.beginOfDay(DateUtil.parseDate(queryParam.getStartDate())),
                    DateUtil.endOfDay(DateUtil.parseDate(queryParam.getEndDate()))};
        }
        if (StrUtil.isNotBlank(queryParam != null ? queryParam.getStartDate() : null)) {
            Date day = DateUtil.parseDate(queryParam.getStartDate());
            return new Date[]{DateUtil.beginOfDay(day), DateUtil.endOfDay(day)};
        }
        return new Date[]{DateUtil.beginOfDay(now), DateUtil.endOfDay(now)};
    }

    private Date[] resolveFundPoolIeRange(FinanceFundPoolIeQueryParam param) {
        String type = param != null ? StrUtil.blankToDefault(param.getPeriodType(), "daily") : "daily";
        Date now = new Date();
        if ("weekly".equals(type)) {
            Date weekAnchor = param != null && StrUtil.isNotBlank(param.getStartDate())
                    ? DateUtil.parseDate(param.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfWeek(weekAnchor), DateUtil.endOfWeek(weekAnchor)};
        }
        if ("monthly".equals(type)) {
            Date month = param != null && StrUtil.isNotBlank(param.getStartDate())
                    ? DateUtil.parseDate(param.getStartDate()) : now;
            return new Date[]{DateUtil.beginOfMonth(month), DateUtil.endOfMonth(month)};
        }
        if ("range".equals(type) && StrUtil.isNotBlank(param.getStartDate()) && StrUtil.isNotBlank(param.getEndDate())) {
            return new Date[]{DateUtil.beginOfDay(DateUtil.parseDate(param.getStartDate())),
                    DateUtil.endOfDay(DateUtil.parseDate(param.getEndDate()))};
        }
        if (StrUtil.isNotBlank(param != null ? param.getStartDate() : null)) {
            Date day = DateUtil.parseDate(param.getStartDate());
            return new Date[]{DateUtil.beginOfDay(day), DateUtil.endOfDay(day)};
        }
        return new Date[]{DateUtil.beginOfDay(now), DateUtil.endOfDay(now)};
    }

    private static LocalDate toLocalDate(Date date) {
        return DateUtil.toLocalDateTime(date).toLocalDate();
    }

    private List<MemberFirstOrderSign> listFundPoolIeSigns(Date[] range) {
        return receivedRedPacketSigns(range[0], range[1]);
    }

    private List<MemberBalanceLogView> listFundPoolIeLogs(Date[] range) {
        MemberBalanceLogQueryParam query = rangeLogQuery(range[0], range[1]);
        query.setScenes(List.of(MemberBalanceSceneEnum.ADJUST.getValue(), MemberBalanceSceneEnum.REWARD.getValue()));
        return memberWalletApi.listBalanceLogs(query);
    }

    private List<FinanceRoleFlow> listFundPoolIeRoleFlows(Date[] range) {
        return financeRoleFlowService.list(new LambdaQueryWrapper<FinanceRoleFlow>()
                .ge(FinanceRoleFlow::getCreateTime, range[0])
                .le(FinanceRoleFlow::getCreateTime, range[1]));
    }

    private List<MemberBalanceLogView> listFundPoolIeBalanceLogsAllScenes(Date[] range) {
        return memberWalletApi.listBalanceLogs(rangeLogQuery(range[0], range[1]));
    }

    private List<ShopOrderAllocDetail> listFundPoolIePending(Date[] range) {
        return orderApi.listPendingAllocDetails().stream()
                .filter(d -> d != null && d.getCreateTime() != null
                        && !d.getCreateTime().before(range[0])
                        && !d.getCreateTime().after(range[1]))
                .collect(Collectors.toList());
    }

    private List<FinanceDebt> listFundPoolIeDebtsCreated(Date[] range) {
        return financeDebtService.list(new LambdaQueryWrapper<FinanceDebt>()
                .ge(FinanceDebt::getCreateTime, range[0])
                .le(FinanceDebt::getCreateTime, range[1]));
    }

    private List<FinanceDebt> listFundPoolIeDebtsPaid(Date[] range) {
        List<FinanceDebt> paid = financeDebtService.list(new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.PAID.getValue())
                .ge(FinanceDebt::getUpdateTime, range[0])
                .le(FinanceDebt::getUpdateTime, range[1]));
        if (ObjectUtil.isNotEmpty(paid)) {
            return paid;
        }
        return financeDebtService.list(new LambdaQueryWrapper<FinanceDebt>()
                .eq(FinanceDebt::getStatus, FinanceDebtStatusEnum.PAID.getValue())
                .ge(FinanceDebt::getCreateTime, range[0])
                .le(FinanceDebt::getCreateTime, range[1]));
    }

    private List<FinanceRechargeOrder> listFundPoolIeRechargesPaid(Date[] range) {
        return financeRechargeOrderService.list(new LambdaQueryWrapper<FinanceRechargeOrder>()
                .eq(FinanceRechargeOrder::getPayStatus, PAY_STATUS_PAID)
                .ge(FinanceRechargeOrder::getCreateTime, range[0])
                .le(FinanceRechargeOrder::getCreateTime, range[1]));
    }

    private BigDecimal sumCashServiceFeeBetween(Date[] range) {
        QueryWrapper<FinanceUserCash> qw = new QueryWrapper<FinanceUserCash>()
                .select("IFNULL(SUM(service_fee), 0) AS total")
                .eq("apply_status", FinanceCashApplyStatusEnum.APPROVED.getValue())
                .eq("pay_status", FinanceCashPayStatusEnum.COMPLETED.getValue())
                .ge("create_time", range[0])
                .le("create_time", range[1]);
        Map<String, Object> map = financeUserCashService.getMap(qw);
        return toBigDecimal(map != null ? map.get("total") : 0);
    }

    private BigDecimal sumTransferServiceFeeBetween(Date[] range) {
        return Optional.ofNullable(memberBalanceTransferMapper.sumSuccessServiceFeeBetween(range[0], range[1]))
                .orElse(BigDecimal.ZERO);
    }

    private void fillFundPoolIeUserIds(List<Long> userIds,
                                       Map<String, String> userNameMap,
                                       Map<String, String> identityMap) {
        if (ObjectUtil.isEmpty(userIds)) {
            return;
        }
        List<MemberFirstOrderSign> fakeSigns = new ArrayList<>();
        for (Long userId : userIds) {
            if (userId == null) {
                continue;
            }
            MemberFirstOrderSign sign = new MemberFirstOrderSign();
            sign.setUserId(userId);
            fakeSigns.add(sign);
        }
        fillFundPoolIeUserMaps(fakeSigns, null, userNameMap, identityMap);
    }

    private void fillFundPoolIeUserMaps(List<MemberFirstOrderSign> signs,
                                        List<MemberBalanceLogView> logs,
                                        Map<String, String> userNameMap,
                                        Map<String, String> identityMap) {
        Set<Long> userIds = new LinkedHashSet<>();
        if (signs != null) {
            for (MemberFirstOrderSign sign : signs) {
                if (sign != null && sign.getUserId() != null) {
                    userIds.add(sign.getUserId());
                }
            }
        }
        if (logs != null) {
            for (MemberBalanceLogView log : logs) {
                if (log != null && log.getUserId() != null) {
                    userIds.add(log.getUserId());
                }
            }
        }
        if (userIds.isEmpty()) {
            return;
        }
        List<Long> idList = new ArrayList<>(userIds);
        Map<Long, MemberClientUser> userMap = loadUserMap(idList);
        for (Map.Entry<Long, MemberClientUser> entry : userMap.entrySet()) {
            MemberClientUser user = entry.getValue();
            if (user == null) {
                continue;
            }
            String name = StrUtil.blankToDefault(user.getName(), user.getNickname());
            userNameMap.put(String.valueOf(entry.getKey()), StrUtil.blankToDefault(name, "-"));
        }
        List<MemberUserExt> exts = memberUserExtMapper.selectBatchIds(idList);
        if (ObjectUtil.isEmpty(exts)) {
            return;
        }
        for (MemberUserExt ext : exts) {
            if (ext == null || ext.getId() == null) {
                continue;
            }
            String tag = ext.getIdentityTag();
            if (StrUtil.isBlank(tag)) {
                identityMap.put(String.valueOf(ext.getId()), "-");
            } else {
                identityMap.put(String.valueOf(ext.getId()), StrUtil.blankToDefault(MemberIdentityTagEnum.getLabel(tag), tag));
            }
        }
    }

    private Map<Long, MemberClientUser> loadUserMap(List<Long> userIds) {
        if (ObjectUtil.isEmpty(userIds)) {
            return Collections.emptyMap();
        }
        return memberClientUserMapper.selectBatchIds(userIds.stream().distinct().collect(Collectors.toList())).stream()
                .collect(Collectors.toMap(MemberClientUser::getId, u -> u, (a, b) -> a));
    }

    private String formatLastRun(Object lastTime) {
        if (lastTime == null) {
            return "-";
        }
        if (lastTime instanceof Date) {
            return DateUtil.formatDateTime((Date) lastTime);
        }
        if (lastTime instanceof LocalDateTime) {
            return LocalDateTimeUtil.formatNormal((LocalDateTime) lastTime);
        }
        if (lastTime instanceof LocalDate) {
            return LocalDateTimeUtil.formatNormal(((LocalDate) lastTime).atStartOfDay());
        }
        if (lastTime instanceof Timestamp) {
            return DateUtil.formatDateTime((Timestamp) lastTime);
        }
        return String.valueOf(lastTime);
    }

    private static Map<String, Object> firstMap(List<Map<String, Object>> rows) {
        return rows == null || rows.isEmpty() ? null : rows.get(0);
    }

    private MemberBalanceLogQueryParam rangeLogQuery(Date start, Date end) {
        MemberBalanceLogQueryParam query = new MemberBalanceLogQueryParam();
        if (start != null) {
            query.setStartMillis(start.getTime());
        }
        if (end != null) {
            query.setEndMillis(end.getTime());
        }
        return query;
    }

    private static Date toDate(Long millis) {
        return millis == null ? null : new Date(millis);
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        return new BigDecimal(String.valueOf(value));
    }

    private Date dayStart() {
        return DateUtil.beginOfDay(new Date());
    }

    private Date dayEnd() {
        return DateUtil.endOfDay(new Date());
    }

    private Date monthStart() {
        return DateUtil.beginOfMonth(new Date());
    }

    private Date monthEnd() {
        return DateUtil.endOfMonth(new Date());
    }
}
