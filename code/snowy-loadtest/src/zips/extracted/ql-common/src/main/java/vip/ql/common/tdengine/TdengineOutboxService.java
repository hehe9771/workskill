package vip.ql.common.tdengine;

import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * 涛思写入先落 MySQL 队列，定时任务再发 HTTP。同一来源行只入队一次。
 */
@Service
public class TdengineOutboxService {

    private static final int BATCH = 50;

    private final JdbcTemplate jdbcTemplate;
    private final ObjectProvider<TdengineLogClient> clientProvider;
    private final TdengineRuntimeSwitch runtimeSwitch;

    public TdengineOutboxService(JdbcTemplate jdbcTemplate, ObjectProvider<TdengineLogClient> clientProvider) {
        this(jdbcTemplate, clientProvider, null);
    }

    @Autowired
    public TdengineOutboxService(JdbcTemplate jdbcTemplate, ObjectProvider<TdengineLogClient> clientProvider,
                                 TdengineRuntimeSwitch runtimeSwitch) {
        this.jdbcTemplate = jdbcTemplate;
        this.clientProvider = clientProvider;
        this.runtimeSwitch = runtimeSwitch;
    }

    public boolean enqueue(String stableName, String childTable, String sourceTable, long sourceId, String sql) {
        TdengineLogClient.checkIdent(stableName);
        if (!childTable.matches("^(al|bh|rp|vs)_\\d+_\\d+$")) {
            throw new IllegalArgumentException("非法子表");
        }
        if (sourceTable == null || sourceTable.isBlank() || sourceTable.length() > 64) {
            throw new IllegalArgumentException("非法来源表");
        }
        String payload = JSONUtil.createObj().set("sql", sql).toString();
        int inserted = jdbcTemplate.update(
                "INSERT IGNORE INTO tdengine_outbox(id, stable_name, child_table, source_table, source_id, "
                        + "payload_json, status, retry_count, create_time, update_time) "
                        + "VALUES (?,?,?,?,?,?, 'PENDING', 0, NOW(), NOW())",
                IdWorker.getId(), stableName, childTable, sourceTable, sourceId, payload);
        return inserted == 1;
    }

    public int flush() {
        if (runtimeSwitch != null && !runtimeSwitch.enabled()) {
            return 0;
        }
        TdengineLogClient client = clientProvider.getIfAvailable();
        if (client == null) {
            return 0;
        }
        List<Map<String, Object>> rows = jdbcTemplate.queryForList(
                "SELECT id, payload_json, retry_count FROM tdengine_outbox "
                        + "WHERE status = 'PENDING' AND (next_retry_time IS NULL OR next_retry_time <= NOW()) "
                        + "ORDER BY id LIMIT " + BATCH);
        int done = 0;
        for (Map<String, Object> row : rows) {
            long id = ((Number) row.get("id")).longValue();
            int retries = ((Number) row.get("retry_count")).intValue();
            try {
                JSONObject payload = JSONUtil.parseObj(String.valueOf(row.get("payload_json")));
                client.execute(payload.getStr("sql"));
                jdbcTemplate.update(
                        "UPDATE tdengine_outbox SET status='DONE', update_time=NOW() WHERE id=?", id);
                done++;
            } catch (RuntimeException e) {
                int next = retries + 1;
                String status = next >= 10 ? "FAILED" : "PENDING";
                String message = String.valueOf(e.getMessage());
                if (message.length() > 1000) {
                    message = message.substring(0, 1000);
                }
                jdbcTemplate.update(
                        "UPDATE tdengine_outbox SET status=?, retry_count=?, last_error=?, "
                                + "next_retry_time=DATE_ADD(NOW(), INTERVAL ? MINUTE), update_time=NOW() WHERE id=?",
                        status, next, message, Math.min(next, 30), id);
            }
        }
        return done;
    }
}
