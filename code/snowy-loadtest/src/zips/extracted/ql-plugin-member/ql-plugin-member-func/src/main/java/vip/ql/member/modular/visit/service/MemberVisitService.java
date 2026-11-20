package vip.ql.member.modular.visit.service;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import vip.ql.common.exception.CommonException;
import vip.ql.common.tdengine.TdengineLogClient;
import vip.ql.common.tdengine.TdengineOutboxService;
import vip.ql.common.tdengine.TdengineProperties;
import vip.ql.common.tdengine.TdengineRuntimeSwitch;
import vip.ql.common.util.CommonIpAddressUtil;
import vip.ql.common.util.CommonServletUtil;
import vip.ql.member.modular.visit.param.MemberVisitPageParam;
import vip.ql.member.modular.visit.param.MemberVisitParam;
import vip.ql.member.modular.visit.result.MemberVisitResult;

import java.util.Date;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 访问和足迹只写入涛思子表。匿名同一键 60 秒内只收一条。
 */
@Service
public class MemberVisitService {

    static final String SOURCE_TABLE = "client_visit";
    private static final long ANON_WINDOW_MS = 60_000L;

    private final TdengineOutboxService outboxService;
    private final TdengineProperties properties;
    private final ObjectProvider<TdengineLogClient> clientProvider;
    private final TdengineRuntimeSwitch runtimeSwitch;
    private final Map<String, Long> anonymousSeen = new ConcurrentHashMap<>();

    public MemberVisitService(TdengineOutboxService outboxService, TdengineProperties properties,
                              ObjectProvider<TdengineLogClient> clientProvider) {
        this(outboxService, properties, clientProvider, null);
    }

    @Autowired
    public MemberVisitService(TdengineOutboxService outboxService, TdengineProperties properties,
                              ObjectProvider<TdengineLogClient> clientProvider, TdengineRuntimeSwitch runtimeSwitch) {
        this.outboxService = outboxService;
        this.properties = properties;
        this.clientProvider = clientProvider;
        this.runtimeSwitch = runtimeSwitch;
    }

    public void record(Long userId, MemberVisitParam param) {
        if (param == null || !isKind(param.getVisitKind())) {
            return;
        }
        long owner = userId == null || userId < 0 ? 0L : userId;
        long targetId = param.getTargetId() == null || param.getTargetId() < 0 ? 0L : param.getTargetId();
        if (owner == 0L && !allowAnonymous(anonymousKey(param, targetId), System.currentTimeMillis())) {
            return;
        }
        long sourceId = IdWorker.getId();
        Date now = new Date();
        TdengineLogClient.VisitRow row = new TdengineLogClient.VisitRow(
                owner, now, sourceId, SOURCE_TABLE, param.getVisitKind(), 0, targetId, 0L, 0L, param.getContent());
        String child = TdengineLogClient.child("vs", properties.getAppId(), owner);
        String sql = TdengineLogClient.insertVisitSql(properties.getAppId(), row);
        outboxService.enqueue("user_visit_log", child, SOURCE_TABLE, sourceId, sql);
    }

    public Page<MemberVisitResult> page(MemberVisitPageParam param) {
        if (param == null || param.getUserId() == null || param.getUserId() < 0
                || StrUtil.hasBlank(param.getStartTime(), param.getEndTime())) {
            throw new CommonException("请指定会员和时间范围");
        }
        TdengineLogClient client = client();
        long current = param.getCurrent() == null || param.getCurrent() < 1 ? 1L : param.getCurrent();
        long size = param.getSize() == null || param.getSize() < 1 ? 10L : Math.min(param.getSize(), 200L);
        Page<MemberVisitResult> page = new Page<>(current, size, 0);
        if (client == null) {
            page.setRecords(java.util.List.of());
            return page;
        }
        String child = TdengineLogClient.child("vs", properties.getAppId(), param.getUserId());
        String end = exclusiveEnd(param.getEndTime().trim());
        int offset = (int) Math.min((current - 1) * size, Integer.MAX_VALUE);
        String listed = TdengineLogClient.queryVisitSql(child, param.getStartTime().trim(), end,
                param.getVisitKind(), (int) size, offset);
        int total = client.count(TdengineLogClient.countVisitSql(child, param.getStartTime().trim(), end,
                param.getVisitKind()));
        page.setTotal(total);
        page.setRecords(client.querySqlRows(listed).stream().map(MemberVisitService::toResult).toList());
        return page;
    }

    private TdengineLogClient client() {
        if (runtimeSwitch != null && !runtimeSwitch.enabled()) {
            return null;
        }
        return clientProvider.getIfAvailable();
    }

    boolean allowAnonymous(String key, long now) {
        if (anonymousSeen.size() > 10_000) {
            Iterator<Map.Entry<String, Long>> iterator = anonymousSeen.entrySet().iterator();
            while (iterator.hasNext()) {
                if (now - iterator.next().getValue() >= ANON_WINDOW_MS) {
                    iterator.remove();
                }
            }
        }
        Long previous = anonymousSeen.get(key);
        if (previous != null && now - previous < ANON_WINDOW_MS) {
            return false;
        }
        anonymousSeen.put(key, now);
        return true;
    }

    private String anonymousKey(MemberVisitParam param, long targetId) {
        String supplied = StrUtil.blankToDefault(param.getAnonymousKey(), "").trim();
        String identity = supplied.isEmpty() ? clientIp() : StrUtil.sub(supplied, 0, 64);
        return identity + "|" + param.getVisitKind() + "|" + targetId;
    }

    private static String clientIp() {
        try {
            HttpServletRequest request = CommonServletUtil.getRequest();
            return StrUtil.blankToDefault(CommonIpAddressUtil.getIp(request), "unknown");
        } catch (RuntimeException ex) {
            return "unknown";
        }
    }

    private static boolean isKind(String visitKind) {
        return "VISIT".equals(visitKind) || "FOOTPRINT".equals(visitKind);
    }

    static String exclusiveEnd(String endTime) {
        if (endTime.endsWith("23:59:59")) {
            return DateUtil.formatDateTime(DateUtil.offsetSecond(DateUtil.parse(endTime), 1));
        }
        return endTime;
    }

    static MemberVisitResult toResult(JSONObject row) {
        MemberVisitResult result = new MemberVisitResult();
        result.setId(longValue(row.get("source_id")));
        result.setVisitKind(row.getStr("visit_kind"));
        result.setTargetId(longValue(row.get("target_id")));
        result.setContent(row.getStr("content"));
        String source = row.getStr("source_create_time");
        result.setCreateTime(StrUtil.isNotBlank(source) ? source.substring(0, Math.min(19, source.length())) : row.getStr("ts"));
        return result;
    }

    private static Long longValue(Object value) {
        if (value == null || StrUtil.isBlank(String.valueOf(value))) {
            return null;
        }
        return Long.valueOf(String.valueOf(value));
    }
}
