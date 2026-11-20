package vip.ql.member.modular.log.td;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.common.tdengine.TdengineRuntimeSwitch;
import vip.ql.member.api.result.MemberMonthAmountResult;
import vip.ql.member.modular.balance.entity.MemberBalanceLog;
import vip.ql.member.modular.points.entity.MemberPointsLog;
import vip.ql.member.modular.refundfund.entity.MemberRefundFundLog;
import vip.ql.member.modular.subsidy.entity.MemberSubsidyLog;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * 按会员子表和时间范围读取资产流水。没有子表或时间范围时不发查询。
 */
@Slf4j
@Service
public class TdengineAssetReader {

    static final String HISTORY_START = "2024-11-01 00:00:00";

    private final ObjectProvider<TdengineLogClient> clientProvider;
    private final TdengineProperties properties;
    private final TdengineRuntimeSwitch runtimeSwitch;

    public TdengineAssetReader(ObjectProvider<TdengineLogClient> clientProvider, TdengineProperties properties) {
        this(clientProvider, properties, null);
    }

    @Autowired
    public TdengineAssetReader(ObjectProvider<TdengineLogClient> clientProvider, TdengineProperties properties,
                               TdengineRuntimeSwitch runtimeSwitch) {
        this.clientProvider = clientProvider;
        this.properties = properties;
        this.runtimeSwitch = runtimeSwitch;
    }

    public boolean available() {
        return client() != null;
    }

    private TdengineLogClient client() {
        if (runtimeSwitch != null && !runtimeSwitch.enabled()) {
            return null;
        }
        return clientProvider.getIfAvailable();
    }

    public Page<MemberBalanceLog> pageBalance(long userId, String scene, String orderKeyword, String startTime,
                                               String endTime, long current, long size) {
        return page(userId, "BALANCE", scene, null, orderKeyword, startTime, endTime, current, size,
                TdengineAssetReader::toBalance);
    }

    public Page<MemberSubsidyLog> pageSubsidy(long userId, String scene, String flowType, String startTime,
                                              String endTime, long current, long size) {
        return page(userId, "BTQ", scene, flowType, null, startTime, endTime, current, size,
                TdengineAssetReader::toSubsidy);
    }

    public Page<MemberRefundFundLog> pageRefundFund(long userId, String scene, String flowType, String startTime,
                                                    String endTime, long current, long size) {
        return page(userId, "TKJ", scene, flowType, null, startTime, endTime, current, size,
                TdengineAssetReader::toRefundFund);
    }

    public Page<MemberPointsLog> pagePoints(long userId, String scene, String startTime, String endTime,
                                            long current, long size) {
        return page(userId, "POINTS", scene, null, null, startTime, endTime, current, size,
                TdengineAssetReader::toPoints);
    }

    public Page<JSONObject> pageYuanbao(long userId, String startTime, String endTime, long current, long size) {
        return page(userId, "AD_POINTS", null, null, null, startTime, endTime, current, size,
                TdengineAssetReader::toYuanbao);
    }

    /**
     * 驾驶舱趋势：全量 BALANCE 正金额按月聚合（超级表级，不限定用户）。
     * member_balance_log 已超 1 亿行，MySQL 聚合需 80s+ 且会触发连接超时；
     * 涛思原生 INTERVAL 聚合约 1.5s。涛思不可用时返回 null，调用方回退 MySQL。
     */
    public List<MemberMonthAmountResult> sumPositiveBalanceByMonth(Long startMillis, Long endMillis) {
        TdengineLogClient client = client();
        if (client == null) {
            return null;
        }
        String start = startMillis == null ? HISTORY_START
                : DateUtil.format(new Date(startMillis), "yyyy-MM-dd HH:mm:ss");
        String end = endMillis == null ? DateUtil.format(new Date(), "yyyy-MM-dd HH:mm:ss")
                : DateUtil.format(new Date(endMillis), "yyyy-MM-dd HH:mm:ss");
        String sql = "SELECT _wstart, SUM(amount) AS total FROM xrshop_log.asset_log "
                + "WHERE asset_type = 'BALANCE' AND amount > 0 "
                + "AND ts >= '" + start + "' AND ts <= '" + end + "' INTERVAL(1n)";
        List<JSONObject> rows = client.querySqlRows(sql);
        if (rows == null || rows.isEmpty()) {
            return null;
        }
        List<MemberMonthAmountResult> result = new ArrayList<>();
        for (JSONObject row : rows) {
            MemberMonthAmountResult item = new MemberMonthAmountResult();
            item.setYm(DateUtil.format(DateUtil.parse(row.getStr("_wstart")), "yyyy-MM"));
            item.setTotal(new BigDecimal(row.getStr("total", "0")));
            result.add(item);
        }
        return result;
    }

    private <T> Page<T> page(long userId, String assetType, String scene, String flowType, String orderKeyword,
                             String startTime, String endTime, long current, long size,
                             java.util.function.Function<JSONObject, T> mapper) {
        TdengineLogClient client = client();
        if (client == null) {
            return null;
        }
        long pageNo = Math.max(current, 1);
        long pageSize = Math.min(Math.max(size, 1), 200);
        String child = TdengineLogClient.child("al", properties.getAppId(), userId);
        String start = windowStart(startTime);
        String end = windowEnd(endTime);
        int offset = (int) Math.min((pageNo - 1) * pageSize, Integer.MAX_VALUE);
        String listed = TdengineLogClient.queryAssetSql(child, assetType, start, end, scene, flowType, orderKeyword,
                (int) pageSize, offset);
        String counted = TdengineLogClient.countAssetSql(child, assetType, start, end, scene, flowType, orderKeyword);
        try {
            int total = client.count(counted);
            List<T> records = client.querySqlRows(listed).stream().map(row -> {
                row.set("userId", userId);
                return mapper.apply(row);
            }).toList();
            Page<T> page = new Page<>(pageNo, pageSize, total);
            page.setRecords(records);
            return page;
        } catch (RuntimeException ex) {
            log.warn("涛思资产流水读取失败，改查数据库 userId={} assetType={}: {}", userId, assetType, ex.toString());
            return null;
        }
    }

    static MemberBalanceLog toBalance(JSONObject row) {
        MemberBalanceLog log = new MemberBalanceLog();
        log.setId(longValue(row, "source_id"));
        log.setUserId(longValue(row, "userId"));
        log.setScene(row.getStr("scene"));
        log.setAmount(decimal(row, "amount"));
        log.setAfterBalance(decimal(row, "after_amount"));
        log.setDescription(row.getStr("description"));
        log.setRemark(row.getStr("description"));
        log.setOrderId(optionalId(row, "order_id"));
        log.setOrderNo(blankToNull(row.getStr("order_no")));
        log.setSignPackageId(optionalId(row, "package_id"));
        log.setCreateTime(displayTime(row));
        return log;
    }

    static MemberSubsidyLog toSubsidy(JSONObject row) {
        MemberSubsidyLog log = new MemberSubsidyLog();
        log.setId(longValue(row, "source_id"));
        log.setUserId(longValue(row, "userId"));
        log.setScene(row.getStr("scene"));
        log.setAmount(decimal(row, "amount"));
        log.setAfterSubsidyBalance(decimal(row, "after_amount"));
        log.setDescription(row.getStr("description"));
        log.setRemark(row.getStr("description"));
        log.setOrderId(optionalId(row, "order_id"));
        log.setOrderNo(blankToNull(row.getStr("order_no")));
        log.setSignPackageId(optionalId(row, "package_id"));
        log.setCreateTime(displayTime(row));
        return log;
    }

    static MemberRefundFundLog toRefundFund(JSONObject row) {
        MemberRefundFundLog log = new MemberRefundFundLog();
        log.setId(longValue(row, "source_id"));
        log.setUserId(longValue(row, "userId"));
        log.setScene(row.getStr("scene"));
        log.setAmount(decimal(row, "amount"));
        log.setAfterRefundCredit(decimal(row, "after_amount"));
        log.setDescription(row.getStr("description"));
        log.setRemark(row.getStr("description"));
        log.setOrderId(optionalId(row, "order_id"));
        log.setOrderNo(blankToNull(row.getStr("order_no")));
        log.setCreateTime(displayTime(row));
        return log;
    }

    static MemberPointsLog toPoints(JSONObject row) {
        MemberPointsLog log = new MemberPointsLog();
        log.setId(longValue(row, "source_id"));
        log.setUserId(longValue(row, "userId"));
        log.setScene(row.getStr("scene"));
        log.setPointsChange(decimal(row, "amount").intValue());
        log.setAfterPoints(decimal(row, "after_amount").intValue());
        log.setDescription(row.getStr("description"));
        log.setRemark(row.getStr("description"));
        log.setOrderId(optionalId(row, "order_id"));
        log.setOrderNo(blankToNull(row.getStr("order_no")));
        log.setCreateTime(displayTime(row));
        return log;
    }

    static JSONObject toYuanbao(JSONObject row) {
        JSONObject mapped = new JSONObject();
        mapped.set("id", String.valueOf(longValue(row, "source_id")));
        mapped.set("userId", String.valueOf(longValue(row, "userId")));
        mapped.set("scene", row.getStr("scene"));
        mapped.set("amount", decimal(row, "amount").toPlainString());
        mapped.set("balanceAfter", decimal(row, "after_amount").toPlainString());
        mapped.set("remark", row.getStr("description"));
        mapped.set("createTime", DateUtil.formatDateTime(displayTime(row)));
        return mapped;
    }

    static String windowStart(String raw) {
        return StrUtil.isBlank(raw) ? HISTORY_START : DateUtil.formatDateTime(DateUtil.parse(raw));
    }

    static String windowEnd(String raw) {
        if (StrUtil.isBlank(raw)) {
            return DateUtil.formatDateTime(Date.from(LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant()));
        }
        return DateUtil.formatDateTime(DateUtil.parse(raw));
    }

    private static Date displayTime(JSONObject row) {
        String source = row.getStr("source_create_time");
        if (StrUtil.isNotBlank(source)) {
            return DateUtil.parse(source);
        }
        String ts = row.getStr("ts");
        return StrUtil.isBlank(ts) ? null : DateUtil.parse(ts);
    }

    private static Long optionalId(JSONObject row, String key) {
        Long value = longValue(row, key);
        return value == null || value == 0L ? null : value;
    }

    private static Long longValue(JSONObject row, String key) {
        Object value = row.get(key);
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return null;
        }
        return new BigDecimal(String.valueOf(value)).longValue();
    }

    private static BigDecimal decimal(JSONObject row, String key) {
        Object value = row.get(key);
        return value == null || StrUtil.isBlank(String.valueOf(value)) ? BigDecimal.ZERO : new BigDecimal(String.valueOf(value));
    }

    private static String blankToNull(String value) {
        return StrUtil.isBlank(value) ? null : value;
    }
}
