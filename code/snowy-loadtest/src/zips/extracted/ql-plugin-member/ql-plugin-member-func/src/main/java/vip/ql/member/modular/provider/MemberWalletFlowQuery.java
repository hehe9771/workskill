/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.member.modular.provider;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.member.api.param.MemberWalletFlowQueryParam;
import vip.ql.member.api.result.MemberWalletFlowAggregateView;
import vip.ql.member.api.result.MemberWalletFlowView;
import vip.ql.member.modular.rechargefund.entity.MemberRechargeFundLog;
import vip.ql.member.modular.rechargefund.service.MemberRechargeFundLogService;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.refundfund.service.MemberRefundFundLogService;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;
import vip.ql.member.modular.subsidy.service.MemberSubsidyLogService;
import vip.ql.member.modular.voucher.entity.MemberVoucherLog;
import vip.ql.member.modular.voucher.service.MemberVoucherLogService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 按区间列出复购券、补贴券、退款金、充值金流水。不做收支归类。
 */
public final class MemberWalletFlowQuery {

    private static final String ASSET_VOUCHER = "VOUCHER";
    private static final String ASSET_SUBSIDY = "SUBSIDY";
    private static final String ASSET_REFUND_CREDIT = "REFUND_CREDIT";
    private static final String ASSET_RECHARGE_CREDIT = "RECHARGE_CREDIT";

    private MemberWalletFlowQuery() {
    }

    public static List<MemberWalletFlowAggregateView> aggregate(MemberWalletFlowQueryParam query,
                                                                MemberVoucherLogService voucher,
                                                                MemberSubsidyLogService subsidy,
                                                                MemberRefundFundLogService refund,
                                                                MemberRechargeFundLogService recharge) {
        if (!ranged(query)) {
            return List.of();
        }
        List<MemberWalletFlowAggregateView> rows = new ArrayList<>();
        rows.addAll(aggregateOne(ASSET_VOUCHER, voucher, query.getStart(), query.getEnd()));
        rows.addAll(aggregateOne(ASSET_SUBSIDY, subsidy, query.getStart(), query.getEnd()));
        rows.addAll(aggregateOne(ASSET_REFUND_CREDIT, refund, query.getStart(), query.getEnd()));
        rows.addAll(aggregateOne(ASSET_RECHARGE_CREDIT, recharge, query.getStart(), query.getEnd()));
        return rows;
    }

    public static List<MemberWalletFlowView> list(MemberWalletFlowQueryParam query,
                                                  MemberVoucherLogService voucher,
                                                  MemberSubsidyLogService subsidy,
                                                  MemberRefundFundLogService refund,
                                                  MemberRechargeFundLogService recharge) {
        if (!ranged(query)) {
            return List.of();
        }
        List<MemberWalletFlowView> rows = new ArrayList<>();
        for (MemberVoucherLog log : emptyIfNull(voucher.list(voucherWrapper(query)))) {
            rows.add(view(ASSET_VOUCHER, log.getScene(), log.getAmount(), log.getUserId(),
                    log.getOrderNo(), null, log.getPayMethod(), log.getCreateTime()));
        }
        for (MemberSubsidyLog log : emptyIfNull(subsidy.list(subsidyWrapper(query)))) {
            rows.add(view(ASSET_SUBSIDY, log.getScene(), log.getAmount(), log.getUserId(),
                    log.getOrderNo(), null, log.getPayMethod(), log.getCreateTime()));
        }
        for (MemberRefundFundLog log : emptyIfNull(refund.list(refundWrapper(query)))) {
            rows.add(view(ASSET_REFUND_CREDIT, log.getScene(), log.getAmount(), log.getUserId(),
                    log.getOrderNo(), log.getBizId(), log.getPayMethod(), log.getCreateTime()));
        }
        for (MemberRechargeFundLog log : emptyIfNull(recharge.list(rechargeWrapper(query)))) {
            rows.add(view(ASSET_RECHARGE_CREDIT, log.getScene(), log.getAmount(), log.getUserId(),
                    log.getOrderNo(), log.getBizId(), log.getPayMethod(), log.getCreateTime()));
        }
        return rows;
    }

    private static <T> List<MemberWalletFlowAggregateView> aggregateOne(String asset, IService<T> service,
                                                                        Date start, Date end) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        wrapper.select(
                "scene",
                "pay_method AS payMethod",
                "SUM(CASE WHEN amount > 0 THEN amount ELSE 0 END) AS incomeAmount",
                "SUM(CASE WHEN amount > 0 THEN 1 ELSE 0 END) AS incomeCount",
                "SUM(CASE WHEN amount < 0 THEN -amount ELSE 0 END) AS expenseAmount",
                "SUM(CASE WHEN amount < 0 THEN 1 ELSE 0 END) AS expenseCount");
        wrapper.ge("create_time", start).le("create_time", end).apply("delete_flag = 'NOT_DELETE'");
        wrapper.groupBy("scene", "pay_method");
        List<Map<String, Object>> maps = service.listMaps(wrapper);
        if (maps == null || maps.isEmpty()) {
            return List.of();
        }
        List<MemberWalletFlowAggregateView> rows = new ArrayList<>();
        for (Map<String, Object> map : maps) {
            if (map == null) {
                continue;
            }
            MemberWalletFlowAggregateView row = new MemberWalletFlowAggregateView();
            row.setAsset(asset);
            row.setScene(text(map, "scene"));
            row.setPayMethod(text(map, "payMethod"));
            row.setIncomeAmount(money(map, "incomeAmount"));
            row.setIncomeCount(count(map, "incomeCount"));
            row.setExpenseAmount(money(map, "expenseAmount"));
            row.setExpenseCount(count(map, "expenseCount"));
            rows.add(row);
        }
        return rows;
    }

    private static LambdaQueryWrapper<MemberVoucherLog> voucherWrapper(MemberWalletFlowQueryParam query) {
        return new LambdaQueryWrapper<MemberVoucherLog>()
                .ge(MemberVoucherLog::getCreateTime, query.getStart())
                .le(MemberVoucherLog::getCreateTime, query.getEnd())
                .eq(MemberVoucherLog::getDeleteFlag, "NOT_DELETE");
    }

    private static LambdaQueryWrapper<MemberSubsidyLog> subsidyWrapper(MemberWalletFlowQueryParam query) {
        return new LambdaQueryWrapper<MemberSubsidyLog>()
                .ge(MemberSubsidyLog::getCreateTime, query.getStart())
                .le(MemberSubsidyLog::getCreateTime, query.getEnd())
                .eq(MemberSubsidyLog::getDeleteFlag, "NOT_DELETE");
    }

    private static LambdaQueryWrapper<MemberRefundFundLog> refundWrapper(MemberWalletFlowQueryParam query) {
        return new LambdaQueryWrapper<MemberRefundFundLog>()
                .ge(MemberRefundFundLog::getCreateTime, query.getStart())
                .le(MemberRefundFundLog::getCreateTime, query.getEnd())
                .eq(MemberRefundFundLog::getDeleteFlag, "NOT_DELETE");
    }

    private static LambdaQueryWrapper<MemberRechargeFundLog> rechargeWrapper(MemberWalletFlowQueryParam query) {
        return new LambdaQueryWrapper<MemberRechargeFundLog>()
                .ge(MemberRechargeFundLog::getCreateTime, query.getStart())
                .le(MemberRechargeFundLog::getCreateTime, query.getEnd())
                .eq(MemberRechargeFundLog::getDeleteFlag, "NOT_DELETE");
    }

    private static MemberWalletFlowView view(String asset, String scene, BigDecimal amount, Long userId,
                                             String orderNo, String bizId, String payMethod, Date createTime) {
        MemberWalletFlowView row = new MemberWalletFlowView();
        row.setAsset(asset);
        row.setScene(scene);
        row.setAmount(amount);
        row.setUserId(userId);
        row.setOrderNo(orderNo);
        row.setBizId(bizId);
        row.setPayMethod(payMethod);
        row.setCreateTime(createTime);
        return row;
    }

    private static boolean ranged(MemberWalletFlowQueryParam query) {
        return query != null && query.getStart() != null && query.getEnd() != null;
    }

    private static <T> List<T> emptyIfNull(List<T> rows) {
        return rows == null ? List.of() : rows;
    }

    private static Object value(Map<String, Object> map, String key) {
        Object raw = map.get(key);
        if (raw == null) {
            raw = map.get(key.toUpperCase(Locale.ROOT));
        }
        return raw;
    }

    private static String text(Map<String, Object> map, String key) {
        Object raw = value(map, key);
        return raw == null ? null : String.valueOf(raw);
    }

    private static BigDecimal money(Map<String, Object> map, String key) {
        Object raw = value(map, key);
        if (raw == null || StrUtil.isBlank(String.valueOf(raw))) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(String.valueOf(raw));
    }

    private static long count(Map<String, Object> map, String key) {
        Object raw = value(map, key);
        if (raw == null) {
            return 0L;
        }
        if (raw instanceof Number number) {
            return number.longValue();
        }
        return Long.parseLong(String.valueOf(raw));
    }
}
